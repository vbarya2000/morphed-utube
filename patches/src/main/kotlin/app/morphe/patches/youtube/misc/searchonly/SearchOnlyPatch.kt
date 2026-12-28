/*
 * Search-only home screen. Modified version of Morphe patches, not made or endorsed by Morphe.
 * Based on DailyLimitPatch of https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.youtube.misc.searchonly

import app.morphe.patcher.patch.patch
import app.morphe.patches.youtube.misc.extension.sharedExtensionPatch
import app.morphe.patches.youtube.misc.navigation.EXTENSION_BROWSE_PAGE_INTERFACE
import app.morphe.patches.youtube.misc.navigation.addBrowsePageHook
import app.morphe.patches.youtube.misc.navigation.addBrowseViewHook
import app.morphe.patches.youtube.misc.navigation.browseIdHookPatch
import app.morphe.patches.youtube.misc.settings.settingsPatch
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/SearchOnlyHome;"

@Suppress("unused")
val searchOnlyPatch = patch(
    name = "Search only home",
    description = "Replaces the Home, Subscriptions, Shorts and Explore feeds with a single search bar."
) {
    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        browseIdHookPatch
    )

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        addBrowseViewHook(
            "$EXTENSION_CLASS->onBrowseViewCreated(${EXTENSION_BROWSE_PAGE_INTERFACE}Landroid/view/View;)V"
        )
        addBrowsePageHook(
            "$EXTENSION_CLASS->setBrowsePage(${EXTENSION_BROWSE_PAGE_INTERFACE}Ljava/lang/String;)V"
        )
    }
}
