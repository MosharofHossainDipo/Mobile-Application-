package com.university.studentauthapp

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.university.studentauthapp.R

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        val etEmail = findViewById<EditText>(R.id.etLoginEmail)

        val etPassword = findViewById<EditText>(R.id.etLoginPassword)

        val btnLogin = findViewById<Button>(R.id.btnLogin)

        val progressBar = findViewById<ProgressBar>(R.id.progressBarLogin)

        val tvForgotPassword = findViewById<TextView>(R.id.tvForgotPassword)

        val tvRegisterRedirect = findViewById<TextView>(R.id.tvRegisterRedirect)

        tvForgotPassword.setOnClickListener {

            startActivity(
                Intent(this, ForgotPasswordActivity::class.java)
            )
        }

        tvRegisterRedirect.setOnClickListener {

            startActivity(
                Intent(this, RegisterActivity::class.java
                )
            )
        }

        btnLogin.setOnClickListener {

            val email = etEmail.text.toString().trim()

            val password = etPassword.text.toString().trim()

            if(email.isEmpty() || password.isEmpty()){

                Snackbar.make(
                    btnLogin,
                    "All fields are required",
                    Snackbar.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()){

                Snackbar.make(
                    btnLogin,
                    "Invalid email format",
                    Snackbar.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            progressBar.visibility = View.VISIBLE

            auth.signInWithEmailAndPassword(
                email,
                password
            ).addOnCompleteListener {

                progressBar.visibility = View.GONE

                if(it.isSuccessful){

                    val intent = Intent(
                        this,
                        HomeActivity::class.java
                    )

                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(intent)

                    finish()

                } else {

                    Snackbar.make(
                        btnLogin,
                        it.exception?.message.toString(),
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}