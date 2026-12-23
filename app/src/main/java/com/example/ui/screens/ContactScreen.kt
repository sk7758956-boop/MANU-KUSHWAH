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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ShopInfo
import com.example.ui.components.AppBrandLogoMark
import com.example.ui.components.GlassSurfaceCard
import com.example.ui.components.WhatsAppOrderButton
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepBlueContainer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OfferGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen

@Composable
fun ContactScreen(
    onCallShop: () -> Unit,
    onOpenMaps: () -> Unit,
    onSendWhatsAppInquiry: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var customerName by remember { mutableStateOf("") }
    var customerMessage by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("contact_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Contact Us",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Visit ${ShopInfo.SHOP_NAME} or order directly on WhatsApp",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Store Identity Hero Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.55f)),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    DeepBlueContainer.copy(alpha = 0.85f),
                                    MaterialTheme.colorScheme.surfaceContainer
                                )
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AppBrandLogoMark(modifier = Modifier.size(48.dp))
                        Column {
                            Text(
                                text = ShopInfo.SHOP_DISPLAY_NAME,
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Trusted Smartphone Store • ${ShopInfo.ADDRESS_SHORT}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyanGlow
                            )
                        }
                    }

                    InfoRow(
                        icon = Icons.Rounded.LocationOn,
                        title = "Store Address",
                        detail = ShopInfo.ADDRESS_FULL,
                        tint = CyanGlow
                    )
                    InfoRow(
                        icon = Icons.Rounded.Chat,
                        title = "WhatsApp & Order Number",
                        detail = "+91 ${ShopInfo.WHATSAPP_NUMBER}",
                        tint = SuccessGreen
                    )
                    InfoRow(
                        icon = Icons.Rounded.AccessTime,
                        title = "Opening Hours",
                        detail = ShopInfo.STORE_HOURS,
                        tint = OfferGold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onCallShop,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricBlue,
                                contentColor = PureWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("contact_call_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Call Now", style = MaterialTheme.typography.labelLarge)
                        }

                        OutlinedButton(
                            onClick = onOpenMaps,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanGlow),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("contact_maps_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Directions,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Directions", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Why Shop With Us
        item {
            GlassSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Why Choose ${ShopInfo.SHOP_NAME}",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    BenefitLine(
                        icon = Icons.Rounded.LocalShipping,
                        title = "Free Home Delivery",
                        subtitle = "Fast doorstep delivery across Siwan town and nearby areas.",
                        tint = SuccessGreen
                    )
                    BenefitLine(
                        icon = Icons.Rounded.Headphones,
                        title = "Free Earbuds Offers",
                        subtitle = "Complimentary wireless earbuds on selected 5G smartphones.",
                        tint = OfferGold
                    )
                    BenefitLine(
                        icon = Icons.Rounded.Verified,
                        title = "100% Genuine Sealed Units",
                        subtitle = "Official brand warranty with GST bill for every purchase.",
                        tint = CyanGlow
                    )
                    BenefitLine(
                        icon = Icons.Rounded.PhoneAndroid,
                        title = "All Top Brands Available",
                        subtitle = "Vivo, Oppo, Samsung, Realme, Redmi, iPhone & Motorola.",
                        tint = ElectricBlue
                    )
                }
            }
        }

        // Quick WhatsApp Inquiry Form
        item {
            GlassSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = SuccessGreen.copy(alpha = 0.4f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Send Quick Inquiry",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ask about stock, exchange value, EMI options, or today's best price.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Your Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = HairlineBorder,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_name_input")
                    )

                    OutlinedTextField(
                        value = customerMessage,
                        onValueChange = { customerMessage = it },
                        label = { Text("Phone model or question") },
                        placeholder = { Text("Example: Price for Vivo V40 Pro & free earbuds?") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = HairlineBorder,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_message_input")
                    )

                    WhatsAppOrderButton(
                        text = "Send Message on WhatsApp",
                        onClick = {
                            val namePart = customerName.trim().ifBlank { "Customer" }
                            val msgPart = customerMessage.trim().ifBlank {
                                "I want to know about your latest mobile phones and free earbuds offers."
                            }
                            val fullMsg = "Hello *${ShopInfo.SHOP_NAME}*,\n" +
                                "My name is *$namePart*.\n\n$msgPart"
                            onSendWhatsAppInquiry(fullMsg)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_send_whatsapp_button")
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    title: String,
    detail: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun BenefitLine(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
