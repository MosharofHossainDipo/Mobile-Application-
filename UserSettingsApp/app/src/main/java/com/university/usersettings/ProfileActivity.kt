package com.university.usersettings

import android.content.Context
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    private lateinit var etId: EditText
    private lateinit var etFullName: EditText
    private lateinit var spinnerDept: Spinner
    private lateinit var spinnerYear: Spinner
    private lateinit var etEmail: EditText
    private lateinit var tvWelcomeBanner: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Enable Up Navigation
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Profile Setup"

        // Initialize Views
        etId = findViewById(R.id.etId)
        etFullName = findViewById(R.id.etFullName)
        spinnerDept = findViewById(R.id.spinnerDept)
        spinnerYear = findViewById(R.id.spinnerYear)
        etEmail = findViewById(R.id.etEmail)
        tvWelcomeBanner = findViewById(R.id.tvWelcomeBanner)
        val btnSave = findViewById<Button>(R.id.btnSaveProfile)

        // Restore Profile Data
        restoreProfileData()

        btnSave.setOnClickListener {
            saveProfile()
        }
    }

    private fun saveProfile() {
        val prefs = getSharedPreferences("ProfilePrefs", Context.MODE_PRIVATE)
        val name = etFullName.text.toString()

        with(prefs.edit()) {
            putString("KEY_STUDENT_ID", etId.text.toString())
            putString("KEY_STUDENT_NAME", name)
            putString("KEY_DEPARTMENT", spinnerDept.selectedItem.toString())
            putString("KEY_YEAR", spinnerYear.selectedItem.toString())
            putString("KEY_EMAIL", etEmail.text.toString())
            apply()
        }

        // Update Banner immediately
        tvWelcomeBanner.text = "Welcome back, $name!"

        Toast.makeText(this, "Profile Updated Successfully", Toast.LENGTH_SHORT).show()
    }

    private fun restoreProfileData() {
        val prefs = getSharedPreferences("ProfilePrefs", Context.MODE_PRIVATE)

        val name = prefs.getString("KEY_STUDENT_NAME", "") ?: ""
        etFullName.setText(name)
        etId.setText(prefs.getString("KEY_STUDENT_ID", ""))
        etEmail.setText(prefs.getString("KEY_EMAIL", ""))

        // Update Welcome Banner
        if (name.isNotEmpty()) {
            tvWelcomeBanner.text = "Welcome back, $name!"
        } else {
            tvWelcomeBanner.text = "Welcome, Student!"
        }

        // Restore Department Spinner
        val dept = prefs.getString("KEY_DEPARTMENT", "")
        val deptAdapter = spinnerDept.adapter
        for (i in 0 until deptAdapter.count) {
            if (deptAdapter.getItem(i).toString() == dept) {
                spinnerDept.setSelection(i)
                break
            }
        }

        // Restore Year Spinner
        val year = prefs.getString("KEY_YEAR", "")
        val yearAdapter = spinnerYear.adapter
        for (i in 0 until yearAdapter.count) {
            if (yearAdapter.getItem(i).toString() == year) {
                spinnerYear.setSelection(i)
                break
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
