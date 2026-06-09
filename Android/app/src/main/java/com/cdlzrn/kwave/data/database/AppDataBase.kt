package com.cdlzrn.kwave.data.database

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.converter.CommentTargetConverter
import com.cdlzrn.kwave.data.converter.CurrencyConverter
import com.cdlzrn.kwave.data.converter.FloatListConverter
import com.cdlzrn.kwave.data.converter.IntListConverter
import com.cdlzrn.kwave.data.converter.LocalDateConverter
import com.cdlzrn.kwave.data.converter.LocalDateTimeConverter
import com.cdlzrn.kwave.data.converter.ProductStatusConverter
import com.cdlzrn.kwave.data.converter.StringListConverter
import com.cdlzrn.kwave.data.dao.CartDao
import com.cdlzrn.kwave.data.dao.MessageDao
import com.cdlzrn.kwave.data.dao.PostDao
import com.cdlzrn.kwave.data.dao.PrivacySettingsDao
import com.cdlzrn.kwave.data.dao.ProductDao
import com.cdlzrn.kwave.data.dao.ProductViewDao
import com.cdlzrn.kwave.data.dao.PurchaseDao
import com.cdlzrn.kwave.data.dao.ReviewDao
import com.cdlzrn.kwave.data.dao.UserDao
import com.cdlzrn.kwave.data.dao.UserFollowDao
import com.cdlzrn.kwave.data.entity.CartEntity
import com.cdlzrn.kwave.data.entity.CommentEntity
import com.cdlzrn.kwave.data.entity.MessageEntity
import com.cdlzrn.kwave.data.entity.PostBookmarkEntity
import com.cdlzrn.kwave.data.entity.PostEntity
import com.cdlzrn.kwave.data.entity.PostLikeEntity
import com.cdlzrn.kwave.data.entity.PostRepostEntity
import com.cdlzrn.kwave.data.entity.PrivacySettingsEntity
import com.cdlzrn.kwave.data.entity.ProductEntity
import com.cdlzrn.kwave.data.entity.ProductViewEntity
import com.cdlzrn.kwave.data.entity.PurchaseEntity
import com.cdlzrn.kwave.data.entity.ReviewEntity
import com.cdlzrn.kwave.data.entity.UserEntity
import com.cdlzrn.kwave.data.entity.UserFollowEntity
import com.cdlzrn.kwave.data.enums.Currency
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.mindrot.jbcrypt.BCrypt
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.random.Random

@TypeConverters( value = [
    LocalDateTimeConverter::class,
    LocalDateConverter::class,
    CommentTargetConverter::class,
    CurrencyConverter::class,
    IntListConverter::class,
    StringListConverter::class,
    FloatListConverter::class,
    ProductStatusConverter::class] )
