package com.example.disenio

import android.content.Context
import android.content.SharedPreferences

object PreferencesHelper {
    private const val PREFS_NAME = "modoPrefs"

    fun guardarModo(context: Context, clave: String, valor: Boolean) {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(clave, valor).apply()
    }

    fun recuperarModo(context: Context, clave: String): Boolean {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(clave, false)
    }
}
