package com.example.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.R
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

object ShopInfo {
    const val SHOP_NAME = "New Prakash Mobile"
    const val SHOP_DISPLAY_NAME = "NEW PRAKASH MOBILE"
    const val ADDRESS_SHORT = "Siwan, Bihar"
    const val ADDRESS_FULL = "Main Road, Near Station Chowk, Siwan, Bihar - 841226"
    const val WHATSAPP_NUMBER = "7070570501"
    const val WHATSAPP_E164 = "917070570501"
    const val STORE_HOURS = "10:00 AM – 9:30 PM (Open All Days)"
    const val DELIVERY_PROMISE = "Free Home Delivery in Siwan"

    val BRANDS = listOf(
        "Vivo",
        "Oppo",
        "Samsung",
        "Realme",
        "Redmi",
        "iPhone",
        "Motorola"
    )

    val BUILT_IN_IMAGES = listOf(
        StudioImageOption("flagship", "Titanium Flagship", R.drawable.img_phone_flagship),
        StudioImageOption("android", "Sapphire 5G", R.drawable.img_phone_android),
        StudioImageOption("camera", "Camera + Earbuds", R.drawable.img_phone_camera),
        StudioImageOption("hero", "Studio Showcase", R.drawable.img_hero_banner)
    )

    fun drawableForKey(key: String): Int = when (key) {
        "flagship" -> R.drawable.img_phone_flagship
        "android" -> R.drawable.img_phone_android
        "camera" -> R.drawable.img_phone_camera
        "hero" -> R.drawable.img_hero_banner
        else -> R.drawable.img_phone_flagship
    }

    fun isBuiltInImage(imageKey: String): Boolean =
        imageKey == "flagship" || imageKey == "android" || imageKey == "camera" || imageKey == "hero"

    fun formatInr(amount: Long): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        formatter.maximumFractionDigits = 0
        formatter.minimumFractionDigits = 0
        return formatter.format(amount)
    }

    fun discountPercent(price: Long, originalPrice: Long): Int {
        if (originalPrice <= price || originalPrice <= 0L) return 0
        return (((originalPrice - price) * 100.0) / originalPrice).toInt()
    }
}

data class StudioImageOption(
    val key: String,
    val label: String,
    val drawableRes: Int
)

object AppIntents {
    fun openWhatsAppMessage(context: Context, message: String): Boolean {
        val encoded = URLEncoder.encode(message, "UTF-8")
        val uri = Uri.parse("https://wa.me/${ShopInfo.WHATSAPP_E164}?text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun dialShop(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${ShopInfo.WHATSAPP_NUMBER}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun openMapsLocation(context: Context): Boolean {
        val query = Uri.encode("${ShopInfo.SHOP_NAME}, ${ShopInfo.ADDRESS_SHORT}")
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$query")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun buildSingleProductOrderMessage(
        product: ProductEntity,
        selectedColor: String
    ): String = buildString {
        appendLine("Hello *${ShopInfo.SHOP_NAME}*,")
        appendLine("I would like to order this mobile phone:")
        appendLine()
        appendLine("*${product.brand} ${product.name}*")
        appendLine("• Variant: ${product.ram} / ${product.storage}")
        appendLine("• Color: $selectedColor")
        appendLine("• Price: *${ShopInfo.formatInr(product.price)}*")
        if (product.freeEarbudsOffer) {
            val gift = product.freeEarbudsName.ifBlank { "Wireless Earbuds" }
            appendLine("• Offer: FREE $gift")
        }
        if (product.freeDelivery) {
            appendLine("• Delivery: FREE Home Delivery (${ShopInfo.ADDRESS_SHORT})")
        }
        appendLine()
        appendLine("Please confirm availability and delivery time.")
    }

    fun buildCartOrderMessage(items: List<CartItemWithProduct>, totalPrice: Long): String =
        buildString {
            appendLine("Hello *${ShopInfo.SHOP_NAME}*,")
            appendLine("I would like to place the following order:")
            appendLine()
            items.forEachIndexed { index, item ->
                val p = item.product
                val lineTotal = p.price * item.cartItem.quantity
                appendLine("${index + 1}. *${p.brand} ${p.name}* (${p.ram}/${p.storage}, ${item.cartItem.selectedColor})")
                appendLine("   Qty: ${item.cartItem.quantity} × ${ShopInfo.formatInr(p.price)} = ${ShopInfo.formatInr(lineTotal)}")
                if (p.freeEarbudsOffer) {
                    val gift = p.freeEarbudsName.ifBlank { "Wireless Earbuds" }
                    appendLine("   Gift: FREE $gift")
                }
            }
            appendLine()
            appendLine("*Total Payable: ${ShopInfo.formatInr(totalPrice)}*")
            appendLine("*Delivery: FREE Home Delivery (${ShopInfo.ADDRESS_SHORT})*")
            appendLine()
            appendLine("Please confirm my order. Thank you!")
        }

    fun copyPickedImageToInternalStorage(context: Context, sourceUri: Uri): String? {
        return try {
            val dir = File(context.filesDir, "product_images")
            if (!dir.exists()) dir.mkdirs()
            val outFile = File(dir, "phone_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }
}
