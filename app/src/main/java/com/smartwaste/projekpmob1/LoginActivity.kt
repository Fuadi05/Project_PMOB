package com.smartwaste.projekpmob1


import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener


class LoginActivity : AppCompatActivity() {


    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvRegister: TextView


    override fun onCreate(savedInstanceState: Bundle?) {

        installSplashScreen()


        super.onCreate(savedInstanceState)


        setContentView(R.layout.activity_login)



        val sharedPref = getSharedPreferences("SmartWastePrefs", Context.MODE_PRIVATE)
        val userId = sharedPref.getString("userId", null)
        if (userId != null) {
            navigateToMain()
            return
        }



        etUsername = findViewById(R.id.et_username)
        etPassword = findViewById(R.id.et_password)
        btnLogin = findViewById(R.id.btn_login)
        tvRegister = findViewById(R.id.tv_register)


        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()


            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Username dan password harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            loginUser(username, password)
        }


        tvRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }


    private fun loginUser(username: String, password: String) {
        val dbRef = FirebaseDatabase.getInstance().getReference("users")


        dbRef.orderByChild("username").equalTo(username)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        for (userSnapshot in snapshot.children) {
                            val user = userSnapshot.getValue(User::class.java)
                            if (user != null) {
                                val storedPassword = userSnapshot.child("password").getValue(String::class.java)
                                if (storedPassword == password) {
                                    val sharedPref = getSharedPreferences("SmartWastePrefs", Context.MODE_PRIVATE)
                                    with(sharedPref.edit()) {
                                        putString("userId", user.userId)
                                        putString("username", user.username)
                                        apply()
                                    }
                                    Toast.makeText(this@LoginActivity, "Login berhasil!", Toast.LENGTH_SHORT).show()
                                    navigateToMain()
                                } else {
                                    Toast.makeText(this@LoginActivity, "Password salah", Toast.LENGTH_SHORT).show()
                                }
                                return
                            }
                        }
                    } else {
                        Toast.makeText(this@LoginActivity, "Username tidak ditemukan", Toast.LENGTH_SHORT).show()
                    }
                }


                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@LoginActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }


    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}

