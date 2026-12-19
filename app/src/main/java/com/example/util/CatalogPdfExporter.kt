package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.BannerSettingsEntity
import com.example.data.ProductEntity
import com.example.data.resolveDrawableRes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PdfExportResult(
    val file: File,
    val uri: Uri,
    val productCount: Int,
    val pageCount: Int,
    val categoryLabel: String
)

object CatalogPdfExporter {
    // A4 points at 72 DPI
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 32f

    suspend fun generateCatalogPdf(
        context: Context,
        products: List<ProductEntity>,
        bannerSettings: BannerSettingsEntity,
        categoryLabel: String,
        includePrices: Boolean
    ): Result<PdfExportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val pdfDocument = PdfDocument()
            val brandColor = Color.parseColor("#075E54")
            val brandDark = Color.parseColor("#04342C")
            val goldAccent = Color.parseColor("#D8B872")
            val surfaceBg = Color.parseColor("#F4F6F3")
            val cardBorder = Color.parseColor("#D5DDD9")
            val inkPrimary = Color.parseColor("#141E1B")
            val inkSecondary = Color.parseColor("#4B5A55")

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 0.8f
                color = cardBorder
            }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 20f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#D9EDE7")
                textSize = 10.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = goldAccent
                textSize = 9.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val itemTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = inkPrimary
                textSize = 12f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val itemBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = inkSecondary
                textSize = 9.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val pricePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = brandColor
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = inkSecondary
                textSize = 8.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }

            val dateText = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
            val logoBitmap = loadScaledBitmap(context, "res:img_fnr_logo", 72, 72)

            val grouped = products.groupBy { it.categoryName }.toSortedMap()
            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas

            fun drawHeader(isFirstPage: Boolean): Float {
                val headerHeight = if (isFirstPage) 92f else 54f
                bgPaint.color = brandDark
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), headerHeight, bgPaint)
                bgPaint.color = brandColor
                canvas.drawRect(0f, headerHeight - 4f, PAGE_WIDTH.toFloat(), headerHeight, bgPaint)

                if (isFirstPage && logoBitmap != null) {
                    val dest = RectF(MARGIN, 20f, MARGIN + 50f, 70f)
                    canvas.drawBitmap(logoBitmap, null, dest, null)
                }

                val textLeft = if (isFirstPage && logoBitmap != null) MARGIN + 62f else MARGIN
                canvas.drawText(
                    "FNR Enterprise",
                    textLeft,
                    if (isFirstPage) 43f else 33f,
                    titlePaint.apply { textSize = if (isFirstPage) 20f else 14f }
                )
                if (isFirstPage) {
                    canvas.drawText(
                        "RETAIL & WHOLESALE • $categoryLabel",
                        textLeft,
                        59f,
                        metaPaint
                    )
                    canvas.drawText(
                        "Call / WhatsApp: ${bannerSettings.phoneNumber}   |   Updated: $dateText",
                        textLeft,
                        74f,
                        subtitlePaint
                    )
                } else {
                    canvas.drawText(
                        "Product Catalog • $categoryLabel ($dateText)",
                        PAGE_WIDTH - MARGIN - 200f,
                        32f,
                        subtitlePaint
                    )
                }
                return headerHeight + 20f
            }

            fun drawFooter(currentPage: Int) {
                val lineY = PAGE_HEIGHT - 34f
                canvas.drawLine(MARGIN, lineY, PAGE_WIDTH - MARGIN, lineY, strokePaint)
                canvas.drawText(
                    "FNR Enterprise Retail & Wholesale • Direct Order: ${bannerSettings.whatsappNumber}",
                    MARGIN,
                    PAGE_HEIGHT - 19f,
                    footerPaint
                )
                val pageStr = "Page $currentPage"
                val w = footerPaint.measureText(pageStr)
                canvas.drawText(pageStr, PAGE_WIDTH - MARGIN - w, PAGE_HEIGHT - 19f, footerPaint)
            }

            var cursorY = drawHeader(isFirstPage = true)

            grouped.forEach { (catName, catProducts) ->
                if (cursorY > PAGE_HEIGHT - 140f) {
                    drawFooter(pageNumber)
                    pdfDocument.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    cursorY = drawHeader(isFirstPage = false)
                }

                // Category Section Banner
                bgPaint.color = surfaceBg
                val catRect = RectF(MARGIN, cursorY, PAGE_WIDTH - MARGIN, cursorY + 26f)
                canvas.drawRoundRect(catRect, 4f, 4f, bgPaint)
                bgPaint.color = brandColor
                canvas.drawRect(MARGIN, cursorY, MARGIN + 4f, cursorY + 26f, bgPaint)
                canvas.drawText(
                    "$catName (${catProducts.size})",
                    MARGIN + 12f,
                    cursorY + 17f,
                    itemTitlePaint.apply { textSize = 11.5f; color = brandDark }
                )
                cursorY += 34f

                catProducts.forEach { product ->
                    val cardHeight = 82f
                    if (cursorY + cardHeight > PAGE_HEIGHT - 46f) {
                        drawFooter(pageNumber)
                        pdfDocument.finishPage(page)
                        pageNumber++
                        pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                        page = pdfDocument.startPage(pageInfo)
                        canvas = page.canvas
                        cursorY = drawHeader(isFirstPage = false)
                    }

                    val cardRect = RectF(MARGIN, cursorY, PAGE_WIDTH - MARGIN, cursorY + cardHeight)
                    bgPaint.color = Color.WHITE
                    canvas.drawRoundRect(cardRect, 6f, 6f, bgPaint)
                    canvas.drawRoundRect(cardRect, 6f, 6f, strokePaint)

                    // Thumbnail
                    val thumbRect = RectF(MARGIN + 8f, cursorY + 8f, MARGIN + 96f, cursorY + cardHeight - 8f)
                    val bitmap = loadScaledBitmap(context, product.imageRef, 160, 120)
                    if (bitmap != null) {
                        canvas.drawBitmap(bitmap, null, thumbRect, null)
                        bitmap.recycle()
                    } else {
                        bgPaint.color = surfaceBg
                        canvas.drawRoundRect(thumbRect, 4f, 4f, bgPaint)
                    }

                    val infoX = MARGIN + 108f
                    val titleStr = ellipsize(product.title, itemTitlePaint.apply { textSize = 12f; color = inkPrimary }, PAGE_WIDTH - MARGIN - infoX - 10f)
                    canvas.drawText(titleStr, infoX, cursorY + 23f, itemTitlePaint)

                    val meta = buildString {
                        if (product.sku.isNotBlank()) append("SKU: ${product.sku}  •  ")
                        append(product.unitLabel)
                        append(if (product.inStock) "  •  In Stock" else "  •  Out of Stock")
                    }
                    canvas.drawText(meta, infoX, cursorY + 39f, itemBodyPaint)

                    if (product.description.isNotBlank()) {
                        val desc = ellipsize(product.description, itemBodyPaint, PAGE_WIDTH - MARGIN - infoX - 12f)
                        canvas.drawText(desc, infoX, cursorY + 54f, itemBodyPaint)
                    }

                    canvas.drawText(
                        "Order via WhatsApp: ${bannerSettings.whatsappNumber}",
                        infoX,
                        cursorY + 70f,
                        pricePaint
                    )

                    cursorY += cardHeight + 8f
                }
                cursorY += 8f
            }

            if (products.isEmpty()) {
                canvas.drawText(
                    "No products available in this selection.",
                    MARGIN,
                    cursorY + 30f,
                    itemBodyPaint
                )
            }

            drawFooter(pageNumber)
            pdfDocument.finishPage(page)
            logoBitmap?.recycle()

            val pdfDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val safeName = categoryLabel.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "_").trim('_')
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val outFile = File(pdfDir, "FNR_Catalog_${safeName}_$timestamp.pdf")
            FileOutputStream(outFile).use { fos ->
                pdfDocument.writeTo(fos)
            }
            pdfDocument.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            PdfExportResult(
                file = outFile,
                uri = uri,
                productCount = products.size,
                pageCount = pageNumber,
                categoryLabel = categoryLabel
            )
        }
    }

    private fun ellipsize(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var trimmed = text
        while (trimmed.length > 3 && paint.measureText("$trimmed…") > maxWidth) {
            trimmed = trimmed.dropLast(1)
        }
        return "$trimmed…"
    }

    private fun loadScaledBitmap(context: Context, imageRef: String, targetW: Int, targetH: Int): Bitmap? {
        return try {
            val raw = resolveDrawableRes(imageRef)?.let { resId ->
                BitmapFactory.decodeResource(context.resources, resId)
            } ?: run {
                val path = imageRef.removePrefix("file://")
                if (File(path).exists()) BitmapFactory.decodeFile(path) else null
            } ?: BitmapFactory.decodeResource(context.resources, R.drawable.img_prod_homeware)

            raw?.let { src ->
                val out = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(out)
                val srcRatio = src.width.toFloat() / src.height.toFloat()
                val dstRatio = targetW.toFloat() / targetH.toFloat()
                val srcRect = if (srcRatio > dstRatio) {
                    val cropW = (src.height * dstRatio).toInt()
                    val left = (src.width - cropW) / 2
                    Rect(left, 0, left + cropW, src.height)
                } else {
                    val cropH = (src.width / dstRatio).toInt()
                    val top = (src.height - cropH) / 2
                    Rect(0, top, src.width, top + cropH)
                }
                canvas.drawBitmap(src, srcRect, Rect(0, 0, targetW, targetH), Paint(Paint.FILTER_BITMAP_FLAG))
                if (src != out) src.recycle()
                out
            }
        } catch (e: Exception) {
            null
        }
    }

    fun sharePdf(context: Context, uri: Uri, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Share Catalog PDF"))
        } catch (e: Exception) {
            Toast.makeText(context, "Unable to share PDF file.", Toast.LENGTH_SHORT).show()
        }
    }

    fun viewPdf(context: Context, uri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Open Catalog PDF"))
        } catch (e: Exception) {
            Toast.makeText(context, "No PDF viewer installed. Use Share PDF to save or send it.", Toast.LENGTH_LONG).show()
        }
    }
}
