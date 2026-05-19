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

class RegisterActivity : AppCompatActivity() {

    lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirm = findViewById<EditText>(R.id.etConfirmPassword)

        val btnRegister = findViewById<Button>(R.id.btnRegister)

        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        val tvLogin = findViewById<TextView>(R.id.tvLogin)

        tvLogin.setOnClickListener {

            startActivity(
                Intent(this, LoginActivity::class.java)
            )

        }

        btnRegister.setOnClickListener {

            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val confirm = etConfirm.text.toString()

            if(name.isEmpty() ||
                email.isEmpty() ||
                password.isEmpty() ||
                confirm.isEmpty()){

                Snackbar.make(
                    btnRegister,
                    "All fields required",
                    Snackbar.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()){

                Snackbar.make(
                    btnRegister,
                    "Invalid email",
                    Snackbar.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            if(password.length < 8){

                Snackbar.make(
                    btnRegister,
                    "Password minimum 8 characters",
                    Snackbar.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            if(password != confirm){

                Snackbar.make(
                    btnRegister,
                    "Passwords do not match",
                    Snackbar.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            progressBar.visibility = View.VISIBLE

            auth.createUserWithEmailAndPassword(
                email,
                password
            ).addOnCompleteListener {

                progressBar.visibility = View.GONE

                if(it.isSuccessful){

                    startActivity(
                        Intent(this, HomeActivity::class.java)
                    )

                    finish()

                } else {

                    Snackbar.make(
                        btnRegister,
                        it.exception?.message.toString(),
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}