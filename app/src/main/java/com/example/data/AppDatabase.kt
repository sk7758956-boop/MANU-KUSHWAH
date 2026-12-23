package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [ProductEntity::class, CartItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun shopDao(): ShopDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "new_prakash_mobile_db"
                )
                    .addCallback(SeedDatabaseCallback(context.applicationContext))
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedDatabaseCallback(
        private val context: Context
    ) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                val dao = getDatabase(context).shopDao()
                if (dao.getProductCount() == 0) {
                    dao.insertProducts(InitialCatalog.phones)
                }
            }
        }
    }
}

object InitialCatalog {
    val phones: List<ProductEntity> = listOf(
        ProductEntity(
            name = "iPhone 16 Pro",
            brand = "iPhone",
            price = 114900,
            originalPrice = 119900,
            storage = "256 GB",
            ram = "8 GB",
            processor = "Apple A18 Pro",
            camera = "48 MP Fusion + 48 MP UW + 12 MP 5x",
            battery = "3582 mAh • MagSafe",
            display = "6.3\" Super Retina XDR 120Hz",
            colors = "Desert Titanium, Black Titanium, Natural Titanium",
            description = "Grade 5 titanium flagship with Camera Control, studio-quality 4K 120 fps Dolby Vision, and all-day efficiency. Includes official 1-year Apple India warranty.",
            freeEarbudsOffer = true,
            freeEarbudsName = "Pro ANC Wireless Earbuds",
            freeDelivery = true,
            inStock = true,
            isFeatured = true,
            imageKey = "flagship"
        ),
        ProductEntity(
            name = "iPhone 15",
            brand = "iPhone",
            price = 61999,
            originalPrice = 69900,
            storage = "128 GB",
            ram = "6 GB",
            processor = "Apple A16 Bionic",
            camera = "48 MP Main + 12 MP Ultra Wide",
            battery = "3349 mAh • USB-C",
            display = "6.1\" Super Retina XDR OLED",
            colors = "Black, Blue, Starlight",
            description = "Dynamic Island, USB-C connectivity, and a brilliant 48 MP camera system built in a durable color-infused glass design.",
            freeEarbudsOffer = true,
            freeEarbudsName = "TWS Buds Air Neo",
            freeDelivery = true,
            inStock = true,
            isFeatured = false,
            imageKey = "camera"
        ),
        ProductEntity(
            name = "Galaxy S25 Ultra 5G",
            brand = "Samsung",
            price = 121999,
            originalPrice = 129999,
            storage = "256 GB",
            ram = "12 GB",
            processor = "Snapdragon 8 Elite",
            camera = "200 MP + 50 MP UW + 50 MP 5x + 10 MP",
            battery = "5000 mAh • 45W Fast Charge",
            display = "6.9\" Dynamic AMOLED 2X 120Hz",
            colors = "Titanium Black, Titanium Blue, Titanium Silver",
            description = "Ultimate productivity flagship with built-in S Pen, Titanium frame, Anti-Reflective Gorilla Armor 2, and unmatched zoom optics.",
            freeEarbudsOffer = true,
            freeEarbudsName = "Galaxy Style TWS Buds",
            freeDelivery = true,
            inStock = true,
            isFeatured = true,
            imageKey = "flagship"
        ),
        ProductEntity(
            name = "Galaxy A55 5G",
            brand = "Samsung",
            price = 34999,
            originalPrice = 39999,
            storage = "256 GB",
            ram = "8 GB",
            processor = "Exynos 1480 5G",
            camera = "50 MP OIS + 12 MP UW + 5 MP Macro",
            battery = "5000 mAh • 25W Fast Charge",
            display = "6.6\" FHD+ Super AMOLED 120Hz",
            colors = "Awesome Iceblue, Awesome Navy",
            description = "Metal frame build with IP67 water resistance, Knox Vault security, and crisp Nightography portrait photography.",
            freeEarbudsOffer = false,
            freeEarbudsName = "",
            freeDelivery = true,
            inStock = true,
            isFeatured = false,
            imageKey = "android"
        ),
        ProductEntity(
            name = "V40 Pro 5G",
            brand = "Vivo",
            price = 47999,
            originalPrice = 54999,
            storage = "256 GB",
            ram = "8 GB",
            processor = "Dimensity 9200+",
            camera = "50 MP ZEISS Triple Camera",
            battery = "5500 mAh • 80W FlashCharge",
            display = "6.78\" 1.5K Curved AMOLED 120Hz",
            colors = "Ganges Blue, Titanium Grey",
            description = "Co-engineered with ZEISS for portrait perfection, slim IP68/IP69 durability, and a massive 5500 mAh BlueVolt battery.",
            freeEarbudsOffer = true,
            freeEarbudsName = "TWS Bass Earbuds",
            freeDelivery = true,
            inStock = true,
            isFeatured = true,
            imageKey = "android"
        ),
        ProductEntity(
            name = "T3 Ultra 5G",
            brand = "Vivo",
            price = 29999,
            originalPrice = 35999,
            storage = "256 GB",
            ram = "8 GB",
            processor = "Dimensity 9200+ 5G",
            camera = "50 MP Sony IMX921 OIS + 8 MP",
            battery = "5500 mAh • 80W FlashCharge",
            display = "6.78\" 3D Curved AMOLED 120Hz",
            colors = "Lunar Gray, Frost Green",
            description = "Segment-leading performance in a razor-thin curved body with flagship Sony camera sensor and IP68 dust-water protection.",
            freeEarbudsOffer = true,
            freeEarbudsName = "Studio Pods Wireless",
            freeDelivery = true,
            inStock = true,
            isFeatured = false,
            imageKey = "camera"
        ),
        ProductEntity(
            name = "Reno12 Pro 5G",
            brand = "Oppo",
            price = 34999,
            originalPrice = 39999,
            storage = "256 GB",
            ram = "12 GB",
            processor = "Dimensity 7300-Energy",
            camera = "50 MP OIS + 50 MP Telephoto + 8 MP",
            battery = "5000 mAh • 80W SUPERVOOC",
            display = "6.7\" Quad-Curved AMOLED 120Hz",
            colors = "Sunset Gold, Space Brown",
            description = "Ultra-sleek portrait specialist featuring a 2x telephoto portrait lens, Splash Touch display, and 80W ultra-fast charging.",
            freeEarbudsOffer = true,
            freeEarbudsName = "Enco Style TWS Buds",
            freeDelivery = true,
            inStock = true,
            isFeatured = true,
            imageKey = "camera"
        ),
        ProductEntity(
            name = "F27 Pro+ 5G",
            brand = "Oppo",
            price = 25999,
            originalPrice = 32999,
            storage = "128 GB",
            ram = "8 GB",
            processor = "Dimensity 7050 5G",
            camera = "64 MP Main + 2 MP Depth",
            battery = "5000 mAh • 67W SUPERVOOC",
            display = "6.7\" 3D Curved AMOLED 120Hz",
            colors = "Midnight Navy, Dusk Pink",
            description = "India's toughest waterproof IP69 smartphone with damage-proof 360° armour body and premium vegan leather back.",
            freeEarbudsOffer = false,
            freeEarbudsName = "",
            freeDelivery = true,
            inStock = true,
            isFeatured = false,
            imageKey = "android"
        ),
        ProductEntity(
            name = "GT 6T 5G",
            brand = "Realme",
            price = 28999,
            originalPrice = 33999,
            storage = "256 GB",
            ram = "8 GB",
            processor = "Snapdragon 7+ Gen 3",
            camera = "50 MP Sony LYT-600 OIS + 8 MP",
            battery = "5500 mAh • 120W SUPERVOOC",
            display = "6.78\" LTPO AMOLED 6000 nits",
            colors = "Fluid Silver, Razor Green, Miracle Purple",
            description = "Gaming powerhouse with ultra-bright 6000-nit LTPO display, huge ice-berg vapor cooling, and 50% charge in just 10 minutes.",
            freeEarbudsOffer = true,
            freeEarbudsName = "Buds Wireless Pro",
            freeDelivery = true,
            inStock = true,
            isFeatured = true,
            imageKey = "android"
        ),
        ProductEntity(
            name = "Narzo 70 Turbo 5G",
            brand = "Realme",
            price = 16999,
            originalPrice = 21999,
            storage = "128 GB",
            ram = "8 GB",
            processor = "Dimensity 7300 Energy 5G",
            camera = "50 MP AI Camera + 2 MP",
            battery = "5000 mAh • 45W Fast Charge",
            display = "6.67\" OLED Esports 120Hz",
            colors = "Turbo Yellow, Turbo Green, Turbo Purple",
            description = "Motorsport-inspired slim 5G phone with stainless steel VC cooling and crisp 120Hz esports OLED display.",
            freeEarbudsOffer = false,
            freeEarbudsName = "",
            freeDelivery = true,
            inStock = true,
            isFeatured = false,
            imageKey = "flagship"
        ),
        ProductEntity(
            name = "Note 14 Pro+ 5G",
            brand = "Redmi",
            price = 30999,
            originalPrice = 34999,
            storage = "256 GB",
            ram = "8 GB",
            processor = "Snapdragon 7s Gen 3",
            camera = "50 MP Light Fusion 800 + 50 MP Tele",
            battery = "6200 mAh • 90W HyperCharge",
            display = "6.67\" 1.5K Curved AMOLED 120Hz",
            colors = "Titan Black, Spectre Blue, Phantom Purple",
            description = "Flagship IP68 durability paired with a massive 6200 mAh silicon-carbon battery and Gorilla Glass Victus 2 protection.",
            freeEarbudsOffer = true,
            freeEarbudsName = "Sonic ANC Earbuds",
            freeDelivery = true,
            inStock = true,
            isFeatured = false,
            imageKey = "camera"
        ),
        ProductEntity(
            name = "Note 13 5G",
            brand = "Redmi",
            price = 15499,
            originalPrice = 20999,
            storage = "128 GB",
            ram = "6 GB",
            processor = "Dimensity 6080 5G",
            camera = "108 MP Super-Clear + 8 MP + 2 MP",
            battery = "5000 mAh • 33W Fast Charge",
            display = "6.67\" FHD+ AMOLED 120Hz",
            colors = "Stealth Black, Arctic White, Prism Gold",
            description = "Ultra-thin bezel 120Hz AMOLED experience with 108 MP triple camera and smooth everyday 5G connectivity.",
            freeEarbudsOffer = false,
            freeEarbudsName = "",
            freeDelivery = true,
            inStock = true,
            isFeatured = false,
            imageKey = "android"
        ),
        ProductEntity(
            name = "Edge 50 Pro 5G",
            brand = "Motorola",
            price = 29999,
            originalPrice = 36999,
            storage = "256 GB",
            ram = "12 GB",
            processor = "Snapdragon 7 Gen 3",
            camera = "50 MP OIS + 10 MP Tele + 13 MP UW",
            battery = "4500 mAh • 125W TurboPower",
            display = "6.7\" 1.5K pOLED 144Hz Pantone",
            colors = "Black Beauty, Luxe Lavender, Moonlight Pearl",
            description = "Clean Hello UI, Pantone-validated 144Hz pOLED display, IP68 underwater protection, and blazing 125W wired + 50W wireless charging.",
            freeEarbudsOffer = true,
            freeEarbudsName = "Moto Style TWS Buds",
            freeDelivery = true,
            inStock = true,
            isFeatured = true,
            imageKey = "flagship"
        ),
        ProductEntity(
            name = "G85 5G",
            brand = "Motorola",
            price = 17999,
            originalPrice = 20999,
            storage = "128 GB",
            ram = "8 GB",
            processor = "Snapdragon 6s Gen 3",
            camera = "50 MP Sony LYT-600 OIS + 8 MP",
            battery = "5000 mAh • 33W TurboPower",
            display = "6.67\" 3D Curved pOLED 120Hz",
            colors = "Cobalt Blue, Urban Grey, Olive Green",
            description = "Stylish endless-edge 3D curved pOLED display, Dolby Atmos stereo speakers, and flagship Sony camera sensor in a light body.",
            freeEarbudsOffer = false,
            freeEarbudsName = "",
            freeDelivery = true,
            inStock = true,
            isFeatured = false,
            imageKey = "android"
        )
    )
}
