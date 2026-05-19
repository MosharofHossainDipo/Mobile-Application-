package com.university.usersettings

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat

class MainActivity : AppCompatActivity() {

    private lateinit var etStudentName: EditText
    private lateinit var rgTheme: RadioGroup
    private lateinit var swNotifications: SwitchCompat
    private lateinit var spinnerLanguage: Spinner
    private lateinit var sbFontSize: SeekBar
    private lateinit var tvFontSizeValue: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize Views
        etStudentName = findViewById(R.id.etStudentName)
        rgTheme = findViewById(R.id.rgTheme)
        swNotifications = findViewById(R.id.swNotifications)
        spinnerLanguage = findViewById(R.id.spinnerLanguage)
        sbFontSize = findViewById(R.id.sbFontSize)
        tvFontSizeValue = findViewById(R.id.tvFontSizeValue)

        // SeekBar Logic
        sbFontSize.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvFontSizeValue.text = "Font Size: ${progress + 12}sp"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Buttons
        findViewById<Button>(R.id.btnSave).setOnClickListener { saveSettings() }
        findViewById<Button>(R.id.btnReset).setOnClickListener { resetPreferences() }
        findViewById<Button>(R.id.btnViewSettings).setOnClickListener {
            startActivity(Intent(this, SettingsViewerActivity::class.java))
        }
        findViewById<View>(R.id.fabProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        restoreUI()
    }

    private fun saveSettings() {
        val appPrefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val profilePrefs = getSharedPreferences("ProfilePrefs", Context.MODE_PRIVATE)

        val selectedTheme = when (rgTheme.checkedRadioButtonId) {
            R.id.rbDark -> "dark"
            R.id.rbSystem -> "system"
            else -> "light"
        }

        appPrefs.edit().apply {
            putString("KEY_THEME", selectedTheme)
            putBoolean("KEY_NOTIFICATIONS", swNotifications.isChecked)
            putString("KEY_LANGUAGE", spinnerLanguage.selectedItem.toString())
            putInt("KEY_FONT_SIZE", sbFontSize.progress + 12)
            putLong("KEY_LAST_SAVED", System.currentTimeMillis())
            apply()
        }

        // Also save name to ProfilePrefs
        profilePrefs.edit().putString("KEY_STUDENT_NAME", etStudentName.text.toString()).apply()

        Toast.makeText(this, "Settings Saved!", Toast.LENGTH_SHORT).show()
    }

    private fun restoreUI() {
        val appPrefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val profilePrefs = getSharedPreferences("ProfilePrefs", Context.MODE_PRIVATE)

        // Restore Name
        etStudentName.setText(profilePrefs.getString("KEY_STUDENT_NAME", ""))

        // Restore Theme
        when (appPrefs.getString("KEY_THEME", "light")) {
            "light" -> findViewById<RadioButton>(R.id.rbLight).isChecked = true
            "dark" -> findViewById<RadioButton>(R.id.rbDark).isChecked = true
            "system" -> findViewById<RadioButton>(R.id.rbSystem).isChecked = true
        }

        // Restore Notifications
        swNotifications.isChecked = appPrefs.getBoolean("KEY_NOTIFICATIONS", true)

        // Restore Language
        val lang = appPrefs.getString("KEY_LANGUAGE", "English")
        val adapter = spinnerLanguage.adapter
        for (i in 0 until adapter.count) {
            if (adapter.getItem(i).toString() == lang) {
                spinnerLanguage.setSelection(i)
                break
            }
        }

        // Restore Font Size
        val fontSize = appPrefs.getInt("KEY_FONT_SIZE", 16)
        sbFontSize.progress = fontSize - 12
        tvFontSizeValue.text = "Font Size: ${fontSize}sp"
    }

    private fun resetPreferences() {
        getSharedPreferences("AppSettings", Context.MODE_PRIVATE).edit().clear().apply()
        getSharedPreferences("ProfilePrefs", Context.MODE_PRIVATE).edit().clear().apply()
        restoreUI()
        Toast.makeText(this, "Settings reset to default", Toast.LENGTH_SHORT).show()
    }
}
