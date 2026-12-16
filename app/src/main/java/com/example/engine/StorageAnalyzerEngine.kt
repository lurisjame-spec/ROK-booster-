package com.example.engine

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.example.model.DuplicateFileGroup
import com.example.model.SafScannedFile
import com.example.model.SafStorageScanResult
import com.example.model.StorageFileCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest

class StorageAnalyzerEngine(private val context: Context) {

    companion object {
        private const val LARGE_FILE_THRESHOLD_BYTES = 10L * 1024L * 1024L // 10 MB
        private const val MAX_SCAN_FILES = 350
        private val JUNK_EXTENSIONS = setOf("tmp", "temp", "log", "bak", "old", "chk", "dmp")
    }

    suspend fun scanSafTree(treeUri: Uri): Result<SafStorageScanResult> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
            val folderName = treeDocId.substringAfterLast(':', treeDocId)
                .substringAfterLast('/')
                .ifBlank { "Selected Folder" }

            val allFiles = mutableListOf<Triple<Uri, String, Pair<Long, String>>>()
            val queue = ArrayDeque<String>()
            queue.add(treeDocId)

            while (queue.isNotEmpty() && allFiles.size < MAX_SCAN_FILES) {
                val parentDocId = queue.removeFirst()
                val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
                val projection = arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE,
                    DocumentsContract.Document.COLUMN_SIZE
                )
                runCatching {
                    resolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                        val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                        val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                        val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                        val sizeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)

                        while (cursor.moveToNext() && allFiles.size < MAX_SCAN_FILES) {
                            val docId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                            val name = if (nameIdx >= 0) cursor.getString(nameIdx) ?: "Unknown" else "Unknown"
                            val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) ?: "" else ""
                            val size = if (sizeIdx >= 0) cursor.getLong(sizeIdx) else 0L

                            if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                                queue.add(docId)
                            } else {
                                val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                                allFiles.add(Triple(docUri, name, size to mime))
                            }
                        }
                    }
                }
            }

            val junkFiles = mutableListOf<SafScannedFile>()
            val largeFiles = mutableListOf<SafScannedFile>()
            val sizeBuckets = mutableMapOf<Long, MutableList<Triple<Uri, String, Pair<Long, String>>>>()

            for (entry in allFiles) {
                val (uri, name, meta) = entry
                val (size, mime) = meta
                val ext = name.substringAfterLast('.', "").lowercase()
                val isJunk = ext in JUNK_EXTENSIONS || size == 0L || name.startsWith(".trashed")
                if (isJunk) {
                    junkFiles.add(
                        SafScannedFile(
                            uriString = uri.toString(),
                            name = name,
                            sizeBytes = size,
                            mimeType = mime,
                            category = StorageFileCategory.JUNK
                        )
                    )
                }
                if (size >= LARGE_FILE_THRESHOLD_BYTES) {
                    largeFiles.add(
                        SafScannedFile(
                            uriString = uri.toString(),
                            name = name,
                            sizeBytes = size,
                            mimeType = mime,
                            category = StorageFileCategory.LARGE
                        )
                    )
                }
                if (size > 0L) {
                    sizeBuckets.getOrPut(size) { mutableListOf() }.add(entry)
                }
            }

            // Duplicate check via SHA-256 on files with matching byte sizes
            val duplicateGroups = mutableListOf<DuplicateFileGroup>()
            for ((size, candidates) in sizeBuckets) {
                if (candidates.size < 2) continue
                val hashBuckets = mutableMapOf<String, MutableList<SafScannedFile>>()
                for ((uri, name, meta) in candidates.take(25)) {
                    val hash = computePartialSha256(uri) ?: continue
                    hashBuckets.getOrPut(hash) { mutableListOf() }.add(
                        SafScannedFile(
                            uriString = uri.toString(),
                            name = name,
                            sizeBytes = size,
                            mimeType = meta.second,
                            category = StorageFileCategory.DUPLICATE
                        )
                    )
                }
                for ((hash, group) in hashBuckets) {
                    if (group.size >= 2) {
                        duplicateGroups.add(
                            DuplicateFileGroup(
                                sha256Prefix = hash.take(10),
                                sizeBytes = size,
                                files = group
                            )
                        )
                    }
                }
            }

            val junkBytes = junkFiles.sumOf { it.sizeBytes }
            val dupReclaimBytes = duplicateGroups.sumOf { it.sizeBytes * (it.files.size - 1) }

            SafStorageScanResult(
                folderName = folderName,
                totalFilesScanned = allFiles.size,
                junkFiles = junkFiles.sortedByDescending { it.sizeBytes }.take(25),
                largeFiles = largeFiles.sortedByDescending { it.sizeBytes }.take(25),
                duplicateGroups = duplicateGroups.sortedByDescending { it.sizeBytes }.take(15),
                potentialReclaimBytes = junkBytes + dupReclaimBytes
            )
        }
    }

    suspend fun deleteSafDocument(uriString: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            DocumentsContract.deleteDocument(context.contentResolver, Uri.parse(uriString))
        }.getOrDefault(false)
    }

    private fun computePartialSha256(uri: Uri): String? = runCatching {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(16 * 1024)
        var readTotal = 0
        val maxBytesToHash = 256 * 1024 // Fast 256 KB fingerprint
        context.contentResolver.openInputStream(uri)?.use { stream ->
            while (readTotal < maxBytesToHash) {
                val read = stream.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
                readTotal += read
            }
        } ?: return null
        digest.digest().joinToString("") { "%02x".format(it) }
    }.getOrNull()
}
