package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ProductEntity
import com.example.data.ShopInfo
import com.example.ui.components.BrandPill
import com.example.ui.components.FreeEarbudsBadge
import com.example.ui.components.GlassSurfaceCard
import com.example.ui.components.ProductImage
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepBlueContainer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OfferGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

@Composable
fun AdminScreen(
    allProducts: List<ProductEntity>,
    filteredProducts: List<ProductEntity>,
    searchQuery: String,
    isUnlocked: Boolean,
    pinError: String?,
    onUnlock: (String) -> Unit,
    onLock: () -> Unit,
    onClearPinError: () -> Unit,
    onChangePin: (String) -> Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSaveProduct: (ProductEntity) -> Unit,
    onQuickUpdatePrice: (ProductEntity, Long) -> Unit,
    onToggleStock: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isUnlocked) {
        AdminPinGate(
            pinError = pinError,
            onUnlock = onUnlock,
            onClearError = onClearPinError,
            modifier = modifier
        )
        return
    }

    var showEditor by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var priceEditProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var deleteConfirmProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showChangePinDialog by remember { mutableStateOf(false) }

    val inStockCount = remember(allProducts) { allProducts.count { it.inStock } }
    val offersCount = remember(allProducts) { allProducts.count { it.freeEarbudsOffer } }
    val brandCount = remember(allProducts) { allProducts.map { it.brand }.distinct().size }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("admin_product_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Admin Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Admin Panel",
                            style = MaterialTheme.typography.headlineLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Manage phones, prices & earbuds offers",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanGlow
                        )
                    }
                    Row {
                        IconButton(
                            onClick = { showChangePinDialog = true },
                            modifier = Modifier.testTag("admin_change_pin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = stringResource(R.string.cd_change_pin),
                                tint = CyanGlow
                            )
                        }
                        IconButton(
                            onClick = onLock,
                            modifier = Modifier.testTag("admin_lock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = stringResource(R.string.cd_lock_admin),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // KPI Summary Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminStatCard("Total", allProducts.size.toString(), ElectricBlue, Modifier.weight(1f))
                    AdminStatCard("In Stock", inStockCount.toString(), SuccessGreen, Modifier.weight(1f))
                    AdminStatCard("Offers", offersCount.toString(), OfferGold, Modifier.weight(1f))
                    AdminStatCard("Brands", brandCount.toString(), CyanGlow, Modifier.weight(1f))
                }
            }

            // Admin Search
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search catalog to edit…") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = CyanGlow)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_search_input")
                )
            }

            // Inventory Product Rows
            items(filteredProducts, key = { "admin_${it.id}" }) { product ->
                AdminProductCard(
                    product = product,
                    onQuickPriceClick = { priceEditProduct = product },
                    onEditClick = {
                        editingProduct = product
                        showEditor = true
                    },
                    onToggleStock = { onToggleStock(product) },
                    onDeleteClick = { deleteConfirmProduct = product }
                )
            }
        }

        FloatingActionButton(
            onClick = {
                editingProduct = null
                showEditor = true
            },
            containerColor = ElectricBlue,
            contentColor = PureWhite,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("admin_add_product_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Text(
                    text = stringResource(R.string.admin_add_product),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showEditor) {
        ProductEditorSheet(
            existingProduct = editingProduct,
            onDismiss = { showEditor = false },
            onSave = { updated ->
                onSaveProduct(updated)
                showEditor = false
            }
        )
    }

    priceEditProduct?.let { target ->
        QuickPriceDialog(
            product = target,
            onDismiss = { priceEditProduct = null },
            onConfirm = { newPrice ->
                onQuickUpdatePrice(target, newPrice)
                priceEditProduct = null
            }
        )
    }

    deleteConfirmProduct?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteConfirmProduct = null },
            containerColor = MidnightNavy,
            title = { Text("Delete ${target.brand} ${target.name}?", color = PureWhite) },
            text = {
                Text(
                    text = stringResource(R.string.admin_delete_message),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(target)
                        deleteConfirmProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DangerRed,
                        contentColor = PureWhite
                    ),
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmProduct = null }) {
                    Text("Cancel", color = CyanGlow)
                }
            }
        )
    }

    if (showChangePinDialog) {
        ChangePinDialog(
            onDismiss = { showChangePinDialog = false },
            onSave = { newPin ->
                if (onChangePin(newPin)) {
                    showChangePinDialog = false
                }
            }
        )
    }
}

