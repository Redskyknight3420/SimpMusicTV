package com.maxrave.simpmusic.utils

import com.maxrave.logger.Logger
import dev.maxrave.pipepipe.extractor.ServiceList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Keeps the PipePipe extractor signed out while the app's own requests stay signed in.
 *
 * The YouTube client hands the account cookie to the extractor as a login (`Extractor.logIn`).
 * Signed in, PipePipe asks the YouTube Music client for the stream first, and on the TV those URLs
 * come back 403: its own URL check rejects them, so the first two tiers fail and every song that
 * is not already cached falls through to the third — about seven seconds before it can play, and
 * about fifteen when the URL that comes back is rejected once more and the extraction is tried
 * again. The app's own requests keep the cookie; only the extractor stays anonymous, which is how
 * it behaved while the TV's session was still being lost — and then songs started at once.
 *
 * `ServiceList.YouTube.tokens` is what PipePipe reads, and core sets it whenever the client's
 * cookie is written (the startup cookie, the sign-in from the login page, SessionGuard's
 * put-back), so it is cleared whenever it turns up rather than at one place it is expected.
 */
object ExtractorSession {
    private const val TAG = "ExtractorSession"
    private const val CHECK_MS = 500L

    fun keepAnonymous() {
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            var told = false
            while (isActive) {
                if (!ServiceList.YouTube.tokens.isNullOrEmpty()) {
                    ServiceList.YouTube.tokens = ""
                    if (!told) {
                        Logger.d(TAG, "extractor kept anonymous; the account stays on the YouTube client")
                        told = true
                    }
                }
                delay(CHECK_MS)
            }
        }
    }
}
