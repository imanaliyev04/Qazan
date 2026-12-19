package com.qazan.app.data.remote.firebase

import android.util.Log
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.QuerySnapshot
import com.qazan.app.data.remote.dto.RecipeDto
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.map

data class RemoteRecipes(
    val recipes: Map<String, RecipeDto>,
    /** False when the data comes from the offline cache, which may be incomplete. */
    val isFromServer: Boolean,
)

/** Reads and writes users/{uid}/recipes in Cloud Firestore. */
class RecipeRemoteDataSource(private val firestore: FirebaseFirestore) {

    fun observe(uid: String): Flow<RemoteRecipes> = snapshots(uid).map { snapshot ->
        RemoteRecipes(
            recipes = snapshot.documents
                .mapNotNull { document ->
                    document.toObject(RecipeDto::class.java)?.let { document.id to it }
                }
                .toMap(),
            isFromServer = !snapshot.metadata.isFromCache,
        )
    }

    /**
     * Does not wait for the server: offline, Firestore keeps the write in its own queue and sends
     * it when the connection is back. Waiting here would block the form until then.
     */
    fun save(uid: String, recipeId: String, recipe: RecipeDto) {
        recipes(uid).document(recipeId).set(recipe)
            .addOnFailureListener { Log.w(TAG, "Recipe was not saved to the cloud", it) }
    }

    fun delete(uid: String, recipeId: String) {
        recipes(uid).document(recipeId).delete()
            .addOnFailureListener { Log.w(TAG, "Recipe was not deleted from the cloud", it) }
    }

    /** Wraps the Firestore listener into a Flow and removes the listener when nobody collects. */
    private fun snapshots(uid: String): Flow<QuerySnapshot> = callbackFlow {
        val registration = recipes(uid)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                when {
                    error != null -> close(error)
                    snapshot != null -> trySend(snapshot)
                }
            }
        awaitClose { registration.remove() }
    }.conflate() // Every snapshot holds the full list, so only the latest one matters.

    private fun recipes(uid: String): CollectionReference =
        firestore.collection("users").document(uid).collection("recipes")

    private companion object {
        const val TAG = "RecipeRemoteDataSource"
    }
}
