package com.university.studentauthapp

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.university.studentauthapp.R
import java.text.SimpleDateFormat
import java.util.*

class HomeActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_home)

        auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser

        val tvAvatar = findViewById<TextView>(R.id.tvAvatar)
        val tvEmail = findViewById<TextView>(R.id.tvEmail)
        val tvUid = findViewById<TextView>(R.id.tvUid)
        val etNewPassword = findViewById<EditText>(R.id.etNewPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val btnUpdatePassword = findViewById<Button>(R.id.btnUpdatePassword)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        val btnDelete = findViewById<Button>(R.id.btnDeleteAccount)

        currentUser?.let { user ->

            val email = user.email ?: "No Email"

            tvEmail.text = "Email: $email"
            tvUid.text = "UID: ${user.uid.take(8)}"
            tvAvatar.text = email.first().uppercase()
        }

        btnLogout.setOnClickListener {

            auth.signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        btnUpdatePassword.setOnClickListener {

            val newPassword = etNewPassword.text.toString()

            val confirmPassword = etConfirmPassword.text.toString()

            if(newPassword.isEmpty() ||
                confirmPassword.isEmpty()){

                Snackbar.make(
                    btnUpdatePassword,
                    "All fields required",
                    Snackbar.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            if(newPassword.length < 8){

                Snackbar.make(
                    btnUpdatePassword,
                    "Password must be at least 8 characters",
                    Snackbar.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            if(newPassword != confirmPassword){

                Snackbar.make(
                    btnUpdatePassword,
                    "Passwords do not match",
                    Snackbar.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            currentUser?.updatePassword(newPassword)
                ?.addOnCompleteListener {

                    if(it.isSuccessful){

                        Toast.makeText(
                            this,
                            "Password updated successfully",
                            Toast.LENGTH_LONG
                        ).show()

                        etNewPassword.text.clear()
                        etConfirmPassword.text.clear()

                    } else {

                        Snackbar.make(
                            btnUpdatePassword,
                            it.exception?.message.toString(),
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                }
        }

        btnDelete.setOnClickListener {

            AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage(
                    "Are you sure you want to delete your account?"
                )
                .setPositiveButton("Yes") { _, _ ->

                    currentUser?.delete()
                        ?.addOnCompleteListener {

                            if(it.isSuccessful){

                                Toast.makeText(
                                    this,
                                    "Account deleted",
                                    Toast.LENGTH_LONG
                                ).show()

                                val intent = Intent(
                                    this,
                                    LoginActivity::class.java
                                )

                                intent.flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                                startActivity(intent)

                                finish()

                            } else {

                                Snackbar.make(
                                    btnDelete,
                                    it.exception?.message.toString(),
                                    Snackbar.LENGTH_LONG
                                ).show()
                            }
                        }
                }

                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun onStart() {
        super.onStart()

        if(auth.currentUser == null){

            startActivity(
                Intent(this, LoginActivity::class.java)
            )

            finish()
        }
    }
}