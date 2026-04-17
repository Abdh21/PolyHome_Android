package com.example.polyhome

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DevicesActivity : AppCompatActivity() {

    private val api = Api()
    private var devicesList = listOf<Device>()
    private var token = ""
    private var houseId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_devices)

        token = intent.getStringExtra("token") ?: ""
        houseId = intent.getIntExtra("houseId", 0)

        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        tvTitle.text = getString(R.string.title_house, houseId)

        val rvDevices = findViewById<RecyclerView>(R.id.rvDevices)
        rvDevices.layoutManager = LinearLayoutManager(this)

        findViewById<Button>(R.id.btnManageGuests).setOnClickListener {
            navigateToGuests()
        }

        findViewById<Button>(R.id.btnVacationMode).setOnClickListener {
            navigateToVacation()
        }

        findViewById<Button>(R.id.btnOpenAll).setOnClickListener {
            openAllShutters()
        }

        findViewById<Button>(R.id.btnCloseAll).setOnClickListener {
            closeAllShutters()
        }

        findViewById<Button>(R.id.btnOpenGarage).setOnClickListener {
            confirmGarageCommand("OPEN")
        }

        findViewById<Button>(R.id.btnCloseGarage).setOnClickListener {
            confirmGarageCommand("CLOSE")
        }

        findViewById<Button>(R.id.btnNightMode).setOnClickListener {
            activateNightMode()
        }

        findViewById<Button>(R.id.btnDayMode).setOnClickListener {
            activateDayMode()
        }

        findViewById<Button>(R.id.btnFilterAll).setOnClickListener {
            filterDevices("all", rvDevices)
        }

        findViewById<Button>(R.id.btnFilterShutters).setOnClickListener {
            filterDevices("rolling shutter", rvDevices)
        }

        findViewById<Button>(R.id.btnFilterLights).setOnClickListener {
            filterDevices("light", rvDevices)
        }

        findViewById<Button>(R.id.btnFilterGarage).setOnClickListener {
            filterDevices("garage door", rvDevices)
        }

        loadDevices(rvDevices)
    }

    private fun loadDevices(rvDevices: RecyclerView) {
        api.get<DevicesResponse>(
            "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices",
            { responseCode, data ->
                runOnUiThread {
                    if (responseCode == 200 && data != null) {
                        devicesList = data.devices
                        rvDevices.adapter = DevicesAdapter(devicesList) { device, command ->
                            sendCommand(device, command)
                        }
                    } else {
                        Toast.makeText(this, "Erreur $responseCode", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            token
        )
    }

    private fun filterDevices(type: String, rvDevices: RecyclerView) {
        val filteredList = if (type == "all") devicesList
        else devicesList.filter { it.type == type }
        rvDevices.adapter = DevicesAdapter(filteredList) { device, command ->
            sendCommand(device, command)
        }
    }

    private fun navigateToGuests() {
        val intent = Intent(this, GuestsActivity::class.java)
        intent.putExtra("token", token)
        intent.putExtra("houseId", houseId)
        startActivity(intent)
    }

    private fun navigateToVacation() {
        val intent = Intent(this, VacationActivity::class.java)
        intent.putExtra("token", token)
        intent.putExtra("houseId", houseId)
        startActivity(intent)
    }

    private fun activateNightMode() {
        for (device in devicesList) {
            when (device.type) {
                "rolling shutter" -> sendCommand(device, "CLOSE")
                "light" -> sendCommand(device, "TURN OFF")
            }
        }
        Toast.makeText(this, getString(R.string.toast_night_mode), Toast.LENGTH_SHORT).show()
    }

    private fun activateDayMode() {
        for (device in devicesList) {
            when (device.type) {
                "rolling shutter" -> sendCommand(device, "OPEN")
                "light" -> sendCommand(device, "TURN ON")
            }
        }
        Toast.makeText(this, getString(R.string.toast_day_mode), Toast.LENGTH_SHORT).show()
    }

    private fun openAllShutters() {
        for (device in devicesList) {
            if (device.type == "rolling shutter") {
                sendCommand(device, "OPEN")
            }
        }
        Toast.makeText(this, getString(R.string.toast_open_all), Toast.LENGTH_SHORT).show()
    }

    private fun closeAllShutters() {
        for (device in devicesList) {
            if (device.type == "rolling shutter") {
                sendCommand(device, "CLOSE")
            }
        }
        Toast.makeText(this, getString(R.string.toast_close_all), Toast.LENGTH_SHORT).show()
    }

    private fun confirmGarageCommand(command: String) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.label_garage))
            .setMessage(
                if (command == "OPEN") getString(R.string.dialog_open_garage)
                else getString(R.string.dialog_close_garage)
            )
            .setPositiveButton(getString(R.string.btn_confirm)) { _, _ ->
                for (device in devicesList) {
                    if (device.type == "garage door") {
                        sendCommand(device, command)
                    }
                }
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    private fun sendCommand(device: Device, command: String) {
        api.post(
            "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices/${device.id}/command",
            CommandBody(command),
            { responseCode ->
                runOnUiThread {
                    if (responseCode != 200)
                        Toast.makeText(this, "Erreur $responseCode", Toast.LENGTH_SHORT).show()
                }
            },
            token
        )
    }
}