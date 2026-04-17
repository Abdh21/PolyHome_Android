package com.example.polyhome

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private val api = Api()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        findViewById<ImageView>(R.id.imgLogo).setColorFilter(
            resources.getColor(R.color.accent, theme)
        )

        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnGoRegister = findViewById<Button>(R.id.btnGoRegister)

        btnLogin.setOnClickListener {
            login(etLogin.text.toString(), etPassword.text.toString())
        }

        btnGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun login(login: String, password: String) {
        api.post<LoginBody, TokenResponse>(
            "https://polyhome.lesmoulinsdudev.com/api/users/auth",
            LoginBody(login, password),
            { responseCode, data ->
                runOnUiThread {
                    when (responseCode) {
                        200 -> {
                            val token = data?.token
                            if (token != null) {
                                CoroutineScope(Dispatchers.IO).launch {
                                    TokenStorage(this@LoginActivity).saveToken(token)
                                }
                                navigateToHouses(token)
                            }
                        }
                        404 -> Toast.makeText(this, "Identifiants incorrects", Toast.LENGTH_SHORT).show()
                        else -> Toast.makeText(this, "Erreur $responseCode", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    private fun navigateToHouses(token: String) {
        val intent = Intent(this, HousesActivity::class.java)
        intent.putExtra("token", token)
        startActivity(intent)
    }
}