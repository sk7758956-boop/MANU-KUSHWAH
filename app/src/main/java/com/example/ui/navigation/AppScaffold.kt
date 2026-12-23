package com.example.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppIntents
import com.example.data.ShopInfo
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.StoreScreen
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepBlueContainer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.ShopViewModel

private data class NavDestination(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val Destinations = listOf(
    NavDestination(AppTab.STORE, "Store", Icons.Rounded.Storefront, Icons.Outlined.Storefront),
    NavDestination(AppTab.CART, "Cart", Icons.Rounded.ShoppingBag, Icons.Outlined.ShoppingBag),
    NavDestination(AppTab.CONTACT, "Contact", Icons.Rounded.Call, Icons.Outlined.Call),
    NavDestination(AppTab.ADMIN, "Admin", Icons.Rounded.AdminPanelSettings, Icons.Outlined.AdminPanelSettings)
)

@Composable
fun NewPrakashAppShell(viewModel: ShopViewModel) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedProduct by viewModel.selectedProduct.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val earbudsOffers by viewModel.earbudsOfferProducts.collectAsStateWithLifecycle()
    val adminFilteredProducts by viewModel.adminFilteredProducts.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedBrand by viewModel.selectedBrand.collectAsStateWithLifecycle()
    val onlyEarbudsOffers by viewModel.onlyEarbudsOffers.collectAsStateWithLifecycle()
    val adminSearchQuery by viewModel.adminSearchQuery.collectAsStateWithLifecycle()
    val isAdminUnlocked by viewModel.isAdminUnlocked.collectAsStateWithLifecycle()
    val pinError by viewModel.pinError.collectAsStateWithLifecycle()
    val cartSummary by viewModel.cartSummary.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun launchWhatsApp(message: String) {
        val opened = AppIntents.openWhatsAppMessage(context, message)
        if (!opened) {
            viewModel.emitMessage("Could not open WhatsApp. Contact ${ShopInfo.WHATSAPP_NUMBER}")
        }
    }

    // If a product detail is open, render it full-bleed over the tab shell with proper BackHandler
    val activeDetail = selectedProduct
    if (activeDetail != null) {
        Scaffold(
            containerColor = ObsidianBlack,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            ProductDetailScreen(
                product = activeDetail,
                onBack = { viewModel.closeProductDetail() },
                onAddToCart = { color -> viewModel.addToCart(activeDetail, color) },
                onWhatsAppOrder = { color ->
                    val msg = AppIntents.buildSingleProductOrderMessage(activeDetail, color)
                    launchWhatsApp(msg)
                },
                modifier = Modifier.padding(innerPadding)
            )
        }
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = ObsidianBlack,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    Column {
                        HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                        NavigationBar(
                            containerColor = MidnightNavy,
                            contentColor = PureWhite,
                            tonalElevation = 0.dp
                        ) {
                            Destinations.forEach { dest ->
                                val selected = selectedTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        NavIconWithBadge(
                                            dest = dest,
                                            selected = selected,
                                            cartCount = cartSummary.totalCount
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CyanGlow,
                                        selectedTextColor = CyanGlow,
                                        indicatorColor = DeepBlueContainer,
                                        unselectedIconColor = MutedSlate,
                                        unselectedTextColor = MutedSlate
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${dest.tab.route}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MidnightNavy,
                        contentColor = PureWhite,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets(0, 0, 0, 0))
                    ) {
                        Destinations.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    NavIconWithBadge(
                                        dest = dest,
                                        selected = selected,
                                        cartCount = cartSummary.totalCount
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CyanGlow,
                                    selectedTextColor = CyanGlow,
                                    indicatorColor = DeepBlueContainer,
                                    unselectedIconColor = MutedSlate,
                                    unselectedTextColor = MutedSlate
                                ),
                                modifier = Modifier.testTag("rail_tab_${dest.tab.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_content"
                    ) { tab ->
                        when (tab) {
                            AppTab.STORE -> StoreScreen(
                                products = filteredProducts,
                                earbudsOffers = earbudsOffers,
                                searchQuery = searchQuery,
                                selectedBrand = selectedBrand,
                                onlyEarbudsOffers = onlyEarbudsOffers,
                                cartCount = cartSummary.totalCount,
                                onSearchQueryChange = viewModel::onSearchQueryChange,
                                onBrandSelected = viewModel::onBrandSelected,
                                onToggleEarbudsFilter = viewModel::toggleEarbudsFilter,
                                onProductClick = { phone -> viewModel.openProductDetail(phone.id) },
                                onAddToCart = { phone -> viewModel.addToCart(phone) },
                                onCartClick = { viewModel.selectTab(AppTab.CART) },
                                onWhatsAppClick = {
                                    launchWhatsApp(
                                        "Hello *${ShopInfo.SHOP_NAME}*,\nI want to check today's best smartphone deals and Free Earbuds offers in ${ShopInfo.ADDRESS_SHORT}."
                                    )
                                }
                            )

                            AppTab.CART -> CartScreen(
                                cartSummary = cartSummary,
                                onIncreaseQty = viewModel::updateCartQuantity,
                                onDecreaseQty = viewModel::updateCartQuantity,
                                onRemoveItem = viewModel::removeFromCart,
                                onClearCart = viewModel::clearCart,
                                onBrowsePhones = { viewModel.selectTab(AppTab.STORE) },
                                onProductClick = { id -> viewModel.openProductDetail(id) },
                                onWhatsAppOrderAll = {
                                    val msg = AppIntents.buildCartOrderMessage(
                                        items = cartSummary.items,
                                        totalPrice = cartSummary.totalPrice
                                    )
                                    launchWhatsApp(msg)
                                }
                            )

                            AppTab.CONTACT -> ContactScreen(
                                onCallShop = {
                                    if (!AppIntents.dialShop(context)) {
                                        viewModel.emitMessage("Dialer unavailable. Call ${ShopInfo.WHATSAPP_NUMBER}")
                                    }
                                },
                                onOpenMaps = {
                                    if (!AppIntents.openMapsLocation(context)) {
                                        viewModel.emitMessage("Location: ${ShopInfo.ADDRESS_FULL}")
                                    }
                                },
                                onSendWhatsAppInquiry = { message -> launchWhatsApp(message) }
                            )

                            AppTab.ADMIN -> AdminScreen(
                                allProducts = allProducts,
                                filteredProducts = adminFilteredProducts,
                                searchQuery = adminSearchQuery,
                                isUnlocked = isAdminUnlocked,
                                pinError = pinError,
                                onUnlock = viewModel::unlockAdmin,
                                onLock = viewModel::lockAdmin,
                                onClearPinError = viewModel::clearPinError,
                                onChangePin = viewModel::changeAdminPin,
                                onSearchQueryChange = viewModel::onAdminSearchQueryChange,
                                onSaveProduct = { viewModel.saveProduct(it) },
                                onQuickUpdatePrice = viewModel::quickUpdatePrice,
                                onToggleStock = viewModel::toggleProductStock,
                                onDeleteProduct = viewModel::deleteProduct
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavIconWithBadge(
    dest: NavDestination,
    selected: Boolean,
    cartCount: Int
) {
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (dest.tab == AppTab.CART && cartCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = ElectricBlue,
                    contentColor = PureWhite
                ) {
                    Text(cartCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = dest.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = dest.label)
    }
}
