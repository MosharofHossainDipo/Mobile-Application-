package com.university.studentauthapp

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.university.studentauthapp.R

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_forgot_password)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        auth = FirebaseAuth.getInstance()

        val etEmail = findViewById<EditText>(R.id.etResetEmail)
        val btnReset = findViewById<Button>(R.id.btnResetPassword)
        val progressBar = findViewById<ProgressBar>(R.id.progressBarReset)

        btnReset.setOnClickListener {

            val email = etEmail.text.toString().trim()

            if(email.isEmpty()){

                Snackbar.make(
                    btnReset,
                    "Email is required",
                    Snackbar.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()){

                Snackbar.make(
                    btnReset,
                    "Invalid email format",
                    Snackbar.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            progressBar.visibility = View.VISIBLE

            auth.sendPasswordResetEmail(email)
                .addOnCompleteListener {

                    progressBar.visibility = View.GONE

                    if(it.isSuccessful){

                        Toast.makeText(
                            this,
                            "Reset email sent. Check your inbox.",
                            Toast.LENGTH_LONG
                        ).show()

                        finish()

                    } else {

                        Snackbar.make(
                            btnReset,
                            it.exception?.message.toString(),
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                }
        }
    }

    override fun onSupportNavigateUp(): Boolean {

        finish()

        return true
    }
}