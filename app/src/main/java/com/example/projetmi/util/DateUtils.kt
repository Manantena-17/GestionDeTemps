package com.example.projetmi.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Numéro du jour (ex. 20261227), sans tenir compte de l'heure.
fun jour(millis: Long): Int =
    SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(millis)).toInt()
