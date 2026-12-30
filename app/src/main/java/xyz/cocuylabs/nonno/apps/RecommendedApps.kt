package xyz.cocuylabs.nonno.apps

import androidx.annotation.StringRes
import xyz.cocuylabs.nonno.R

/** One app Nonno recommends (plan 027). The source, with each reason's facts and their sources, is docs/APPS-RECOMENDADAS.md. */
internal data class RecommendedApp(
    val packageName: String,
    @param:StringRes val name: Int,
    @param:StringRes val purpose: Int,
    @param:StringRes val why: Int,
    @param:StringRes val maker: Int,
)

/**
 * A short list JC keeps by hand, inside the APK (no internet). Each says why in facts that can be checked, never
 * «safe» (rule 11), whose app it is and that Nonno is not affiliated; «Install» opens its official Play listing, with
 * no referral, and the app then waits for the helper's PIN like any other.
 */
internal object RecommendedApps {
    val ALL: List<RecommendedApp> =
        listOf(
            RecommendedApp(
                packageName = BRAVE_PACKAGE,
                name = R.string.rec_brave_name,
                purpose = R.string.rec_brave_purpose,
                why = R.string.rec_brave_why,
                maker = R.string.rec_brave_maker,
            ),
        )
}
