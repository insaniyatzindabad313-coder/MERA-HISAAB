package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.local.entity.PersonEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.model.DashboardSummary
import com.example.data.model.PersonBalance
import com.example.data.model.TransactionStatus
import java.io.File
import java.io.FileOutputStream

object PdfGenerator {

    /**
     * Generates a person's digital bahi account statement as a PDF file.
     */
    fun generatePersonStatementPdf(
        context: Context,
        person: PersonEntity,
        balance: PersonBalance,
        transactions: List<TransactionEntity>,
        isHindi: Boolean
    ): File {
        val pdfDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val sanitizedName = person.name.replace("[^a-zA-Z0-9]".toRegex(), "_")
        val file = File(pdfDir, "Statement_${sanitizedName}_${System.currentTimeMillis()}.pdf")

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // Standard A4 points
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply { isAntiAlias = true }

        // Header Background Navy Bar
        paint.color = Color.rgb(20, 43, 73) // #142B49
        canvas.drawRect(0f, 0f, 595f, 90f, paint)

        // Header Text
        paint.color = Color.WHITE
        paint.textSize = 22f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("MERA HISAAB (मेरा हिसाब)", 24f, 40f, paint)

        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("हर रुपये का पूरा हिसाब। • Digital Ledger Account Statement", 24f, 62f, paint)

        // Account Details Section
        var currentY = 120f
        paint.color = Color.rgb(23, 32, 51)
        paint.textSize = 15f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Account Statement: ${person.name}", 24f, currentY, paint)

        currentY += 18f
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Mobile: ${if (person.phone.isNotEmpty()) person.phone else "N/A"}", 24f, currentY, paint)
        canvas.drawText("Generated on: ${DateUtils.formatFullDateTime(System.currentTimeMillis())}", 340f, currentY, paint)

        // Summary Box
        currentY += 24f
        paint.color = Color.rgb(241, 245, 249)
        canvas.drawRoundRect(24f, currentY, 571f, currentY + 68f, 8f, 8f, paint)

        paint.color = Color.rgb(30, 41, 59)
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Total Given: ${CurrencyUtils.formatPaiseToRupees(balance.totalGivenPaise)}", 36f, currentY + 24f, paint)
        canvas.drawText("Received Back: ${CurrencyUtils.formatPaiseToRupees(balance.totalReceivedBackPaise)}", 300f, currentY + 24f, paint)
        canvas.drawText("Total Borrowed: ${CurrencyUtils.formatPaiseToRupees(balance.totalBorrowedPaise)}", 36f, currentY + 44f, paint)
        canvas.drawText("Total Repaid: ${CurrencyUtils.formatPaiseToRupees(balance.totalRepaidPaise)}", 300f, currentY + 44f, paint)

        // Net Balance line
        val netColor = if (balance.netReceivablePaise > 0L) Color.rgb(22, 163, 74) else Color.rgb(220, 38, 38)
        paint.color = netColor
        paint.textSize = 12f
        val netText = if (balance.netReceivablePaise > 0L)
            "Net Balance: ${CurrencyUtils.formatPaiseToRupees(balance.netReceivablePaise)} (TO RECEIVE)"
        else if (balance.netPayablePaise > 0L)
            "Net Balance: ${CurrencyUtils.formatPaiseToRupees(balance.netPayablePaise)} (TO PAY)"
        else
            "Net Balance: ₹0 (SETTLED)"
        canvas.drawText(netText, 36f, currentY + 62f, paint)

        // Table Header
        currentY += 95f
        paint.color = Color.rgb(226, 232, 240)
        canvas.drawRect(24f, currentY, 571f, currentY + 24f, paint)

        paint.color = Color.rgb(15, 23, 42)
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("DATE", 30f, currentY + 16f, paint)
        canvas.drawText("TYPE", 110f, currentY + 16f, paint)
        canvas.drawText("AMOUNT", 200f, currentY + 16f, paint)
        canvas.drawText("MODE", 300f, currentY + 16f, paint)
        canvas.drawText("NOTE / REFERENCE", 380f, currentY + 16f, paint)
        canvas.drawText("STATUS", 510f, currentY + 16f, paint)

        currentY += 28f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)

