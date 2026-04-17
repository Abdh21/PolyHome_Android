package com.example.polyhome

import android.os.Bundle
import android.widget.Button
import android.widget.CalendarView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

class VacationActivity : AppCompatActivity() {

    private val api = Api()
    private var token = ""
    private var houseId = 0
    private var devicesList = listOf<Device>()
    private var departureDate = ""
    private var returnDate = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vacation)

        token = intent.getStringExtra("token") ?: ""
        houseId = intent.getIntExtra("houseId", 0)

        val calendarDeparture = findViewById<CalendarView>(R.id.calendarDeparture)
        val calendarReturn = findViewById<CalendarView>(R.id.calendarReturn)
        val tvDepartureDate = findViewById<TextView>(R.id.tvDepartureDate)
        val tvReturnDate = findViewById<TextView>(R.id.tvReturnDate)

        calendarDeparture.setOnDateChangeListener { _, year, month, day ->
            departureDate = String.format(Locale.getDefault(), "%02d/%02d/%d", day, month + 1, year)
            tvDepartureDate.text = getString(R.string.departure_date_label, departureDate)
            saveDates()
        }

        calendarReturn.setOnDateChangeListener { _, year, month, day ->
            returnDate = String.format(Locale.getDefault(), "%02d/%02d/%d", day, month + 1, year)
            tvReturnDate.text = getString(R.string.return_date_label, returnDate)
            saveDates()
        }

        findViewById<Button>(R.id.btnActivateVacation).setOnClickListener {
            activateVacationMode()
        }

        findViewById<Button>(R.id.btnReturnFromVacation).setOnClickListener {
            activateReturnMode()
        }

        loadDevices()
        loadSavedDates(tvDepartureDate, tvReturnDate)
    }

    private fun loadDevices() {
        api.get<DevicesResponse>(
            "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices",
            { responseCode, data ->
                runOnUiThread {
                    if (responseCode == 200 && data != null) {
                        devicesList = data.devices
                    }
                }
            },
            token
        )
    }

    private fun saveDates() {
        CoroutineScope(Dispatchers.IO).launch {
            VacationStorage(this@VacationActivity).saveDates(departureDate, returnDate)
        }
    }

    private fun loadSavedDates(tvDepartureDate: TextView, tvReturnDate: TextView) {
        CoroutineScope(Dispatchers.IO).launch {
            val storage = VacationStorage(this@VacationActivity)
            val saved = storage.getDates()
            departureDate = saved.first
            returnDate = saved.second
            runOnUiThread {
                if (departureDate.isNotEmpty()) {
                    tvDepartureDate.text = getString(R.string.departure_date_label, departureDate)
                }
                if (returnDate.isNotEmpty()) {
                    tvReturnDate.text = getString(R.string.return_date_label, returnDate)
                }
            }
        }
    }

    private fun activateVacationMode() {
        if (departureDate.isEmpty()) {
            Toast.makeText(this, getString(R.string.toast_no_departure), Toast.LENGTH_SHORT).show()
            return
        }
        for (device in devicesList) {
            when (device.type) {
                "rolling shutter" -> sendCommand(device, "CLOSE")
                "light" -> sendCommand(device, "TURN OFF")
            }
        }
        Toast.makeText(this, getString(R.string.toast_vacation_activated, departureDate), Toast.LENGTH_LONG).show()
    }

    private fun activateReturnMode() {
        if (returnDate.isEmpty()) {
            Toast.makeText(this, getString(R.string.toast_no_return), Toast.LENGTH_SHORT).show()
            return
        }
        for (device in devicesList) {
            when (device.type) {
                "rolling shutter" -> sendCommand(device, "OPEN")
                "light" -> sendCommand(device, "TURN ON")
            }
        }
        Toast.makeText(this, getString(R.string.toast_return_activated, returnDate), Toast.LENGTH_LONG).show()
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