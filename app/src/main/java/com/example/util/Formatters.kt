package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun formatRm(amount: Double): String {
    return String.format(Locale.US, "RM %.2f", amount)
}

fun formatRmCompact(amount: Double): String {
    return String.format(Locale.US, "%.2f", amount)
}

fun startOfTodayMillis(): Long {
    return startOfDayMillis(System.currentTimeMillis())
}

fun startOfDayMillis(timestampMillis: Long): Long {
    return Calendar.getInstance().apply {
        timeInMillis = timestampMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

fun endOfDayExclusiveMillis(dayStartMillis: Long): Long {
    return Calendar.getInstance().apply {
        timeInMillis = dayStartMillis
        add(Calendar.DAY_OF_YEAR, 1)
    }.timeInMillis
}

fun shiftDayStartMillis(dayStartMillis: Long, deltaDays: Int): Long {
    return Calendar.getInstance().apply {
        timeInMillis = dayStartMillis
        add(Calendar.DAY_OF_YEAR, deltaDays)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

fun localStartOfDayToUtcPickerMillis(localDayStartMillis: Long): Long {
    val localCal = Calendar.getInstance().apply { timeInMillis = localDayStartMillis }
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
            localCal.get(Calendar.YEAR),
            localCal.get(Calendar.MONTH),
            localCal.get(Calendar.DAY_OF_MONTH)
        )
    }
    return utcCal.timeInMillis
}

fun utcPickerMillisToLocalStartOfDay(utcMillis: Long): Long {
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = utcMillis
    }
    val localCal = Calendar.getInstance().apply {
        clear()
        set(
            utcCal.get(Calendar.YEAR),
            utcCal.get(Calendar.MONTH),
            utcCal.get(Calendar.DAY_OF_MONTH)
        )
    }
    return localCal.timeInMillis
}

private val timeShortFormatter = ThreadLocal.withInitial {
    SimpleDateFormat("hh:mm a", Locale.US)
}

private val dateShortFormatter = ThreadLocal.withInitial {
    SimpleDateFormat("d MMM yyyy", Locale.US)
}

fun formatTimeShort(timestampMillis: Long): String {
    return timeShortFormatter.get()!!.format(Date(timestampMillis))
}

fun formatDateShort(timestampMillis: Long): String {
    return dateShortFormatter.get()!!.format(Date(timestampMillis))
}

fun normalizeMalaysianWhatsAppNumber(rawPhone: String): String {
    val digitsOnly = rawPhone.filter { it.isDigit() }
    return when {
        digitsOnly.startsWith("60") -> digitsOnly
        digitsOnly.startsWith("0") -> "6$digitsOnly"
        digitsOnly.isNotEmpty() -> "60$digitsOnly"
        else -> ""
    }
}

fun buildBuku555WhatsAppMessage(customerName: String, balanceRm: Double): String {
    val formattedAmount = formatRmCompact(balanceRm)
    return "Hi $customerName, friendly reminder from our shop regarding your Buku 555 balance of RM$formattedAmount. Terima kasih!"
}
