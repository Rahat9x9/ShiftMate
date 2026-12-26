package com.rahatgul.shiftmate.data.repository

import com.rahatgul.shiftmate.data.model.User
import com.rahatgul.shiftmate.data.remote.FirebaseDataSource
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Handles sign-in and the signed-in user's profile (including role).
 * The role decides whether the app shows the officer or manager UI.
 */
@Singleton
class AuthRepository @Inject constructor(
    private val remote: FirebaseDataSource
) {
    private var cachedUser: User? = null

    suspend fun signIn(email: String, password: String): User {
        val uid = remote.signIn(email.trim(), password)
        val user = remote.fetchUser(uid)
            ?: error("No profile found for this account. Ask your manager to add you.")
        cachedUser = user
        return user
    }

    /** Returns the current user on app restart, or null if signed out. */
    suspend fun currentUser(): User? {
        cachedUser?.let { return it }
        val uid = remote.currentUid ?: return null
        return remote.fetchUser(uid)?.also { cachedUser = it }
    }

    fun signOut() {
        cachedUser = null
        remote.signOut()
    }
}
