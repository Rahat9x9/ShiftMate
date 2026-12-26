package com.rahatgul.shiftmate.data.model

/** Role controls which screens and actions a signed-in user can access. */
enum class UserRole { OFFICER, MANAGER }

/**
 * A ShiftMate user. Stored in Firestore at users/{uid}; the uid matches
 * the Firebase Authentication user id.
 */
data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: UserRole = UserRole.OFFICER
)
