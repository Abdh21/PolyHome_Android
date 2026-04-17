package com.example.polyhome

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class GuestsActivity : AppCompatActivity() {

    private val api = Api()
    private var token = ""
    private var houseId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_guests)

        token = intent.getStringExtra("token") ?: ""
        houseId = intent.getIntExtra("houseId", 0)

        val rvGuests = findViewById<RecyclerView>(R.id.rvGuests)
        rvGuests.layoutManager = LinearLayoutManager(this)

        findViewById<Button>(R.id.btnAddGuest).setOnClickListener {
            val login = findViewById<EditText>(R.id.etGuestLogin).text.toString()
            addGuest(login, rvGuests)
        }

        loadGuests(rvGuests)
    }

    private fun loadGuests(rvGuests: RecyclerView) {
        api.get<List<GuestUser>>(
            "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/users",
            { responseCode, data ->
                runOnUiThread {
                    if (responseCode == 200 && data != null) {
                        rvGuests.adapter = GuestsAdapter(data) { guest ->
                            removeGuest(guest.userLogin, rvGuests)
                        }
                    } else {
                        Toast.makeText(this, "Erreur $responseCode", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            token
        )
    }

    private fun addGuest(login: String, rvGuests: RecyclerView) {
        api.post(
            "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/users",
            GuestBody(login),
            { responseCode ->
                runOnUiThread {
                    when (responseCode) {
                        200 -> {
                            Toast.makeText(this, "Invité ajouté !", Toast.LENGTH_SHORT).show()
                            loadGuests(rvGuests)
                        }
                        409 -> Toast.makeText(this, "Utilisateur déjà invité", Toast.LENGTH_SHORT).show()
                        else -> Toast.makeText(this, "Erreur $responseCode", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            token
        )
    }

    private fun removeGuest(login: String, rvGuests: RecyclerView) {
        api.delete(
            "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/users",
            GuestBody(login),
            { responseCode ->
                runOnUiThread {
                    when (responseCode) {
                        200 -> {
                            Toast.makeText(this, "Accès supprimé", Toast.LENGTH_SHORT).show()
                            loadGuests(rvGuests)
                        }
                        else -> Toast.makeText(this, "Erreur $responseCode", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            token
        )
    }
}