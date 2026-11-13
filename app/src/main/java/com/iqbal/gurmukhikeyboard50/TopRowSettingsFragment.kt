package com.iqbal.gurmukhikeyboard50

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceManager

class TopRowSettingsFragment : PreferenceFragmentCompat() {

    private val preferenceChangeListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        refreshKeyboard()
    }

    override fun onResume() {
        super.onResume()
        preferenceManager.sharedPreferences?.registerOnSharedPreferenceChangeListener(preferenceChangeListener)
    }

    override fun onPause() {
        super.onPause()
        preferenceManager.sharedPreferences?.unregisterOnSharedPreferenceChangeListener(preferenceChangeListener)
    }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.top_row_preferences, rootKey)
    }

    private fun refreshKeyboard() {
        val context = context ?: return
        val sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context)
        val intent = Intent(ImeConstants.ACTION_SETTINGS_CHANGED).apply {
            setPackage(context.packageName)
            for ((key, value) in sharedPrefs.all) {
                when (value) {
                    is Boolean -> putExtra(key, value)
                    is Int -> putExtra(key, value)
                    is Float -> putExtra(key, value)
                    is Long -> putExtra(key, value)
                    is String -> putExtra(key, value)
                }
            }
        }
        context.sendBroadcast(intent)
    }
}