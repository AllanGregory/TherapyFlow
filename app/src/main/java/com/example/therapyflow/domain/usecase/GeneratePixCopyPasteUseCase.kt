package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.PixSettings

class GeneratePixCopyPasteUseCase {
    operator fun invoke(
        settings: PixSettings,
        amountInCents: Long? = null,
        description: String = "TherapyFlow"
    ): String {
        val amount = amountInCents ?: settings.defaultSessionAmountInCents
        if (settings.key.isBlank() || amount <= 0) return ""

        val payloadWithoutCrc = buildString {
            append(field("00", "01"))
            append(field("26", field("00", "br.gov.bcb.pix") + field("01", settings.key)))
            append(field("52", "0000"))
            append(field("53", "986"))
            append(field("54", formatAmount(amount)))
            append(field("58", "BR"))
            append(field("59", sanitizeMerchantName(description)))
            append(field("60", "BRASIL"))
            append(field("62", field("05", "***")))
            append("6304")
        }

        return payloadWithoutCrc + crc16(payloadWithoutCrc)
    }

    private fun field(id: String, value: String): String {
        return id + value.length.toString().padStart(2, '0') + value
    }

    private fun formatAmount(amountInCents: Long): String {
        return "%.2f".format(java.util.Locale.US, amountInCents / 100.0)
    }

    private fun sanitizeMerchantName(value: String): String {
        return value
            .uppercase()
            .filter { it.isLetterOrDigit() || it == ' ' }
            .take(25)
            .ifBlank { "THERAPYFLOW" }
    }

    private fun crc16(value: String): String {
        var crc = 0xFFFF
        value.toByteArray(Charsets.UTF_8).forEach { byte ->
            crc = crc xor ((byte.toInt() and 0xFF) shl 8)
            repeat(8) {
                crc = if ((crc and 0x8000) != 0) {
                    (crc shl 1) xor 0x1021
                } else {
                    crc shl 1
                }
                crc = crc and 0xFFFF
            }
        }

        return crc.toString(16).uppercase().padStart(4, '0')
    }
}
