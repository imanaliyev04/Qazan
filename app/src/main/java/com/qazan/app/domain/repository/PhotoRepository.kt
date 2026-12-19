package com.qazan.app.domain.repository

/** An empty file prepared for the camera app. */
data class PhotoTarget(
    /** Where the photo is stored; this is what a recipe keeps. */
    val path: String,
    /** Address that the camera app is allowed to write to. */
    val contentUri: String,
)

interface PhotoRepository {
    suspend fun createTarget(): PhotoTarget
    suspend fun delete(path: String)
}
