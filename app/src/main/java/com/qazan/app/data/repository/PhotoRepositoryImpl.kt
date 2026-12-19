package com.qazan.app.data.repository

import android.content.Context
import androidx.core.content.FileProvider
import com.qazan.app.domain.repository.PhotoRepository
import com.qazan.app.domain.repository.PhotoTarget
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/** Photos live in the private storage of the app; the camera app gets access to one file only. */
class PhotoRepositoryImpl(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher,
) : PhotoRepository {

    override suspend fun createTarget(): PhotoTarget = withContext(ioDispatcher) {
        val directory = File(context.filesDir, "photos").apply { mkdirs() }
        val file = File(directory, "${UUID.randomUUID()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        PhotoTarget(path = file.absolutePath, contentUri = uri.toString())
    }

    override suspend fun delete(path: String) {
        withContext(ioDispatcher) { File(path).delete() }
    }
}
