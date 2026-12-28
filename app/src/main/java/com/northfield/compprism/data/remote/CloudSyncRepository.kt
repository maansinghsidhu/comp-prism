package com.northfield.compprism.data.remote

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.SetOptions
import com.northfield.compprism.domain.model.JobOffer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val signedInUid: String? = null,
    val signedInEmail: String? = null,
    val isBusy: Boolean = false,
    val lastSyncedEpochMs: Long = 0L,
    val statusMessage: String? = null,
)

class CloudSyncRepository(private val context: Context) {

    private val _state = MutableStateFlow(
        CloudSyncState(
            isFirebaseConfigured = FirebaseAvailability.isInitialized(context),
        ),
    )
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    fun refreshSession() {
        val auth = FirebaseAvailability.getTenantAuth(context)
        val user = auth?.currentUser
        _state.update {
            it.copy(
                isFirebaseConfigured = auth != null,
                signedInUid = user?.uid,
                signedInEmail = user?.email,
            )
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<Unit> {
        val auth = FirebaseAvailability.getTenantAuth(context)
        val clientId = FirebaseAvailability.getWebClientId(context)
        if (auth == null || clientId == null) {
            val msg = "Cloud sign-in is unavailable in offline preview mode."
            _state.update { it.copy(statusMessage = msg) }
            return Result.failure(IllegalStateException(msg))
        }

        _state.update { it.copy(isBusy = true, statusMessage = null) }
        return runCatching {
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(clientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val user = authResult.user
            _state.update {
                it.copy(
                    isBusy = false,
                    signedInUid = user?.uid,
                    signedInEmail = user?.email,
                    statusMessage = "Signed in as ${user?.email ?: "Pro Member"}",
                )
            }
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isBusy = false,
                    statusMessage = err.localizedMessage ?: "Sign-in canceled or unavailable.",
                )
            }
        }
    }

    fun signOut() {
        FirebaseAvailability.getTenantAuth(context)?.signOut()
        _state.update {
            it.copy(
                signedInUid = null,
                signedInEmail = null,
                statusMessage = "Signed out of cloud sync.",
            )
        }
    }

    suspend fun syncOffersToCloud(offers: List<JobOffer>): Result<Long> {
        val auth = FirebaseAvailability.getTenantAuth(context)
        val db = FirebaseAvailability.getNamedFirestore(context)
        val uid = auth?.currentUser?.uid
        if (auth == null || db == null || uid == null) {
            val msg = "Sign in on a Firebase-configured build to sync offers."
            _state.update { it.copy(statusMessage = msg) }
            return Result.failure(IllegalStateException(msg))
        }

        _state.update { it.copy(isBusy = true, statusMessage = null) }
        return runCatching {
            val now = System.currentTimeMillis()
            val collectionRef = db.collection("users")
                .document(uid)
                .collection("records")
                .document("job_offers")
                .collection("items")

            for (offer in offers) {
                val payload = mapOf(
                    "id" to offer.id,
                    "companyName" to offer.companyName,
                    "roleTitle" to offer.roleTitle,
                    "cityName" to offer.cityName,
                    "colaIndex" to offer.colaIndex,
                    "baseSalary" to offer.baseSalary,
                    "annualBaseGrowthPct" to offer.annualBaseGrowthPct,
                    "targetBonusPct" to offer.targetBonusPct,
                    "stretchBonusPct" to offer.stretchBonusPct,
                    "signOnTotal" to offer.signOnTotal,
                    "signOnClawbackMonths" to offer.signOnClawbackMonths,
                    "relocationBonus" to offer.relocationBonus,
                    "match401kPct" to offer.match401kPct,
                    "rsuTotalGrant" to offer.rsuTotalGrant,
                    "vestingCurve" to offer.vestingCurve.name,
                    "hasOneYearCliff" to offer.hasOneYearCliff,
                    "effectiveTaxRatePct" to offer.effectiveTaxRatePct,
                    "updatedAtEpochMs" to offer.updatedAtEpochMs,
                )
                collectionRef.document(offer.id).set(payload, SetOptions.merge()).await()
            }

            db.collection("users")
                .document(uid)
                .collection("backups")
                .document("latest")
                .set(
                    mapOf(
                        "offerCount" to offers.size,
                        "syncedAtEpochMs" to now,
                    ),
                    SetOptions.merge(),
                )
                .await()

            _state.update {
                it.copy(
                    isBusy = false,
                    lastSyncedEpochMs = now,
                    statusMessage = "Synced ${offers.size} offer(s) to cloud.",
                )
            }
            now
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isBusy = false,
                    statusMessage = err.localizedMessage ?: "Cloud sync failed.",
                )
            }
        }
    }
}
