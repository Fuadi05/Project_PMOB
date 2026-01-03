package com.smartwaste.projekpmob1


import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener


class RegisterActivity : AppCompatActivity() {


    private lateinit var etUsername: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegister: Button


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)


        etUsername = findViewById(R.id.et_username_register)
        etEmail = findViewById(R.id.et_email_register)
        etPassword = findViewById(R.id.et_password_register)
        etConfirmPassword = findViewById(R.id.et_confirm_password)
        btnRegister = findViewById(R.id.btn_register)


        btnRegister.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()


            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            if (password != confirmPassword) {
                Toast.makeText(this, "Password tidak cocok", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            if (password.length < 6) {
                Toast.makeText(this, "Password minimal 6 karakter", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            registerUser(username, email, password)
        }
    }


    private fun registerUser(username: String, email: String, password: String) {
        val dbRef = FirebaseDatabase.getInstance().getReference("users")



        dbRef.orderByChild("username").equalTo(username)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        Toast.makeText(this@RegisterActivity, "Username sudah digunakan", Toast.LENGTH_SHORT).show()
                    } else {
                        // Create new user
                        val userId = dbRef.push().key
                        if (userId == null) {
                            Toast.makeText(this@RegisterActivity, "Error membuat user", Toast.LENGTH_SHORT).show()
                            return
                        }


                        val user = User(
                            userId = userId,
                            username = username,
                            email = email,
                            poin = 0,
                            totalLaporan = 0
                        )


                        val userMap = hashMapOf<String, Any>(
                            "userId" to userId,
                            "username" to username,
                            "email" to email,
                            "password" to password,
                            "poin" to 0,
                            "totalLaporan" to 0
                        )


                        dbRef.child(userId).setValue(userMap)
                            .addOnSuccessListener {
                                Toast.makeText(this@RegisterActivity, "Registrasi berhasil! Silakan login", Toast.LENGTH_SHORT).show()
                                finish()
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(this@RegisterActivity, "Gagal registrasi: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                    }
                }


                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@RegisterActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}

