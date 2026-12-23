package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppIntents
import com.example.data.ProductEntity
import com.example.data.ShopInfo
import com.example.ui.components.ProductImage
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepBlueContainer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OfferGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductEditorSheet(
    existingProduct: ProductEntity?,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf(existingProduct?.name ?: "") }
    var brand by remember { mutableStateOf(existingProduct?.brand ?: ShopInfo.BRANDS.first()) }
    var priceText by remember { mutableStateOf(existingProduct?.price?.toString() ?: "") }
    var originalPriceText by remember { mutableStateOf(existingProduct?.originalPrice?.toString() ?: "") }
    var ram by remember { mutableStateOf(existingProduct?.ram ?: "8 GB") }
    var storage by remember { mutableStateOf(existingProduct?.storage ?: "128 GB") }
    var processor by remember { mutableStateOf(existingProduct?.processor ?: "") }
    var camera by remember { mutableStateOf(existingProduct?.camera ?: "") }
    var battery by remember { mutableStateOf(existingProduct?.battery ?: "5000 mAh • Fast Charge") }
    var display by remember { mutableStateOf(existingProduct?.display ?: "6.7\" AMOLED 120Hz") }
    var colors by remember { mutableStateOf(existingProduct?.colors ?: "Midnight Black, Electric Blue") }
    var description by remember { mutableStateOf(existingProduct?.description ?: "") }
    var freeEarbuds by remember { mutableStateOf(existingProduct?.freeEarbudsOffer ?: true) }
    var earbudsName by remember { mutableStateOf(existingProduct?.freeEarbudsName ?: "TWS Wireless Earbuds") }
    var freeDelivery by remember { mutableStateOf(existingProduct?.freeDelivery ?: true) }
    var inStock by remember { mutableStateOf(existingProduct?.inStock ?: true) }
    var isFeatured by remember { mutableStateOf(existingProduct?.isFeatured ?: false) }
    var imageKey by remember { mutableStateOf(existingProduct?.imageKey ?: "flagship") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = AppIntents.copyPickedImageToInternalStorage(context, uri)
            if (savedPath != null) {
                imageKey = savedPath
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightNavy,
        contentColor = PureWhite,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existingProduct == null) "Add New Phone" else "Edit Phone Details",
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite)
                }
            }

            // Image Preview & Picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProductImage(
                    imageKey = imageKey,
                    contentDescription = "Selected phone photo",
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianBlack)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Product Photo",
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite
                    )
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanGlow),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("editor_pick_photo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pick From Gallery", maxLines = 1)
                    }
                }
            }

            // Built-in studio photo presets
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(ShopInfo.BUILT_IN_IMAGES) { option ->
                    val selected = imageKey == option.key
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) CyanGlow else HairlineBorder
                        ),
                        color = ObsidianBlack,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { imageKey = option.key }
                    ) {
                        Box {
                            Image(
                                painter = painterResource(option.drawableRes),
                                contentDescription = option.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(3.dp)
                                        .size(18.dp)
                                        .background(ElectricBlue, RoundedCornerShape(5.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Brand Selector
            Text(
                text = "Brand",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ShopInfo.BRANDS) { b ->
                    val selected = brand == b
                    FilterChip(
                        selected = selected,
                        onClick = { brand = b },
                        label = { Text(b) },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }

            EditorField(
                value = name,
                onValueChange = { name = it; errorMessage = null },
                label = "Phone Model Name *",
                placeholder = "e.g., V40 Pro 5G",
                testTag = "editor_name_input"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EditorField(
                    value = priceText,
                    onValueChange = { priceText = it.filter(Char::isDigit); errorMessage = null },
                    label = "Sale Price (₹) *",
                    placeholder = "29999",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f),
                    testTag = "editor_price_input"
                )
                EditorField(
                    value = originalPriceText,
                    onValueChange = { originalPriceText = it.filter(Char::isDigit) },
                    label = "MRP (₹)",
                    placeholder = "34999",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f),
                    testTag = "editor_mrp_input"
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EditorField(
                    value = ram,
                    onValueChange = { ram = it },
                    label = "RAM",
                    placeholder = "8 GB",
                    modifier = Modifier.weight(1f)
                )
                EditorField(
                    value = storage,
                    onValueChange = { storage = it },
                    label = "Storage",
                    placeholder = "256 GB",
                    modifier = Modifier.weight(1f)
                )
            }

            EditorField(
                value = display,
                onValueChange = { display = it },
                label = "Display",
                placeholder = "6.78\" Curved AMOLED 120Hz"
            )
            EditorField(
                value = processor,
                onValueChange = { processor = it },
                label = "Processor",
                placeholder = "Snapdragon 8 Elite / Dimensity 9200+"
            )
            EditorField(
                value = camera,
                onValueChange = { camera = it },
                label = "Camera",
                placeholder = "50 MP OIS + 8 MP UW"
            )
            EditorField(
                value = battery,
                onValueChange = { battery = it },
                label = "Battery & Charging",
                placeholder = "5500 mAh • 80W Fast Charge"
            )
            EditorField(
                value = colors,
                onValueChange = { colors = it },
                label = "Colors (comma separated)",
                placeholder = "Black, Blue, Silver"
            )
            EditorField(
                value = description,
                onValueChange = { description = it },
                label = "Description",
                placeholder = "Highlights and box warranty info",
                singleLine = false
            )

            // Offer & Inventory Toggles
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToggleRow(
                        label = "Free Earbuds Offer",
                        checked = freeEarbuds,
                        onCheckedChange = { freeEarbuds = it },
                        accent = OfferGold,
                        icon = Icons.Rounded.Headphones
                    )
                    if (freeEarbuds) {
                        EditorField(
                            value = earbudsName,
                            onValueChange = { earbudsName = it },
                            label = "Free Earbuds Model Name",
                            placeholder = "TWS Wireless Earbuds"
                        )
                    }
                    ToggleRow(
                        label = "Free Home Delivery",
                        checked = freeDelivery,
                        onCheckedChange = { freeDelivery = it },
                        accent = SuccessGreen,
                        icon = Icons.Rounded.LocalShipping
                    )
                    ToggleRow(
                        label = "In Stock",
                        checked = inStock,
                        onCheckedChange = { inStock = it },
                        accent = CyanGlow
                    )
                    ToggleRow(
                        label = "Featured on Top",
                        checked = isFeatured,
                        onCheckedChange = { isFeatured = it },
                        accent = ElectricBlue
                    )
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = DangerRed
                )
            }

            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val price = priceText.toLongOrNull() ?: 0L
                    val mrp = (originalPriceText.toLongOrNull() ?: price).coerceAtLeast(price)

                    when {
                        trimmedName.isEmpty() -> errorMessage = "Please enter the phone model name."
                        price <= 0L -> errorMessage = "Please enter a valid price greater than ₹0."
                        else -> {
                            onSave(
                                ProductEntity(
                                    id = existingProduct?.id ?: 0L,
                                    name = trimmedName,
                                    brand = brand,
                                    price = price,
                                    originalPrice = mrp,
                                    storage = storage.trim().ifBlank { "128 GB" },
                                    ram = ram.trim().ifBlank { "8 GB" },
                                    processor = processor.trim().ifBlank { "5G Octa-Core Processor" },
                                    camera = camera.trim().ifBlank { "50 MP AI Dual Camera" },
                                    battery = battery.trim().ifBlank { "5000 mAh Fast Charge" },
                                    display = display.trim().ifBlank { "6.7\" FHD+ AMOLED 120Hz" },
                                    colors = colors.trim().ifBlank { "Midnight Black, Blue" },
                                    description = description.trim().ifBlank {
                                        "100% genuine sealed-pack $brand $trimmedName available at ${ShopInfo.SHOP_NAME}, ${ShopInfo.ADDRESS_SHORT}."
                                    },
                                    freeEarbudsOffer = freeEarbuds,
                                    freeEarbudsName = if (freeEarbuds) earbudsName.trim().ifBlank { "TWS Wireless Earbuds" } else "",
                                    freeDelivery = freeDelivery,
                                    inStock = inStock,
                                    isFeatured = isFeatured,
                                    imageKey = imageKey,
                                    createdAt = existingProduct?.createdAt ?: System.currentTimeMillis()
                                )
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricBlue,
                    contentColor = PureWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("editor_save_button")
            ) {
                Text(
                    text = if (existingProduct == null) "Add Phone to Store" else "Save Changes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun EditorField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { if (placeholder.isNotEmpty()) Text(placeholder) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        maxLines = if (singleLine) 1 else 4,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ElectricBlue,
            unfocusedBorderColor = HairlineBorder,
            focusedContainerColor = DeepBlueContainer.copy(alpha = 0.15f),
            unfocusedContainerColor = ObsidianBlack.copy(alpha = 0.5f),
            focusedTextColor = PureWhite,
            unfocusedTextColor = PureWhite
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    )
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accent: androidx.compose.ui.graphics.Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite,
                fontWeight = FontWeight.Medium
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBlack,
                checkedTrackColor = accent
            )
        )
    }
}
