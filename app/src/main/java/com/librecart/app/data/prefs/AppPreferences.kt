package com.librecart.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "librecart_prefs")

enum class AppThemeId(
    val key: String,
    val displayName: String,
    val group: String,
    val isDark: Boolean? // null = follows system
) {
    DEVICE("device", "Device Theme (Material You)", "System", null),
    LIGHT("light", "Light", "Standard", false),
    DARK("dark", "Dark", "Standard", true),
    AMOLED("amoled", "AMOLED Black (Battery Saver)", "Standard", true),
    CATPPUCCIN_LATTE("catppuccin_latte", "Catppuccin Latte", "Catppuccin", false),
    CATPPUCCIN_FRAPPE("catppuccin_frappe", "Catppuccin Frappé", "Catppuccin", true),
    CATPPUCCIN_MACCHIATO("catppuccin_macchiato", "Catppuccin Macchiato", "Catppuccin", true),
    CATPPUCCIN_MOCHA("catppuccin_mocha", "Catppuccin Mocha", "Catppuccin", true),
    NORD("nord", "Nord", "Linux", true),
    GRUVBOX_DARK("gruvbox_dark", "Gruvbox Dark", "Linux", true),
    DRACULA("dracula", "Dracula", "Linux", true),
    TOKYO_NIGHT("tokyo_night", "Tokyo Night", "Linux", true);

    companion object {
        fun fromKey(key: String?): AppThemeId =
            entries.firstOrNull { it.key == key } ?: DEVICE
    }
}

enum class CategoryDisplayPreference(val key: String, val label: String) {
    PER_CATEGORY("per_category", "Per-Category Choice"),
    ALWAYS_COLOR("always_color", "Colors Only"),
    PREFER_PHOTO("prefer_photo", "Photos When Set");

    companion object {
        fun fromKey(key: String?): CategoryDisplayPreference =
            entries.firstOrNull { it.key == key } ?: PER_CATEGORY
    }
}

enum class ItemSortOption(val key: String, val label: String) {
    A_Z("a_z", "Name (A → Z)"),
    Z_A("z_a", "Name (Z → A)"),
    BY_LIST("by_list", "Grocery List"),
    BY_CATEGORY("by_category", "Category"),
    BY_STORE("by_store", "Store"),
    NEWEST("newest", "Newest First"),
    OLDEST("oldest", "Oldest First");

    companion object {
        fun fromKey(key: String?): ItemSortOption =
            entries.firstOrNull { it.key == key } ?: A_Z
    }
}

data class UserPreferences(
    val themeId: AppThemeId = AppThemeId.DEVICE,
    val customAccentArgb: Long? = null,
    val categoryDisplayPreference: CategoryDisplayPreference = CategoryDisplayPreference.PER_CATEGORY,
    val keepScreenAwakeInRun: Boolean = false,
    val compactCards: Boolean = false,
    val groupListsByCategory: Boolean = true,
    val groupRunByCategory: Boolean = true,
    val allItemsSort: ItemSortOption = ItemSortOption.A_Z,
    val seeded: Boolean = false
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val THEME_ID = stringPreferencesKey("theme_id")
        val CUSTOM_ACCENT = longPreferencesKey("custom_accent_argb")
        val CATEGORY_DISPLAY = stringPreferencesKey("category_display_pref")
        val KEEP_SCREEN_AWAKE = booleanPreferencesKey("keep_screen_awake_in_run")
        val COMPACT_CARDS = booleanPreferencesKey("compact_cards")
        val GROUP_LISTS_BY_CAT = booleanPreferencesKey("group_lists_by_category")
        val GROUP_RUN_BY_CAT = booleanPreferencesKey("group_run_by_category")
        val ALL_ITEMS_SORT = stringPreferencesKey("all_items_sort")
        val SEEDED = booleanPreferencesKey("seeded_v1")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeId = AppThemeId.fromKey(prefs[Keys.THEME_ID]),
            customAccentArgb = prefs[Keys.CUSTOM_ACCENT],
            categoryDisplayPreference = CategoryDisplayPreference.fromKey(prefs[Keys.CATEGORY_DISPLAY]),
            keepScreenAwakeInRun = prefs[Keys.KEEP_SCREEN_AWAKE] ?: false,
            compactCards = prefs[Keys.COMPACT_CARDS] ?: false,
            groupListsByCategory = prefs[Keys.GROUP_LISTS_BY_CAT] ?: true,
            groupRunByCategory = prefs[Keys.GROUP_RUN_BY_CAT] ?: true,
            allItemsSort = ItemSortOption.fromKey(prefs[Keys.ALL_ITEMS_SORT]),
            seeded = prefs[Keys.SEEDED] ?: false
        )
    }

    suspend fun setTheme(themeId: AppThemeId) {
        context.dataStore.edit { it[Keys.THEME_ID] = themeId.key }
    }

    suspend fun setCustomAccent(argb: Long?) {
        context.dataStore.edit { prefs ->
            if (argb == null) prefs.remove(Keys.CUSTOM_ACCENT)
            else prefs[Keys.CUSTOM_ACCENT] = argb
        }
    }

    suspend fun setCategoryDisplayPreference(pref: CategoryDisplayPreference) {
        context.dataStore.edit { it[Keys.CATEGORY_DISPLAY] = pref.key }
    }

    suspend fun setKeepScreenAwakeInRun(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_AWAKE] = enabled }
    }

    suspend fun setCompactCards(compact: Boolean) {
        context.dataStore.edit { it[Keys.COMPACT_CARDS] = compact }
    }

    suspend fun setGroupListsByCategory(group: Boolean) {
        context.dataStore.edit { it[Keys.GROUP_LISTS_BY_CAT] = group }
    }

    suspend fun setGroupRunByCategory(group: Boolean) {
        context.dataStore.edit { it[Keys.GROUP_RUN_BY_CAT] = group }
    }

    suspend fun setAllItemsSort(sort: ItemSortOption) {
        context.dataStore.edit { it[Keys.ALL_ITEMS_SORT] = sort.key }
    }

    suspend fun markSeeded() {
        context.dataStore.edit { it[Keys.SEEDED] = true }
    }
}
