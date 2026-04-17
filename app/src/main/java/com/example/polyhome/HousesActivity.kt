package com.example.polyhome

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HousesActivity : AppCompatActivity() {

    private val api = Api()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_houses)

        val token = intent.getStringExtra("token") ?: ""
        val rvHouses = findViewById<RecyclerView>(R.id.rvHouses)
        rvHouses.layoutManager = LinearLayoutManager(this)

        loadHouses(token, rvHouses)
    }

    private fun loadHouses(token: String, rvHouses: RecyclerView) {
        api.get<List<House>>(
            "https://polyhome.lesmoulinsdudev.com/api/houses",
            { responseCode, data ->
                runOnUiThread {
                    if (responseCode == 200 && data != null) {
                        rvHouses.adapter = HousesAdapter(data) { house ->
                            navigateToDevices(token, house)
                        }
                    } else {
                        Toast.makeText(this, "Erreur $responseCode", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            token
        )
    }

    private fun navigateToDevices(token: String, house: House) {
        val intent = Intent(this, DevicesActivity::class.java)
        intent.putExtra("token", token)
        intent.putExtra("houseId", house.houseId)
        startActivity(intent)
    }
}