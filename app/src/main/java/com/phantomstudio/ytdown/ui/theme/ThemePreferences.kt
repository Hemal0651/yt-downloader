package com.phantomstudio.ytdown.ui.theme

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Persists the user's appearance choice. Call initialize() from Application. */
object ThemePreferences {

    private const val PREFS_NAME = "appearance"
    private const val KEY_THEME = "theme_mode"

    private var prefs: SharedPreferences? = null

    private val _mode = MutableStateFlow(ThemeMode.DARK)
    val mode: StateFlow<ThemeMode> = _mode.asStateFlow()

    fun initialize(context: Context) {
        if (prefs != null) return
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = p
        val saved = p.getString(KEY_THEME, null)
        _mode.value = saved
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.DARK
    }

    fun setMode(mode: ThemeMode) {
        if (mode != _mode.value) {
            markBrowserThemeDirty()
        }
        _mode.value = mode
        prefs?.edit()?.putString(KEY_THEME, mode.name)?.apply()
    }

    @Volatile
    private var browserThemeDirty = false

    /** Marks that the next browser page load should refresh once for the theme. */
    fun markBrowserThemeDirty() {
        browserThemeDirty = true
    }

    /** Returns true once after a theme change, then resets the flag. */
    fun consumeBrowserThemeDirty(): Boolean {
        val dirty = browserThemeDirty
        browserThemeDirty = false
        return dirty
    }
}
