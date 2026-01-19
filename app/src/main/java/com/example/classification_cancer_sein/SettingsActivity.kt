package com.example.classification_cancer_sein

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import com.google.android.material.switchmaterial.SwitchMaterial
import androidx.appcompat.app.AppCompatDelegate

class SettingsActivity : BaseActivity() {

    private lateinit var switchTheme: SwitchMaterial
    private lateinit var spinnerLanguage: Spinner
    private lateinit var prefs: android.content.SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        switchTheme = findViewById(R.id.switchTheme)
        spinnerLanguage = findViewById(R.id.spinnerLanguage)

        val isDarkMode = prefs.getBoolean("dark_mode", false)
        switchTheme.isChecked = isDarkMode

        switchTheme.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("dark_mode", isChecked).apply()
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
            recreate()
        }

        val languages = arrayOf("Français", "Malagasy", "English")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, languages)
        spinnerLanguage.adapter = adapter

        val savedLangIndex = prefs.getInt("lang_index", 0)
        spinnerLanguage.setSelection(savedLangIndex)

        spinnerLanguage.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>, view: View?, position: Int, id: Long
            ) {
                if (position != savedLangIndex) {
                    prefs.edit().putInt("lang_index", position).apply()
                    recreate() // 🔄 Recharge pour appliquer la nouvelle locale
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }
}
