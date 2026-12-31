package com.paulosa.medcare.ui.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormats {
    private val day = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val time = SimpleDateFormat("HH:mm", Locale.US)

    fun today(): String = day.format(Date())
    fun formatDay(millis: Long): String = day.format(Date(millis))
    fun formatTime(hour: Int, minute: Int): String = "%02d:%02d".format(hour, minute)
    fun nowTime(): String = time.format(Date())
}
