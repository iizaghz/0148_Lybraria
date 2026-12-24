package com.izaya.lybraria.repositori

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BerkasArsipLokal(
    val nama: String,
    val ukuranByte: Long,
    val waktuDiubahMillis: Long,
    val format: String
)

/**
 * Pengelolaan arsip file lokal internal (.txt / .json) pada context.filesDir
 * terisolasi per pengguna tanpa Room Database (FR-47 s/d FR-51).
 */
class LocalArchiveManager(private val context: Context) {

    private fun getUserArchiveDir(userId: Int): File {
        val dir = File(context.filesDir, "archives/user_$userId")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun saveArchive(
        userId: Int,
        prefix: String,
        extension: String,
        content: String
    ): Result<BerkasArsipLokal> {
        return runCatching {
            require(content.isNotBlank())
            val ext = extension.lowercase(Locale.ROOT).trimStart('.')
            require(ext == "txt" || ext == "json")

            val safePrefix = prefix.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(40)
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ROOT).format(Date())
            val fileName = "${safePrefix}_$timestamp.$ext"

            val dir = getUserArchiveDir(userId)
            val target = File(dir, fileName)
            target.writeText(content, Charsets.UTF_8)

            BerkasArsipLokal(
                nama = target.name,
                ukuranByte = target.length(),
                waktuDiubahMillis = target.lastModified(),
                format = ext.uppercase(Locale.ROOT)
            )
        }
    }

    fun listArchives(userId: Int): Result<List<BerkasArsipLokal>> {
        return runCatching {
            val dir = getUserArchiveDir(userId)
            val files = dir.listFiles()?.filter { it.isFile } ?: emptyList()
            files.sortedByDescending { it.lastModified() }.map { file ->
                BerkasArsipLokal(
                    nama = file.name,
                    ukuranByte = file.length(),
                    waktuDiubahMillis = file.lastModified(),
                    format = file.extension.uppercase(Locale.ROOT)
                )
            }
        }
    }

    fun readArchive(userId: Int, fileName: String): Result<String> {
        return runCatching {
            val target = resolveSafeFile(userId, fileName)
            require(target.exists() && target.isFile)
            target.readText(Charsets.UTF_8)
        }
    }

    fun deleteArchive(userId: Int, fileName: String): Result<Unit> {
        return runCatching {
            val target = resolveSafeFile(userId, fileName)
            require(target.exists() && target.isFile)
            check(target.delete())
        }
    }

    private fun resolveSafeFile(userId: Int, fileName: String): File {
        require(!fileName.contains("/") && !fileName.contains("\\") && !fileName.contains(".."))
        val dir = getUserArchiveDir(userId)
        val file = File(dir, fileName)
        require(file.canonicalPath.startsWith(dir.canonicalPath))
        return file
    }
}
