package com.syncwave.app.model

data class UserProfile(
    val displayName: String,
    val email: String
) {
    fun initials(): String {
        val parts = displayName.trim().split(" ").filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "U"
            parts.size == 1 -> parts.first().take(1).uppercase()
            else -> (parts[0].take(1) + parts[1].take(1)).uppercase()
        }
    }
}