@Composable
private fun AdminPinGate(
    pinError: String?,
    onUnlock: (String) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pinInput by remember { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassSurfaceCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = ElectricBlue.copy(alpha = 0.55f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                DeepBlueContainer.copy(alpha = 0.4f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(DeepBlueContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = CyanGlow,
                        modifier = Modifier.size(38.dp)
                    )
                }
                Text(
                    text = "Store Owner Admin",
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.admin_unlock_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        if (it.length <= 4) {
                            pinInput = it.filter(Char::isDigit)
                            onClearError()
                        }
                    },
                    label = { Text("4-Digit Admin PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = pinError != null,
                    supportingText = {
                        if (pinError != null) Text(pinError, color = DangerRed)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pin_input")
                )

                Button(
                    onClick = { onUnlock(pinInput) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricBlue,
                        contentColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_unlock_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LockOpen,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Unlock Admin Panel", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun AdminStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AdminProductCard(
    product: ProductEntity,
    onQuickPriceClick: () -> Unit,
    onEditClick: () -> Unit,
    onToggleStock: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_product_card_${product.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProductImage(
                    imageKey = product.imageKey,
                    contentDescription = product.name,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianBlack)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BrandPill(brand = product.brand)
                        if (product.freeEarbudsOffer) {
                            Icon(
                                imageVector = Icons.Rounded.Headphones,
                                contentDescription = "Free earbuds offer active",
                                tint = OfferGold,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${ShopInfo.formatInr(product.price)}  •  ${product.ram}/${product.storage}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyanGlow,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Stock Toggle Pill (48dp touch height)
                Surface(
                    onClick = onToggleStock,
                    shape = RoundedCornerShape(10.dp),
                    color = if (product.inStock) SuccessContainer else DangerContainer,
                    border = BorderStroke(
                        1.dp,
                        if (product.inStock) SuccessGreen.copy(alpha = 0.5f) else DangerRed.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Text(
                            text = if (product.inStock) "In Stock" else "Out",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (product.inStock) SuccessGreen else DangerRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onQuickPriceClick,
                    shape = RoundedCornerShape(10.dp),
                    color = DeepBlueContainer,
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_price_btn_${product.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CurrencyRupee,
                            contentDescription = null,
                            tint = CyanGlow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Update Price",
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite
                        )
                    }
                }

                Row {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.testTag("admin_edit_btn_${product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.cd_edit_product),
                            tint = CyanGlow,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.testTag("admin_delete_btn_${product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_product),
                            tint = DangerRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickPriceDialog(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    var priceInput by remember { mutableStateOf(product.price.toString()) }
    var invalid by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightNavy,
        title = {
            Text(
                text = "Update Price",
                color = PureWhite,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${product.brand} ${product.name}",
                    color = CyanGlow,
                    style = MaterialTheme.typography.titleSmall
                )
                OutlinedTextField(
                    value = priceInput,
                    onValueChange = {
                        priceInput = it.filter(Char::isDigit)
                        invalid = false
                    },
                    label = { Text("New Price (₹)") },
                    singleLine = true,
                    isError = invalid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_price_input")
                )
                if (invalid) {
                    Text("Enter a valid price above ₹0", color = DangerRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = priceInput.toLongOrNull() ?: 0L
                    if (value > 0L) onConfirm(value) else invalid = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = PureWhite),
                modifier = Modifier.testTag("quick_price_save_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = CyanGlow)
            }
        }
    )
}

@Composable
private fun ChangePinDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var newPin by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightNavy,
        title = { Text("Change Admin PIN", color = PureWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Set a new 4-digit numeric PIN for the Admin Panel.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = newPin,
                    onValueChange = {
                        if (it.length <= 4) {
                            newPin = it.filter(Char::isDigit)
                            invalid = false
                        }
                    },
                    label = { Text("New 4-Digit PIN") },
                    singleLine = true,
                    isError = invalid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (invalid) {
                    Text("PIN must be exactly 4 digits.", color = DangerRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (newPin.length == 4) onSave(newPin) else invalid = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = PureWhite)
            ) {
                Text("Update PIN")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = CyanGlow)
            }
        }
    )
}
