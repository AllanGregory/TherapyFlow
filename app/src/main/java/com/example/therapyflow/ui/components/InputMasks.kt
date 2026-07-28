package com.example.therapyflow.ui.components

fun digitsOnly(value: String, maxLength: Int = Int.MAX_VALUE): String {
    return value.filter { it.isDigit() }.take(maxLength)
}

fun maskDate(value: String): String {
    val digits = digitsOnly(value, 8)
    return buildString {
        digits.forEachIndexed { index, char ->
            if (index == 2 || index == 4) append("/")
            append(char)
        }
    }
}

fun maskTime(value: String): String {
    val digits = digitsOnly(value, 4)
    return buildString {
        digits.forEachIndexed { index, char ->
            if (index == 2) append(":")
            append(char)
        }
    }
}

fun maskPhone(value: String): String {
    val digits = digitsOnly(value, 11)
    return buildString {
        if (digits.isNotEmpty()) append("(")
        digits.take(2).forEach { append(it) }
        if (digits.length >= 2) append(") ")
        val number = digits.drop(2)
        if (number.length <= 8) {
            number.forEachIndexed { index, char ->
                if (index == 4) append("-")
                append(char)
            }
        } else {
            number.forEachIndexed { index, char ->
                if (index == 5) append("-")
                append(char)
            }
        }
    }
}

fun maskMoney(value: String): String {
    val digits = digitsOnly(value, 12).trimStart('0').ifBlank { "0" }
    val cents = digits.padStart(3, '0')
    val integerPart = cents.dropLast(2).toLongOrNull()?.toString().orEmpty()
    val decimalPart = cents.takeLast(2)
    return "$integerPart,$decimalPart"
}

fun whatsappPhone(value: String): String {
    val digits = digitsOnly(value, 13)
    return when {
        digits.startsWith("55") -> digits
        digits.length in 10..11 -> "55$digits"
        else -> digits
    }
}
