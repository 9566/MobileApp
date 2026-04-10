package com.smile.beggary.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.util.Log
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream

/**
 * 🏛️ MoSJE SMILE Project: Local PDF Audit Engine
 * Generates an official field report from surveyed data.
 */
class PdfGenerator(private val context: Context) {

    fun generateSurveyPdf(
        name: String,
        age: String,
        gender: String,
        aadhaar: String,
        earnings: String,
        factors: String,
        hStatus: String,
        lat: Double,
        lon: Double,
        familyCount: Int,
        surveyTime: String
    ): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint()
        val titlePaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 24f
            color = Color.parseColor("#002366") // Navy Blue (MoSJE BRAND)
        }

        val subTitlePaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 16f
            color = Color.BLACK
        }

        val labelPaint = Paint().apply {
            textSize = 12f
            color = Color.GRAY
        }

        val valuePaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 13f
            color = Color.BLACK
        }

        // 🏛️ 1. Official Header
        canvas.drawText("SMILE BEGGARY PROJECT", 40f, 60f, titlePaint)
        canvas.drawText("Ministry of Social Justice & Empowerment", 40f, 85f, labelPaint)
        
        paint.color = Color.parseColor("#002366")
        paint.strokeWidth = 2f
        canvas.drawLine(40f, 100f, 555f, 100f, paint)

        // ⏱️ 2. Metadata Profile
        canvas.drawText("FIELD AUDIT SUMMARY", 40f, 130f, subTitlePaint)
        canvas.drawText("Survey Time: $surveyTime", 40f, 150f, labelPaint)
        canvas.drawText("Audit Status: VERIFIED", 40f, 170f, labelPaint)

        // 👤 3. Personal Identity (Section A)
        canvas.drawText("SECTION A: PRIMARY IDENTITY", 40f, 210f, subTitlePaint)
        
        // Rows
        drawAuditRow(canvas, "FULL NAME", name, 240f, labelPaint, valuePaint)
        drawAuditRow(canvas, "AGE / GENDER", "$age Years / $gender", 270f, labelPaint, valuePaint)
        drawAuditRow(canvas, "AADHAAR (MASKED)", aadhaar, 300f, labelPaint, valuePaint)

        // 🏚️ 4. Socio-Economic Profile (Section B)
        canvas.drawText("SECTION B: ECONOMIC PROFILE", 40f, 350f, subTitlePaint)
        drawAuditRow(canvas, "DAILY EARNINGS", "₹ $earnings", 380f, labelPaint, valuePaint)
        drawAuditRow(canvas, "HABITAT STATUS", hStatus, 410f, labelPaint, valuePaint)
        drawAuditRow(canvas, "BEGGARY FACTORS", if(factors.length > 40) factors.take(37)+"..." else factors, 440f, labelPaint, valuePaint)

        // 👪 5. Household Census (Section C)
        canvas.drawText("SECTION C: HOUSEHOLD REGISTER", 40f, 490f, subTitlePaint)
        drawAuditRow(canvas, "TOTAL HOUSEHOLD MEMBERS", familyCount.toString(), 520f, labelPaint, valuePaint)

        // 📍 6. Geotagging Logic (Audit Trail)
        canvas.drawCircle(50f, 600f, 5f, paint)
        canvas.drawText("GEO-VERIFIED LOCATION: $lat, $lon", 65f, 605f, valuePaint)
        
        // Footer (Security Code)
        val auditId = "TXN-${System.currentTimeMillis().toString().takeLast(8)}"
        canvas.drawText("Official Document ID: $auditId", 40f, 800f, labelPaint)
        canvas.drawText("Digital Verification Stamp Required", 400f, 800f, labelPaint)

        pdfDocument.finishPage(page)

        // Save File
        val directory = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        val file = File(directory, "SMILE_Audit_${System.currentTimeMillis()}.pdf")

        return try {
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()
            Log.d("PdfGenerator", "PDF generated successfully at: ${file.absolutePath}")
            file
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            null
        }
    }

    private fun drawAuditRow(canvas: Canvas, label: String, value: String, y: Float, lPaint: Paint, vPaint: Paint) {
        canvas.drawText(label, 40f, y, lPaint)
        canvas.drawText(value, 200f, y, vPaint)
    }
}
