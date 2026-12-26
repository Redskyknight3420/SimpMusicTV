package com.maxrave.simpmusic.utils

import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.repository.AccountRepository
import com.maxrave.kotlinytmusicscraper.YouTube
import com.maxrave.logger.Logger
import kotlinx.coroutines.flow.first

/**
 * The sign-in the running app talks to YouTube with, checked against the one that is stored.
 *
 * Two things can leave a running app signed out while the account is still there: the YouTube client
 * in memory losing the cookie the whole app shares (the preferences still hold it), or the stored
 * preferences losing the account's keys (the saved account in the database still holds the cookie).
 * Both have been seen on a TV left paused in the background for a while: it came back showing the
 * account's avatar over the signed-out Home, and only signing in again — or restarting the app —
 * brought the account back. [restore] puts back whatever was lost and says whether it did, so the
 * screen can load again and the app log records what it found.
 */
class SessionGuard(
    private val dataStoreManager: DataStoreManager,
    private val accountRepository: AccountRepository,
    private val youTube: YouTube,
) {
    /** @return true when something was put back — the caller should then reload what it shows. */
    suspend fun restore(): Boolean {
        var healed = false

        // The preferences without a cookie, though the account it was signed in with is still saved.
        if (dataStoreManager.cookie.first().isEmpty()) {
            val used = runCatching { accountRepository.getUsedGoogleAccount().first() }.getOrNull()
            val cookie = used?.cache.orEmpty()
            if (used != null && cookie.isNotEmpty()) {
                Logger.w(TAG, "the stored sign-in was gone; put ${used.name}'s back from the saved account")
                dataStoreManager.putString(ACCOUNT_NAME, used.name)
                dataStoreManager.putString(ACCOUNT_THUMB, used.thumbnailUrl)
                dataStoreManager.setCookie(cookie, used.pageId, used.authUser)
                dataStoreManager.setLoggedIn(true)
                healed = true
            }
        }

        // The preferences fine, but the client in this process no longer holds what they say.
        val stored = dataStoreManager.cookie.first()
        if (stored.isNotEmpty() && youTube.cookie != stored) {
            Logger.w(TAG, "the YouTube client had lost the stored sign-in; put it back")
            youTube.cookie = stored
            youTube.pageId = dataStoreManager.pageId.first().ifEmpty { null }
            youTube.authUser = dataStoreManager.authUser.first()
            healed = true
        }
        return healed
    }

    private companion object {
        const val TAG = "Session"

        // The keys the account is shown under; SettingsViewModel and WelcomeScreen write them under the
        // same names.
        const val ACCOUNT_NAME = "AccountName"
        const val ACCOUNT_THUMB = "AccountThumbUrl"
    }
}