        // Draw transaction rows (up to 20 for single page summary)
        for (tx in transactions.take(22)) {
            val isCancelled = tx.status == TransactionStatus.CANCELLED.name
            paint.color = if (isCancelled) Color.GRAY else Color.rgb(30, 41, 59)
            paint.textSize = 9f

            canvas.drawText(DateUtils.formatDate(tx.transactionDate), 30f, currentY, paint)
            canvas.drawText(tx.type, 110f, currentY, paint)
            canvas.drawText(CurrencyUtils.formatPaiseToRupees(tx.amountPaise), 200f, currentY, paint)
            canvas.drawText(tx.paymentMethod, 300f, currentY, paint)
            val note = if (tx.description.isNotEmpty()) tx.description.take(18) else "-"
            canvas.drawText(note, 380f, currentY, paint)
            canvas.drawText(if (isCancelled) "CANCELLED" else "ACTIVE", 510f, currentY, paint)

            currentY += 18f
        }

        // Footer
        paint.color = Color.GRAY
        paint.textSize = 9f
        canvas.drawText("MERA HISAAB • Every rupee accounted for • Verified Digital Bahi Record", 24f, 820f, paint)

        document.finishPage(page)

        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()

        return file
    }

    /**
     * Generates comprehensive overall bahi-khata report as PDF.
     */
    fun generateOverallReportPdf(
        context: Context,
        summary: DashboardSummary,
        personBalances: List<PersonBalance>,
        isHindi: Boolean
    ): File {
        val pdfDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val file = File(pdfDir, "Overall_Bahi_Report_${System.currentTimeMillis()}.pdf")

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply { isAntiAlias = true }

        // Header Background
        paint.color = Color.rgb(20, 43, 73)
        canvas.drawRect(0f, 0f, 595f, 90f, paint)

        paint.color = Color.WHITE
        paint.textSize = 22f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("MERA HISAAB — मेरा हिसाब", 24f, 40f, paint)

        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Complete Digital Accounting & Ledger Report", 24f, 62f, paint)

        var currentY = 120f
        paint.color = Color.rgb(23, 32, 51)
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Executive Financial Summary", 24f, currentY, paint)

        currentY += 20f
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Total Outstanding Receivables: ${CurrencyUtils.formatPaiseToRupees(summary.totalReceivablePaise)}", 24f, currentY, paint)
        canvas.drawText("Total Outstanding Payables: ${CurrencyUtils.formatPaiseToRupees(summary.totalPayablePaise)}", 300f, currentY, paint)

        currentY += 16f
        canvas.drawText("Total Money Given: ${CurrencyUtils.formatPaiseToRupees(summary.totalGivenPaise)}", 24f, currentY, paint)
        canvas.drawText("Total Money Borrowed: ${CurrencyUtils.formatPaiseToRupees(summary.totalBorrowedPaise)}", 300f, currentY, paint)

        currentY += 16f
        canvas.drawText("Total Accounts: ${personBalances.size}", 24f, currentY, paint)
        canvas.drawText("Report Date: ${DateUtils.formatFullDateTime(System.currentTimeMillis())}", 300f, currentY, paint)

        // Person List Table
        currentY += 30f
        paint.color = Color.rgb(226, 232, 240)
        canvas.drawRect(24f, currentY, 571f, currentY + 22f, paint)

        paint.color = Color.rgb(15, 23, 42)
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("ACCOUNT NAME", 30f, currentY + 15f, paint)
        canvas.drawText("PHONE", 200f, currentY + 15f, paint)
        canvas.drawText("RECEIVABLE", 320f, currentY + 15f, paint)
        canvas.drawText("PAYABLE", 450f, currentY + 15f, paint)

        currentY += 28f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)

        for (b in personBalances.take(28)) {
            paint.textSize = 9f
            paint.color = Color.rgb(30, 41, 59)
            canvas.drawText(b.personName.take(24), 30f, currentY, paint)
            canvas.drawText(if (b.phone.isNotEmpty()) b.phone else "-", 200f, currentY, paint)

            paint.color = Color.rgb(22, 163, 74)
            canvas.drawText(CurrencyUtils.formatPaiseToRupees(b.netReceivablePaise), 320f, currentY, paint)

            paint.color = Color.rgb(220, 38, 38)
            canvas.drawText(CurrencyUtils.formatPaiseToRupees(b.netPayablePaise), 450f, currentY, paint)

            currentY += 18f
        }

        paint.color = Color.GRAY
        paint.textSize = 9f
        canvas.drawText("MERA HISAAB (मेरा हिसाब) • Generated securely from local digital bahi database.", 24f, 820f, paint)

        document.finishPage(page)

        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()

        return file
    }
}
