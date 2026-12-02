package com.kgameguy.statusscreen.data.settings

import android.content.Context
import android.content.SharedPreferences

object SettingsPrefs {
    private const val FILE = "settings"

    fun open(context: Context): SharedPreferences {
        return context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    }
}
