package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.net.URLEncoder

object ShareUtils {

    fun generateReminderMessage(
        personName: String,
        amountPaise: Long,
        isReceivable: Boolean,
        isHindi: Boolean
    ): String {
        val amountStr = CurrencyUtils.formatPaiseToRupees(amountPaise)
        return if (isHindi) {
            """
            नमस्कार $personName जी,

            आपके साथ मेरे हिसाब के अनुसार $amountStr बाकी हैं।

            कृपया सुविधानुसार भुगतान करने का कष्ट करें।

            धन्यवाद।
            मेरा हिसाब (MERA HISAAB)
            हर रुपये का पूरा हिसाब।
            """.trimIndent()
        } else {
            """
            Hello $personName,

            As per our ledger records on MERA HISAAB, an outstanding amount of $amountStr is pending.

            Kindly arrange the payment at your convenience.

            Thank you!
            MERA HISAAB
            """.trimIndent()
        }
    }

    fun generatePaymentReceivedMessage(
        personName: String,
        receivedPaise: Long,
        remainingPaise: Long,
        isHindi: Boolean
    ): String {
        val recStr = CurrencyUtils.formatPaiseToRupees(receivedPaise)
        val remStr = CurrencyUtils.formatPaiseToRupees(remainingPaise)
        return if (isHindi) {
            """
            नमस्कार $personName जी,

            आज आपका $recStr प्राप्त हुआ है।

            आपका शेष बकाया $remStr है।

            धन्यवाद।
            मेरा हिसाब (MERA HISAAB)
            """.trimIndent()
        } else {
            """
            Hello $personName,

            Payment of $recStr received successfully.

            Your remaining balance is $remStr.

            Thank you!
            MERA HISAAB
            """.trimIndent()
        }
    }

    fun sendWhatsApp(context: Context, phone: String, message: String) {
        try {
            val cleanPhone = phone.replace("+", "").replace("-", "").replace(" ", "").trim()
            val fullPhone = if (cleanPhone.length == 10) "91$cleanPhone" else cleanPhone
            val encodedMessage = URLEncoder.encode(message, "UTF-8")
            val uri = Uri.parse("https://api.whatsapp.com/send?phone=$fullPhone&text=$encodedMessage")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            // Fallback to general share intent if WhatsApp is not directly installed
            shareText(context, message, "Share via")
        }
    }

    fun sendSms(context: Context, phone: String, message: String) {
        try {
            val uri = Uri.parse("smsto:${phone.trim()}")
            val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
                putExtra("sms_body", message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            shareText(context, message, "Send SMS via")
        }
    }

    fun shareText(context: Context, text: String, title: String = "Share Account Details") {
        try {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, text)
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(shareIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open share menu", Toast.LENGTH_SHORT).show()
        }
    }

    fun sharePdf(context: Context, pdfFile: File, title: String = "Share Statement PDF") {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_STREAM, uri)
                type = "application/pdf"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "PDF generated: ${pdfFile.name}", Toast.LENGTH_LONG).show()
        }
    }
}
