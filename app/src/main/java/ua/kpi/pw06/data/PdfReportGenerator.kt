package ua.kpi.pw06.data

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PdfReportGenerator(private val context: Context) {
    fun generate(metrics: List<LightingMetric>): File {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        drawPage(page.canvas, metrics, pageNumber = 1, totalPages = 2)
        document.finishPage(page)

        val page2Info = PdfDocument.PageInfo.Builder(595, 842, 2).create()
        val page2 = document.startPage(page2Info)
        drawAnalyticsPage(page2.canvas, metrics)
        document.finishPage(page2)

        val out = File(context.filesDir, "reports").also { it.mkdirs() }
        val file = File(out, "iot_lighting_report_${System.currentTimeMillis()}.pdf")
        file.outputStream().use { document.writeTo(it) }
        document.close()
        return file
    }

    private fun drawPage(canvas: Canvas, metrics: List<LightingMetric>, pageNumber: Int, totalPages: Int) {
        val title = Paint().apply {
            color = Color.rgb(15, 61, 62)
            textSize = 20f
            isFakeBoldText = true
        }
        val body = Paint().apply {
            color = Color.DKGRAY
            textSize = 12f
        }
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        canvas.drawText("IoT Lighting network report", 40f, 50f, title)
        canvas.drawText("Generated: $stamp", 40f, 75f, body)
        canvas.drawText("Variant 13 · PW06 advanced", 40f, 95f, body)
        canvas.drawText("Zones sampled: ${metrics.size}", 40f, 120f, body)

        var y = 160f
        canvas.drawText("Zone metrics table", 40f, y, title.apply { textSize = 14f })
        y += 24f
        canvas.drawText("Zone", 40f, y, body)
        canvas.drawText("Lux", 180f, y, body)
        canvas.drawText("Power kW", 260f, y, body)
        canvas.drawText("Status", 380f, y, body)
        y += 16f
        metrics.take(12).forEach { m ->
            canvas.drawText(m.zone, 40f, y, body)
            canvas.drawText("%.0f".format(m.lux), 180f, y, body)
            canvas.drawText("%.2f".format(m.powerKw), 260f, y, body)
            canvas.drawText(m.status, 380f, y, body)
            y += 18f
        }
        canvas.drawText("Page $pageNumber / $totalPages", 250f, 800f, body)
    }

    private fun drawAnalyticsPage(canvas: Canvas, metrics: List<LightingMetric>) {
        val title = Paint().apply {
            color = Color.rgb(15, 61, 62)
            textSize = 18f
            isFakeBoldText = true
        }
        val body = Paint().apply {
            color = Color.DKGRAY
            textSize = 12f
        }
        val bar = Paint().apply { color = Color.rgb(232, 184, 109) }
        canvas.drawText("Analytics and chart", 40f, 50f, title)
        val avg = LightingAnalytics.averagePower(metrics)
        val daily = LightingAnalytics.estimatedDailyKwh(avg)
        canvas.drawText("Average power: %.3f kW".format(avg), 40f, 90f, body)
        canvas.drawText("Estimated daily energy: %.2f kWh".format(daily), 40f, 110f, body)
        canvas.drawText("Power by zone", 40f, 150f, title.apply { textSize = 14f })

        val maxPower = metrics.maxOfOrNull { it.powerKw }?.coerceAtLeast(0.01f) ?: 1f
        var y = 180f
        metrics.take(8).forEach { m ->
            val width = (m.powerKw / maxPower) * 400f
            canvas.drawRect(40f, y, 40f + width, y + 16f, bar)
            canvas.drawText("${m.zone} ${"%.2f".format(m.powerKw)} kW", 40f, y + 30f, body)
            y += 48f
        }
        canvas.drawText(
            "Report explains lighting load for lobby, hallway, office and parking zones.",
            40f,
            760f,
            body
        )
        canvas.drawText("Page 2 / 2", 250f, 800f, body)
    }
}
