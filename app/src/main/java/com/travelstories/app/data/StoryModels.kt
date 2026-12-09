package com.travelstories.app.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class UserProfile(
    val uid: String,
    val username: String,
    val usernameLowercase: String,
    val email: String
)

data class Story(
    val id: String = "",
    val uid: String = "",
    val username: String = "",
    val destinationName: String = "",
    val destinationNameLowercase: String = "",
    val travelCategory: String = "",
    val travelCategoryLowercase: String = "",
    val rating: Long = 0L,
    val storyText: String = "",
    val photoBase64: String = "",
    val createdAt: Timestamp? = null
) {
    companion object {
        fun fromDocument(document: DocumentSnapshot): Story? {
            val uid = document.getString("uid") ?: return null
            return Story(
                id = document.id,
                uid = uid,
                username = document.getString("username") ?: "traveller",
                destinationName = document.getString("destinationName") ?: "",
                destinationNameLowercase = document.getString("destinationNameLowercase") ?: "",
                travelCategory = document.getString("travelCategory") ?: "",
                travelCategoryLowercase = document.getString("travelCategoryLowercase") ?: "",
                rating = document.getLong("rating") ?: 0L,
                storyText = document.getString("storyText") ?: "",
                photoBase64 = document.getString("photoBase64") ?: "",
                createdAt = document.getTimestamp("createdAt")
            )
        }
    }
}
