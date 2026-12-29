/*
 * Search-only home screen. Modified version of Morphe patches, not made or endorsed by Morphe.
 * Based on DailyLimitFeedBlocker of https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.theme.ThemeUtils;
import app.morphe.extension.youtube.settings.YouTubeActivityHook;
import app.morphe.extension.youtube.shared.NavigationBar;

/**
 * Replaces every feed (Home, Subscriptions, Shorts, Explore) with a search bar and a button for the watch history.
 * <p>
 * Tap the bar to search. Tap and hold it to open the settings, as the navigation bar is hidden.
 */
@SuppressWarnings("unused")
public final class SearchOnlyHome {

    /**
     * Pages that are replaced. Channels, playlists and search results are not in this list,
     * so they still open normally from a search.
     */
    private static final Set<String> BLOCKED_BROWSE_IDS = new HashSet<>(Arrays.asList(
            "FEwhat_to_watch",
            "FEsubscriptions",
            "FEshorts",
            "FEexplore",
            "FEtrending"
    ));

    private static final String SEARCH_HINT = "Search YouTube";
    private static final String HISTORY_LABEL = "Watch history";

    /** Container of the feed below the toolbar. */
    private static final int CONTENTS_ID =
            ResourceUtils.getIdentifier(ResourceType.ID, "pane_fragment_contents");

    /** Bar of the toolbar and the views below it, such as the feed chips. */
    private static final int APP_BAR_ID =
            ResourceUtils.getIdentifier(ResourceType.ID, "appbar_layout");

    private static final int TOOLBAR_CONTAINER_ID =
            ResourceUtils.getIdentifier(ResourceType.ID, "toolbar_container");

    private static final class Page {
        final WeakReference<View> viewRef;
        final Set<View> hiddenViews = new HashSet<>();
        @Nullable
        View searchScreen;
        boolean blocked;

        Page(View view) {
            viewRef = new WeakReference<>(view);
        }
    }

    /** Browse pages and their view. Used only on the main thread. */
    private static final Map<NavigationBar.BrowsePage, Page> pages = new WeakHashMap<>();

    /**
     * Injection point. Called when a browse page creates its view.
     */
    public static void onBrowseViewCreated(NavigationBar.BrowsePage browsePage, @Nullable View view) {
        if (view == null) return;
        try {
            Page page = new Page(view);
            pages.put(browsePage, page);
            update(page, browsePage.patch_getBrowseId());
        } catch (Exception ex) {
            Logger.printException(() -> "onBrowseViewCreated failure", ex);
        }
    }

    /**
     * Injection point. Called when a browse page is shown.
     */
    public static void setBrowsePage(NavigationBar.BrowsePage browsePage, @Nullable String browseId) {
        try {
            Page page = pages.get(browsePage);
            if (page != null) {
                update(page, browsePage.patch_getBrowseId());
            }
        } catch (Exception ex) {
            Logger.printException(() -> "setBrowsePage failure", ex);
        }
    }

    private static void update(Page page, @Nullable String browseId) {
        View view = page.viewRef.get();
        if (view == null) return;
        ViewGroup contents = view.findViewById(CONTENTS_ID);
        if (contents == null) return;

        page.blocked = browseId != null && BLOCKED_BROWSE_IDS.contains(browseId);

        if (!page.blocked) {
            if (page.searchScreen != null) {
                page.searchScreen.setVisibility(View.GONE);
                for (View hidden : page.hiddenViews) {
                    hidden.setVisibility(View.VISIBLE);
                }
                page.hiddenViews.clear();
            }
            return;
        }

        if (page.searchScreen == null) {
            page.searchScreen = createSearchScreen(contents);
            // The feed can add or show its views after the page is shown, so hide them again.
            view.addOnLayoutChangeListener((v, left, top, right, bottom,
                                            oldLeft, oldTop, oldRight, oldBottom) -> {
                try {
                    if (page.blocked) {
                        hideFeed(page, v);
                    }
                } catch (Exception ex) {
                    Logger.printException(() -> "onLayoutChange failure", ex);
                }
            });
        }
        page.searchScreen.setVisibility(View.VISIBLE);
        hideFeed(page, view);
    }

    /**
     * Hides everything on the page except the toolbar and the search screen.
     */
    private static void hideFeed(Page page, View view) {
        ViewGroup contents = view.findViewById(CONTENTS_ID);
        if (contents != null) {
            hideChildren(page, contents, page.searchScreen);
        }
        ViewGroup appBar = view.findViewById(APP_BAR_ID);
        if (appBar != null) {
            hideChildren(page, appBar, appBar.findViewById(TOOLBAR_CONTAINER_ID));
        }
    }

    private static void hideChildren(Page page, ViewGroup parent, @Nullable View keep) {
        for (int i = 0, count = parent.getChildCount(); i < count; i++) {
            View child = parent.getChildAt(i);
            if (child != keep && child.getVisibility() == View.VISIBLE) {
                child.setVisibility(View.GONE);
                page.hiddenViews.add(child);
            }
        }
    }

    private static View createSearchScreen(ViewGroup contents) {
        Context context = contents.getContext();
        final int textColor = ThemeUtils.getAppForegroundColor();

        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(context, 28));
        // The text color, mostly transparent. This fits both the light and the dark theme.
        background.setColor((textColor & 0x00FFFFFF) | 0x1A000000);

        TextView searchBar = new TextView(context);
        searchBar.setText(SEARCH_HINT);
        searchBar.setContentDescription(SEARCH_HINT);
        searchBar.setTextColor((textColor & 0x00FFFFFF) | 0xB3000000);
        searchBar.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        searchBar.setGravity(Gravity.CENTER_VERTICAL);
        searchBar.setPadding(dp(context, 24), 0, dp(context, 24), 0);
        searchBar.setBackground(background);
        searchBar.setOnClickListener(NavigationBarPatch::openSearch);
        searchBar.setOnLongClickListener(v -> {
            YouTubeActivityHook.openSettings(v.getContext(), null);
            return true;
        });

        FrameLayout screen = new FrameLayout(context);
        screen.setClickable(true); // Touches must not reach the feed.

        TextView historyButton = new TextView(context);
        historyButton.setText(HISTORY_LABEL);
        historyButton.setTextColor((textColor & 0x00FFFFFF) | 0xB3000000);
        historyButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        historyButton.setGravity(Gravity.CENTER);
        historyButton.setPadding(dp(context, 24), 0, dp(context, 24), 0);
        historyButton.setOnClickListener(v -> openHistory(v.getContext()));

        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);
        column.addView(searchBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 56)));
        LinearLayout.LayoutParams historyParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(context, 48));
        historyParams.topMargin = dp(context, 16);
        column.addView(historyButton, historyParams);

        FrameLayout.LayoutParams columnParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        columnParams.leftMargin = columnParams.rightMargin = dp(context, 24);
        screen.addView(column, columnParams);

        contents.addView(screen, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return screen;
    }

    /**
     * Opens the watch history of YouTube.
     */
    private static void openHistory(Context context) {
        try {
            // YouTube ignores a link that is the same as the last one, so each link gets its own fragment.
            Uri history = Uri.parse("https://www.youtube.com/feed/history").buildUpon()
                    .fragment("search-only-" + UUID.randomUUID())
                    .build();
            context.startActivity(new Intent(Intent.ACTION_VIEW, history)
                    .setPackage(context.getPackageName())
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception ex) {
            Logger.printException(() -> "openHistory failure", ex);
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
