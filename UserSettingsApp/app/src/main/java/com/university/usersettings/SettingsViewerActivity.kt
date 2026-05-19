package com.university.usersettings

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class SettingsViewerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings_viewer)

        // Enable Up Navigation
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Saved Settings"

        val tvDisplay = findViewById<TextView>(R.id.tvDisplaySettings)
        val tvLastSaved = findViewById<TextView>(R.id.tvLastSaved)
        val tvPlaceholder = findViewById<TextView>(R.id.tvPlaceholder)
        val btnEdit = findViewById<Button>(R.id.btnEdit)

        // Read from AppSettings
        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val lastSavedTime = prefs.getLong("KEY_LAST_SAVED", 0L)

        if (lastSavedTime == 0L) {
            tvPlaceholder.visibility = View.VISIBLE
            tvDisplay.text = ""
        } else {
            tvPlaceholder.visibility = View.GONE

            val theme = prefs.getString("KEY_THEME", "Not Set")
            val notifications = if (prefs.getBoolean("KEY_NOTIFICATIONS", false)) "Enabled" else "Disabled"
            val language = prefs.getString("KEY_LANGUAGE", "Not Set")
            val fontSize = prefs.getInt("KEY_FONT_SIZE", 16)

            val displayContent = """
                Theme: $theme
                Notifications: $notifications
                Language: $language
                Font Size: ${fontSize}sp
            """.trimIndent()

            tvDisplay.text = displayContent

            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
            val date = Date(lastSavedTime)
            tvLastSaved.text = "Last Saved: ${sdf.format(date)}"
        }

        btnEdit.setOnClickListener {
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
