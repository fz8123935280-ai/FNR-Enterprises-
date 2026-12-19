package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.ProductEntity
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.text.NumberFormat
import java.util.Locale

fun formatPrice(amount: Double): String {
    if (amount <= 0.0) return "Price on request"
    val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    formatter.maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
    return formatter.format(amount)
}

fun copyUriToInternalStorage(context: Context, uri: Uri, prefix: String): String? {
    return try {
        val dir = File(context.filesDir, "media").apply { mkdirs() }
        val file = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        } ?: return null
        file.absolutePath
    } catch (e: Exception) {
        null
    }
}

fun launchWhatsAppOrder(
    context: Context,
    whatsappNumber: String,
    product: ProductEntity
) {
    val cleanNumber = whatsappNumber.filter { it.isDigit() }.ifBlank { "919876543210" }
    val skuLine = if (product.sku.isNotBlank()) " (SKU: ${product.sku})" else ""
    val unitLine = if (product.unitLabel.isNotBlank()) "\nUnit / MOQ: ${product.unitLabel}" else ""
    val message = buildString {
        append("Hello FNR Enterprise, I would like to order:\n")
        append("*${product.title}*$skuLine")
        append("\nCategory: ${product.categoryName}")
        append(unitLine)
        append("\nPlease confirm availability.")
    }
    val encoded = URLEncoder.encode(message, "UTF-8")
    val waUri = Uri.parse("https://wa.me/$cleanNumber?text=$encoded")
    val waIntent = Intent(Intent.ACTION_VIEW, waUri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(waIntent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "No browser or WhatsApp app found to open order chat.",
            Toast.LENGTH_SHORT
        ).show()
    }
}

fun launchDialer(context: Context, phoneNumber: String) {
    val sanitized = phoneNumber.filter { it.isDigit() || it == '+' }.ifBlank { "+919876543210" }
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$sanitized")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Phone dialer unavailable on this device.", Toast.LENGTH_SHORT).show()
    }
}

fun launchShareApp(context: Context, message: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "FNR Enterprise — Retail & Wholesale")
        putExtra(Intent.EXTRA_TEXT, message)
    }
    val chooser = Intent.createChooser(sendIntent, "Share FNR Enterprise").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(chooser)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Unable to open share sheet.", Toast.LENGTH_SHORT).show()
    }
}