@Database(
    entities = [
        UserEntity::class,
        PostEntity::class,
        CartEntity::class,
        ProductEntity::class,
        CommentEntity::class,
        UserFollowEntity::class,
        MessageEntity::class,
        PurchaseEntity::class,
        ReviewEntity::class,
        PostLikeEntity::class,
        PostBookmarkEntity::class,
        PostRepostEntity::class,
        PrivacySettingsEntity::class,
        ProductViewEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDataBase: RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun postDao(): PostDao
    abstract fun cartDao(): CartDao
    abstract fun productDao(): ProductDao
    abstract fun productViewDao(): ProductViewDao
    abstract fun followDao(): UserFollowDao
    abstract fun messageDao(): MessageDao
    abstract fun purchaseDao(): PurchaseDao
    abstract fun reviewDao(): ReviewDao
    abstract fun privacySettingsDao(): PrivacySettingsDao

    companion object{
        @Volatile
        var INSTANCE: AppDataBase? = null
        fun getDataBase(context: Context, scope: CoroutineScope): AppDataBase{

            return INSTANCE ?: synchronized(this){
                val instance = Room.databaseBuilder(
                    context = context,
                    klass = AppDataBase::class.java,
                    name = "kwave_db"
                )
                .fallbackToDestructiveMigration(true)
                .addCallback(DatabaseCallback(context, scope))
                .build()

                INSTANCE = instance
                return instance
            }
        }
    }

    private class DatabaseCallback(
        private val context: Context,
        private val scope: CoroutineScope
    ) : Callback() {

        @RequiresApi(Build.VERSION_CODES.O)
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)

            scope.launch(Dispatchers.IO) {
                INSTANCE?.let { database ->
                    populateDatabase(
                        context,
                        database.userDao(),
                        database.postDao(),
                        database.productDao(),
                        database.messageDao(),
                        database.followDao(),
                        database.purchaseDao(),
                        database.reviewDao(),
                        database.privacySettingsDao()
                    )
                } ?: Log.e("KwaveDB", "Fatal: AppDataBase INSTANCE was null after creation.")
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
suspend fun populateDatabase(
    context: Context,
    userDao: UserDao,
    postDao: PostDao,
    productDao: ProductDao,
    messageDao: MessageDao,
    followDao: UserFollowDao,
    purchaseDao: PurchaseDao,
    reviewDao: ReviewDao,
    privacySettingsDao: PrivacySettingsDao
) {
    val usersIds: List<Long> = fillUsers(context, userDao)
    fillPrivacySettings(privacySettingsDao, usersIds)
    val productIds = fillProducts(context, productDao, usersIds)
    fillPosts(context, postDao, usersIds)
    fillFollows(followDao, usersIds)
    fillMessages(messageDao, usersIds)
    fillPurchases(purchaseDao, usersIds, productIds)
    fillReviews(reviewDao, usersIds, productIds)
}

@RequiresApi(Build.VERSION_CODES.O)
private suspend fun fillPrivacySettings(
    privacySettingsDao: PrivacySettingsDao,
    userIds: List<Long>
) {
    userIds.forEach { userId ->
        privacySettingsDao.upsert(PrivacySettingsEntity(userId = userId))
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private suspend fun fillPurchases(purchaseDao: PurchaseDao, userIds: List<Long>, productIds: List<Long>) {
    val purchases = mutableListOf<PurchaseEntity>()
    for (i in userIds.size - 5 until userIds.size) {
        repeat(2) {
            purchases.add(
                PurchaseEntity(
                    userId = userIds[i],
                    productId = productIds.random(),
                    purchaseDate = LocalDateTime.now().minusDays(Random.nextLong(1, 10))
                )
            )
        }
    }
    purchases.forEach { purchaseDao.insertPurchase(it) }
}

@RequiresApi(Build.VERSION_CODES.O)
private suspend fun fillReviews(reviewDao: ReviewDao, userIds: List<Long>, productIds: List<Long>) {
    val texts = listOf(
        "Отличное качество, очень доволен покупкой!",
        "Пришло быстро, все как в описании. Рекомендую!",
        "Карточки просто супер, Тэхён как настоящий <3",
        "Качество печати могло быть и лучше, но за свою цену — отлично.",
        "Лучший мерч, который я заказывала!"
    )

    productIds.forEach { productId ->
        repeat(Random.nextInt(1, 3)) {
            reviewDao.insertReview(
                ReviewEntity(
                    authorId = userIds.random(),
                    productId = productId,
                    rating = Random.nextInt(4, 6),
                    text = texts.random(),
                    photos = emptyList(),
                    dateOfPublication = LocalDateTime.now().minusDays(Random.nextLong(0, 5))
                )
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private suspend fun fillFollows(followDao: UserFollowDao, userIds: List<Long>) {
    val follows = mutableListOf<UserFollowEntity>()
    for (i in 0 until 5) {
        for (j in 0 until userIds.size) {
            if (i == j) continue
            follows.add(UserFollowEntity(followerId = userIds[i], followedId = userIds[j]))
            follows.add(UserFollowEntity(followerId = userIds[j], followedId = userIds[i]))
        }
    }
    follows.add(UserFollowEntity(followerId = userIds[26], followedId = userIds[22]))
//    follows.add(UserFollowEntity(followerId = userIds[j], followedId = userIds[i]))
    followDao.insertAllFollows(follows)
}

@RequiresApi(Build.VERSION_CODES.O)
private suspend fun fillMessages(messageDao: MessageDao, userIds: List<Long>) {
    val randomMessages = listOf(
        "Жду твоего ответа!", "Спасибо за отзыв!", "Напиши, когда освободишься...",
        "Спокойной ночи~", "как дела у вас, ребят?", "Вы уже видели dance практику? Хочу выучить партию Чанбина",
        "Привет!", "Как дела?", "Что нового?", "Пойдем гулять?", "Удачи!", "Круто!", "Где ты?", "Ага", "Ок"
    )

    val messages = mutableListOf<MessageEntity>()
    
    val sellerId = userIds[25]
    val imId = userIds[26]
    val yunaId = userIds[27]
    val btsGroupId = userIds[29]
    messages.add(MessageEntity(senderId = yunaId, receiverId = imId, text = "Привет! Как дела?", timestamp = LocalDateTime.now().minusHours(2)))
    messages.add(MessageEntity(senderId = imId, receiverId = yunaId, text = "Все супер! Ты как?", timestamp = LocalDateTime.now().minusHours(1)))

    messages.add(MessageEntity(senderId = sellerId, receiverId = imId, text = "Ваш заказ готов!", timestamp = LocalDateTime.now().minusHours(5)))
    messages.add(MessageEntity(senderId = imId, receiverId = sellerId, text = "Спасибо! Скоро буду", timestamp = LocalDateTime.now().minusHours(4)))

    messages.add(MessageEntity(senderId = imId, receiverId = btsGroupId, text = "Всем привет в группе BTS!", timestamp = LocalDateTime.now().minusMinutes(30)))
    messages.add(MessageEntity(senderId = yunaId, receiverId = btsGroupId, text = "Обожаю BTS <3", timestamp = LocalDateTime.now().minusMinutes(25)))
    messages.add(MessageEntity(senderId = sellerId, receiverId = btsGroupId, text = "Кто идет на концерт?", timestamp = LocalDateTime.now().minusMinutes(20)))

    for (i in 0 until 5) {
        (i + 1 until 10).forEach { j ->
            val count = Random.nextInt(1, 4)
            (0 until count).forEach { k ->
                messages.add(
                    MessageEntity(
                        senderId = userIds[Random.nextInt(0, 10)],
                        receiverId = userIds[Random.nextInt(0, 10)],
                        text = randomMessages.random(),
                        timestamp = LocalDateTime.now().minusMinutes(Random.nextLong(1, 2880))
                    )
                )
            }
        }
    }
    messageDao.insertAll(messages)
}

@RequiresApi(Build.VERSION_CODES.O)
private suspend fun fillUsers(context: Context, userDao: UserDao): List<Long> {
    val names = listOf(
        "The Boyz", "aespa", "DAY6", "TREASURE", "Kep1er", "Jay Park", "P1Harmony",
        "IVE", "Super Junior", "NCT DREAM", "RIIZE", "WINNER", "SEVENTEEN", "TAN",
        "New Jeans", "EXO", "PSY", "&TEAM", "KARD", "ENHYPEN", "Jessi", "Shine",
        "BTS", "The Rose", "Ateez", "Тася", "Продавец", "Yuna", "Женя"
    )
    val avatars = listOf(
        R.drawable.interests_0, R.drawable.interests_1, R.drawable.interests_2,
        R.drawable.interests_3, R.drawable.interests_4, R.drawable.interests_5,
        R.drawable.interests_6, R.drawable.interests_7, R.drawable.interests_8,
        R.drawable.interests_9, R.drawable.interests_10, R.drawable.interests_11,
        R.drawable.interests_12, R.drawable.interests_13, R.drawable.interests_14,
        R.drawable.interests_15, R.drawable.interests_16, R.drawable.interests_17,
        R.drawable.interests_18, R.drawable.interests_19, R.drawable.interests_20,
        R.drawable.interests_21, R.drawable.bts, R.drawable.the_rose, R.drawable.ateez,
        R.drawable.tasua, R.drawable.seller_image, R.drawable.yuna, R.drawable.avatar_2
    )
    val mails = listOf(
        "The_Boyz@gmail.com", "aespa@gmail.com", "DAY6@gmail.com", "TREASURE@gmail.com", "Kep1er@gmail.com",
        "Jay_Park@gmail.com", "P1Harmony@gmail.com", "IVE@gmail.com", "Super_Junior@gmail.com", "NCT_DREAM@gmail.com",
        "RIIZE@gmail.com", "WINNER@gmail.com", "SEVENTEEN@gmail.com", "TAN@gmail.com", "New_Jeans@gmail.com",
        "EXO@gmail.com", "PSY@gmail.com", "&TEAM@gmail.com", "KARD@gmail.com", "ENHYPEN@gmail.com",
        "Jessi@gmail.com", "Shine@gmail.com", "BTS@gmail.com", "TheRose@gmail.com", "Ateez@gmail.com",
        "seller@gmail.com", "im@gmail.com", "yuna@gmail.com", "jenya@gmail.com"
    )
    
    val avatarDir = java.io.File(context.filesDir, "avatars").also { it.mkdirs() }

    val initialUsersList = names.indices.map { i ->
        val avatarFile = java.io.File(avatarDir, "user_$i.png")
        if (!avatarFile.exists()) {
            context.resources.openRawResource(avatars[i]).use { input ->
                avatarFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }
        val sellerPhones = listOf(
            "79991111111",
            "79992222222",
            "79993333333",
            "79994444444",
            "79995555555",
            "79996666666",
        )
        val phoneIndex = i - 22
        UserEntity(
            name = names[i],
            avatarUri = avatarFile.absolutePath,
            mail = mails[i],
            rate = 5.0f,
            nickName = names[i],
            passwordHash = BCrypt.hashpw("a1!", BCrypt.gensalt(12)),
            dateOfBirth = LocalDate.parse("2018-10-24"),
            isArtist = i >= 25,
            phone = if (i >= 22 && i <= 26 && phoneIndex < sellerPhones.size) sellerPhones[phoneIndex] else null,
            description = if (i == 26) "я супер Крутая" else ""
        )
    }.toMutableList()

    val groupAvatars = mapOf(
        "BTS Army Group" to R.drawable.bts_group,
        "Stray Kids: new album" to R.drawable.group_1
    )

    listOf(
        UserEntity(
            name = "BTS Army Group",
            mail = "group_bts@gmail.com",
            rate = 5.0f,
            nickName = "BTS Group",
            passwordHash = "",
            dateOfBirth = LocalDate.now(),
            isArtist = false,
            isGroup = true
        ),
        UserEntity(
            name = "Stray Kids: new album",
            mail = "group_sk@gmail.com",
            rate = 5.0f,
            nickName = "SK Group",
            passwordHash = "",
            dateOfBirth = LocalDate.now(),
            isArtist = false,
            isGroup = true
        )
    ).forEach { entity ->
        val groupFile = java.io.File(avatarDir, "${entity.name.replace(" ", "_")}.png")
        val resId = groupAvatars[entity.name] ?: R.drawable.group_1
        if (!groupFile.exists()) {
            context.resources.openRawResource(resId).use { input ->
                groupFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }
        initialUsersList.add(entity.copy(avatarUri = groupFile.absolutePath))
    }

    return userDao.insertAll(initialUsersList)
}

@RequiresApi(Build.VERSION_CODES.O)
private suspend fun fillProducts(
    context: Context,
    productDao: ProductDao,
    userIds: List<Long>
): List<Long> {
    val name = listOf(
        "Портрет Тэхёна BTS", "Карты BTS Fake love", "Брелок Тэхёе BTS", "BTS PTD карты", "Сюрприз бокс",
        "The Rose медиатор", "The Rose футболка", "The Rose лайтстик", "The Rose Heal альбом", "Портрет The Rose",
        "Ateez брелок", "Ateez открытка", "Ateez шоппер", "Ateez брелок", "Ateez карта Ёсан"
    )

    val imageResIds = listOf(
        R.drawable.merch_0, R.drawable.merch_5, R.drawable.merch_4, R.drawable.merch_6, R.drawable.merch_7,
        R.drawable.merch_8, R.drawable.merch_9, R.drawable.merch_10, R.drawable.merch_11, R.drawable.merch_12,
        R.drawable.merch_13, R.drawable.merch_14, R.drawable.merch_15, R.drawable.merch_16, R.drawable.merch_17,
    )

    val merchDir = java.io.File(context.filesDir, "merchandise").also { it.mkdirs() }

    val imageUris = imageResIds.mapIndexed { index, resId ->
        val file = java.io.File(merchDir, "merch_$index.png")
        if (!file.exists()) {
            context.resources.openRawResource(resId).use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }
        file.absolutePath
    }

    val deliveryDescriptions = listOf(
        "Доставка по всей России 3-5 дней",
        "Отправка в течение 2 дней после заказа",
        "Доставляем Почтой России и СДЭК",
        "Бесплатная доставка от 3000₽",
        "Срок доставки от 3 до 7 дней",
        "Отправка в день заказа до 15:00",
        "Доставка по Москве 1-2 дня",
        "Трекинг-номер высылаем после отправки",
        "Возможна курьерская доставка",
        "Отправляем в любой регион РФ",
        "Доставка 5-10 рабочих дней",
        "Быстрая доставка по городу",
        "Отправка в день заказа",
        "Срок доставки уточняйте в сообщениях",
        "Доставка в течение недели"
    )

    val initialProducts = imageUris.indices.map { i ->
        ProductEntity(
            name = name[i],
            image = imageUris[i],
            price = 1000,
            currency = Currency.RUB,
            description = "Описание товара '${name[i]}'",
            deliveryPrice = 500,
            dayBeforeDelivery = 2,
            deliveryDescription = deliveryDescriptions[i],
            sellerId = userIds[if (i <= 3) 26 else 22]
        )
    }
    return productDao.insertAll(initialProducts)
}

@RequiresApi(Build.VERSION_CODES.O)
private suspend fun fillPosts(
    context: Context,
    postDao: PostDao,
    userIds: List<Long>
) {
    val postResIds = listOf(R.drawable.post_0, R.drawable.post_1)
    val postsDir = java.io.File(context.filesDir, "posts").also { it.mkdirs() }
    val postUris = postResIds.mapIndexed { index, resId ->
        val file = java.io.File(postsDir, "post_$index.png")
        if (!file.exists()) {
            context.resources.openRawResource(resId).use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }
        file.absolutePath
    }

    val initialPosts = listOf(
        PostEntity(
            image = listOf(postUris[1]),
            likesCount = 8,
            repostsCount = 5,
            description = "Are You Sure?! уже доступен с английскими и русскими авто субтитрами. Ссылки для скачивания добавлены в раздел для донатов.\n" +
                    "\n" +
                    "Следующая серия выйдет 15 августа после 10:00 МСК\n" +
                    "Всем приятного просмотра.",
            dateOfPublication = LocalDateTime.now().minusDays(1),
            authorId = userIds[22]
        ),
        PostEntity(
            image = listOf(postUris[0], postUris[1]),
            likesCount = 12,
            repostsCount = 12,
            description = "Обновление Instagram Bazaar Korea:\n\nДжин в интервью -\n\nОн рисует букву \"V\" своими длинными пальцами и улыбается, как мальчик, но когда съемки начинаются всерьез, он возвращается к лицу красивого взрослого мужчины, как будто этого никогда раньше не случалось. Между игривостью и серьезностью. Когда-то я думал, что истинное сердце Джина находится где-то между этими двумя. Эта мысль была ошибочной. Оба были Джинами.\n\nГлавный герой сентябрьского номера Bazaar, наполненное душой интервью и фото Джина находятся в сентябрьском номере.",
            dateOfPublication = LocalDateTime.now(),
            authorId = userIds[22]
        ),
        PostEntity(
            image = listOf(postUris[0]),
            likesCount = 3,
            repostsCount = 1,
            description = "Новая коллекция уже в магазине! Заходите выбирать 🎵",
            dateOfPublication = LocalDateTime.now().minusHours(6),
            authorId = userIds[26]
        )
    )
    postDao.insertAll(initialPosts)
}
