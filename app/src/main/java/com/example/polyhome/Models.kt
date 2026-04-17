package com.example.polyhome

data class RegisterBody(val login: String, val password: String)
data class LoginBody(val login: String, val password: String)
data class TokenResponse(val token: String)
data class House(val houseId: Int, val owner: Boolean)
data class Device(
    val id: String,
    val type: String,
    val availableCommands: List<String>,
    val opening: Double? = null,
    val power: Double? = null
)
data class DevicesResponse(val devices: List<Device>)
data class CommandBody(val command: String)

data class GuestUser(val userLogin: String, val owner: Int)
data class GuestBody(val userLogin: String)