package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ProductEntity
import com.example.data.ShopInfo
import com.example.ui.components.AppBrandLogoMark
import com.example.ui.components.EarbudsSpotlightCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FreeEarbudsBadge
import com.example.ui.components.ProductCard
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepBlueContainer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OfferGold
import com.example.ui.theme.OfferGoldContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

@Composable
fun StoreScreen(
    products: List<ProductEntity>,
    earbudsOffers: List<ProductEntity>,
    searchQuery: String,
    selectedBrand: String,
    onlyEarbudsOffers: Boolean,
    cartCount: Int,
    onSearchQueryChange: (String) -> Unit,
    onBrandSelected: (String) -> Unit,
    onToggleEarbudsFilter: () -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    onCartClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allBrands = listOf("All") + ShopInfo.BRANDS

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val columns = when {
            maxWidth >= 840.dp -> 3
            else -> 2
        }
        val chunkedProducts = products.chunked(columns)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("store_product_list"),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Premium Shop Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        AppBrandLogoMark()
                        Column {
                            Text(
                                text = ShopInfo.SHOP_DISPLAY_NAME,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = CyanGlow,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${ShopInfo.ADDRESS_SHORT} • Free Delivery",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onCartClick,
                        modifier = Modifier.testTag("header_cart_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (cartCount > 0) {
                                    Badge(
                                        containerColor = ElectricBlue,
                                        contentColor = PureWhite
                                    ) {
                                        Text(cartCount.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ShoppingBag,
                                contentDescription = stringResource(R.string.cd_cart),
                                tint = PureWhite
                            )
                        }
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = CyanGlow
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        cursorColor = CyanGlow
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("search_input")
                )
            }

            // Hero Banner (shown when not actively typing a search query)
            if (searchQuery.isBlank() && selectedBrand == "All" && !onlyEarbudsOffers) {
                item {
                    HeroPromoBanner(
                        onExploreOffers = onToggleEarbudsFilter,
                        onWhatsAppOrder = onWhatsAppClick,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // Trust Strip: Free Delivery + Free Earbuds + Genuine
                item {
                    TrustHighlightStrip(
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Brand Filter Chips
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = onlyEarbudsOffers,
                            onClick = onToggleEarbudsFilter,
                            label = {
                                Text(
                                    text = "Free Earbuds",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Headphones,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                labelColor = OfferGold,
                                iconColor = OfferGold,
                                selectedContainerColor = OfferGoldContainer,
                                selectedLabelColor = OfferGold,
                                selectedLeadingIconColor = OfferGold
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = onlyEarbudsOffers,
                                borderColor = OfferGold.copy(alpha = 0.45f),
                                selectedBorderColor = OfferGold
                            ),
                            modifier = Modifier.testTag("filter_earbuds_chip")
                        )
                    }

                    items(allBrands) { brand ->
                        val isSelected = selectedBrand == brand
                        FilterChip(
                            selected = isSelected,
                            onClick = { onBrandSelected(brand) },
                            label = {
                                Text(
                                    text = brand,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedContainerColor = ElectricBlue,
                                selectedLabelColor = PureWhite
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = HairlineBorder,
                                selectedBorderColor = CyanGlow.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.testTag("brand_chip_$brand")
                        )
                    }
                }
            }

            // Free Earbuds Offers Carousel
            if (searchQuery.isBlank() && selectedBrand == "All" && !onlyEarbudsOffers && earbudsOffers.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(OfferGoldContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Headphones,
                                        contentDescription = null,
                                        tint = OfferGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "Free Earbuds Offers",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(
                                onClick = onToggleEarbudsFilter,
                                modifier = Modifier.testTag("view_all_offers_button")
                            ) {
                                Text(
                                    text = "See all",
                                    color = CyanGlow,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(earbudsOffers, key = { "offer_${it.id}" }) { offerPhone ->
                                EarbudsSpotlightCard(
                                    product = offerPhone,
                                    onClick = { onProductClick(offerPhone) }
                                )
                            }
                        }
                    }
                }
            }

            // Section Title + Count
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val heading = when {
                        onlyEarbudsOffers -> "Free Earbuds Deals"
                        selectedBrand != "All" -> "$selectedBrand Smartphones"
                        searchQuery.isNotBlank() -> "Search Results"
                        else -> "All Mobile Phones"
                    }
                    Text(
                        text = heading,
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${products.size} models",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanGlow
                    )
                }
            }

            // Product Grid or Empty State
            if (products.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.SearchOff,
                        title = "No mobiles found",
                        subtitle = "Try another brand or clear your search to see all smartphones.",
                        actionLabel = "Reset Filters",
                        onAction = {
                            onSearchQueryChange("")
                            onBrandSelected("All")
                            if (onlyEarbudsOffers) onToggleEarbudsFilter()
                        }
                    )
                }
            } else {
                items(
                    items = chunkedProducts,
                    key = { row -> row.joinToString("_") { it.id.toString() } }
                ) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { phone ->
                            ProductCard(
                                product = phone,
                                onClick = { onProductClick(phone) },
                                onAddToCart = { onAddToCart(phone) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroPromoBanner(
    onExploreOffers: () -> Unit,
    onWhatsAppOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(196.dp),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.55f)),
        color = ObsidianBlack
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner),
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianBlack.copy(alpha = 0.94f),
                                ObsidianBlack.copy(alpha = 0.72f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.fillMaxWidth(0.72f)) {
                    FreeEarbudsBadge(text = "FREE EARBUDS + FREE DELIVERY")
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Latest 5G Phones\nBest Siwan Prices",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Free wireless earbuds on select models & doorstep delivery.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onExploreOffers,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricBlue,
                            contentColor = PureWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("hero_offers_button")
                    ) {
                        Text(
                            text = "View Offers",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }

                    Surface(
                        onClick = onWhatsAppOrder,
                        shape = RoundedCornerShape(12.dp),
                        color = DeepBlueContainer.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("hero_whatsapp_button")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Text(
                                text = "WhatsApp",
                                style = MaterialTheme.typography.labelLarge,
                                color = CyanGlow,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrustHighlightStrip(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TrustPill(
            icon = Icons.Rounded.LocalShipping,
            label = "Free\nDelivery",
            tint = SuccessGreen,
            containerColor = SuccessContainer.copy(alpha = 0.7f),
            modifier = Modifier.weight(1f)
        )
        TrustPill(
            icon = Icons.Rounded.Headphones,
            label = "Free\nEarbuds",
            tint = OfferGold,
            containerColor = OfferGoldContainer.copy(alpha = 0.7f),
            modifier = Modifier.weight(1f)
        )
        TrustPill(
            icon = Icons.Rounded.Verified,
            label = "100%\nGenuine",
            tint = CyanGlow,
            containerColor = DeepBlueContainer.copy(alpha = 0.7f),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TrustPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2
            )
        }
    }
}
