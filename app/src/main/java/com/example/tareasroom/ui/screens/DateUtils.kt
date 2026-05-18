package com.example.tareasroom.ui.screens

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

fun Long.formatearFecha(): String = dateFormat.format(Date(this))

fun String.parseFecha(): Long? {
    return try {
        if (isBlank()) null else dateFormat.parse(this.trim())?.time
    } catch (e: Exception) {
        null
    }
}
