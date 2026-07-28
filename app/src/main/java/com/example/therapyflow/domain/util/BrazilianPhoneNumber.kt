package com.example.therapyflow.domain.util

fun phoneDigitsOnly(value: String, maxLength: Int = Int.MAX_VALUE): String {
    return value.filter { it.isDigit() }.take(maxLength)
}

fun normalizeBrazilianPhone(value: String): String {
    return phoneDigitsOnly(value, 11)
}

fun formatBrazilianPhone(value: String): String {
    val digits = normalizeBrazilianPhone(value)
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
