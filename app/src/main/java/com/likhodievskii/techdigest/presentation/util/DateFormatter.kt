package com.likhodievskii.techdigest.presentation.util

import java.text.DateFormat
import java.text.SimpleDateFormat

val formatter: DateFormat = SimpleDateFormat.getDateInstance(DateFormat.SHORT)

fun Long.toReadableDate() = formatter.format(this)