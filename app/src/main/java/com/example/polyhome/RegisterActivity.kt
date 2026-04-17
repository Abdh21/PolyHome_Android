package com.example.polyhome

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {

    private val api = Api()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnRegister.setOnClickListener {
            register(etLogin.text.toString(), etPassword.text.toString())
        }
    }

    private fun register(login: String, password: String) {
        api.post("https://polyhome.lesmoulinsdudev.com/api/users/register",
            RegisterBody(login, password),
            { responseCode ->
                runOnUiThread {
                    when (responseCode) {
                        200 -> Toast.makeText(this, "Compte créé !", Toast.LENGTH_SHORT).show()
                        409 -> Toast.makeText(this, "Login déjà utilisé", Toast.LENGTH_SHORT).show()
                        else -> Toast.makeText(this, "Erreur $responseCode", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}