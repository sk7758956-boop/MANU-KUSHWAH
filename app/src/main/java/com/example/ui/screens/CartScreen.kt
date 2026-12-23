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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CartItemWithProduct
import com.example.data.ShopInfo
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FreeEarbudsBadge
import com.example.ui.components.GlassSurfaceCard
import com.example.ui.components.ProductImage
import com.example.ui.components.WhatsAppOrderButton
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepBlueContainer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OfferGold
import com.example.ui.theme.OfferGoldContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.CartSummary

@Composable
fun CartScreen(
    cartSummary: CartSummary,
    onIncreaseQty: (Long, Int) -> Unit,
    onDecreaseQty: (Long, Int) -> Unit,
    onRemoveItem: (Long) -> Unit,
    onClearCart: () -> Unit,
    onBrowsePhones: () -> Unit,
    onProductClick: (Long) -> Unit,
    onWhatsAppOrderAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Shopping Cart",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (cartSummary.totalCount > 0) {
                        "${cartSummary.totalCount} item(s) • Free Delivery in ${ShopInfo.ADDRESS_SHORT}"
                    } else {
                        "Free Home Delivery on all orders"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (cartSummary.items.isNotEmpty()) {
                TextButton(
                    onClick = onClearCart,
                    modifier = Modifier.testTag("clear_cart_button")
                ) {
                    Text(
                        text = "Clear",
                        color = DangerRed,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        if (cartSummary.items.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Rounded.ShoppingCart,
                    title = stringResource(R.string.empty_cart_title),
                    subtitle = stringResource(R.string.empty_cart_subtitle),
                    actionLabel = stringResource(R.string.browse_phones),
                    onAction = onBrowsePhones
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("cart_items_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Free Earbuds Gift Banner if any eligible item in cart
                if (cartSummary.freeEarbudsCount > 0) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = OfferGoldContainer,
                            border = BorderStroke(1.dp, OfferGold.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Headphones,
                                    contentDescription = null,
                                    tint = OfferGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "You get ${cartSummary.freeEarbudsCount} FREE Wireless Earbuds gift(s) with this order!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OfferGold,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                items(cartSummary.items, key = { it.cartItem.productId }) { item ->
                    CartItemRow(
                        item = item,
                        onOpenProduct = { onProductClick(item.product.id) },
                        onIncrease = {
                            onIncreaseQty(item.product.id, item.cartItem.quantity + 1)
                        },
                        onDecrease = {
                            onDecreaseQty(item.product.id, item.cartItem.quantity - 1)
                        },
                        onRemove = { onRemoveItem(item.product.id) }
                    )
                }

                // Price Summary Card
                item {
                    GlassSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = ElectricBlue.copy(alpha = 0.45f)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Order Summary",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            SummaryLine("Total MRP", ShopInfo.formatInr(cartSummary.totalMrp))
                            SummaryLine(
                                label = "Store Discount",
                                value = "- ${ShopInfo.formatInr(cartSummary.totalSavings)}",
                                valueColor = CyanGlow
                            )
                            SummaryLine(
                                label = "Home Delivery (${ShopInfo.ADDRESS_SHORT})",
                                value = "FREE",
                                valueColor = SuccessGreen
                            )
                            if (cartSummary.freeEarbudsCount > 0) {
                                SummaryLine(
                                    label = "Free Earbuds (${cartSummary.freeEarbudsCount})",
                                    value = "INCLUDED",
                                    valueColor = OfferGold
                                )
                            }
                            HorizontalDivider(color = HairlineBorder)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total Payable",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = ShopInfo.formatInr(cartSummary.totalPrice),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            WhatsAppOrderButton(
                                text = "Order All on WhatsApp",
                                onClick = onWhatsAppOrderAll,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cart_whatsapp_order_button")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalShipping,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "WhatsApp: ${ShopInfo.WHATSAPP_NUMBER} • Pay on Delivery / UPI",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItemWithProduct,
    onOpenProduct: () -> Unit,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit
) {
    val product = item.product
    val qty = item.cartItem.quantity

    Surface(
        onClick = onOpenProduct,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_item_${product.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProductImage(
                imageKey = product.imageKey,
                contentDescription = product.name,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianBlack)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${product.brand} ${product.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${product.ram}/${product.storage} • ${item.cartItem.selectedColor}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.testTag("remove_cart_${product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_remove_item),
                            tint = DangerRed.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (product.freeEarbudsOffer) {
                    FreeEarbudsBadge(text = "FREE EARBUDS")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ShopInfo.formatInr(product.price * qty),
                        style = MaterialTheme.typography.titleMedium,
                        color = CyanGlow,
                        fontWeight = FontWeight.Bold
                    )

                    // Quantity Stepper with guaranteed 48.dp touch targets
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DeepBlueContainer,
                        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onDecrease,
                                modifier = Modifier.testTag("qty_minus_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = stringResource(R.string.cd_decrease_qty),
                                    tint = PureWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = qty.toString(),
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = onIncrease,
                                modifier = Modifier.testTag("qty_plus_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.cd_increase_qty),
                                    tint = PureWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = PureWhite
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = valueColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}
