package com.cdlzrn.kwave.data.database

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.cdlzrn.kwave.R
import com.cdlzrn.kwave.data.converter.CommentTargetConverter
import com.cdlzrn.kwave.data.converter.CurrencyConverter
import com.cdlzrn.kwave.data.converter.FloatListConverter
import com.cdlzrn.kwave.data.converter.GenderConverter
import com.cdlzrn.kwave.data.converter.IntListConverter
import com.cdlzrn.kwave.data.converter.LocalDateConverter
import com.cdlzrn.kwave.data.converter.LocalDateTimeConverter
import com.cdlzrn.kwave.data.converter.ProductStatusConverter
import com.cdlzrn.kwave.data.converter.StringListConverter
import com.cdlzrn.kwave.data.dao.ArtistMemberDao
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
import com.cdlzrn.kwave.data.entity.ArtistMemberEntity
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
import com.cdlzrn.kwave.data.enums.Gender
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.mindrot.jbcrypt.BCrypt
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.random.Random

@TypeConverters(
    value = [
        LocalDateTimeConverter::class,
        LocalDateConverter::class,
        CommentTargetConverter::class,
        CurrencyConverter::class,
        GenderConverter::class,
        IntListConverter::class,
        StringListConverter::class,
        FloatListConverter::class,
        ProductStatusConverter::class]
)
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
        ProductViewEntity::class,
        ArtistMemberEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDataBase : RoomDatabase() {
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
    abstract fun artistMemberDao(): ArtistMemberDao

    companion object {
        @Volatile
        var INSTANCE: AppDataBase? = null

        val MIGRATION_3_4 = Migration(3, 4) { db ->
            db.execSQL("ALTER TABLE user ADD COLUMN gender TEXT DEFAULT NULL")
        }

        fun getDataBase(context: Context, scope: CoroutineScope): AppDataBase {

            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context = context,
                    klass = AppDataBase::class.java,
                    name = "kwave_db"
                )
                    .addMigrations(MIGRATION_3_4)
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
                        database.privacySettingsDao(),
                        database.artistMemberDao()
                    )
                } ?: Log.e("KwaveDB", "Fatal: AppDataBase INSTANCE was null after creation.")
            }
        }

        @RequiresApi(Build.VERSION_CODES.O)
        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)

            scope.launch(Dispatchers.IO) {
                INSTANCE?.let { database ->
                    val artists = database.userDao().getArtists().first()
                    if (artists.isNotEmpty() && artists.all { it.gender == null }) {
                        fillArtistGenders(database.userDao(), artists.map { it.id })
                    }
                }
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
    privacySettingsDao: PrivacySettingsDao,
    artistMemberDao: ArtistMemberDao
) {
    val usersIds: List<Long> = fillUsers(context, userDao)
    fillPrivacySettings(privacySettingsDao, usersIds)
    val productIds = fillProducts(context, productDao, usersIds)
    fillPosts(context, postDao, usersIds)
    fillFollows(followDao, usersIds)
    fillMessages(messageDao, usersIds)
    fillPurchases(purchaseDao, usersIds, productIds)
    fillReviews(reviewDao, usersIds, productIds)
    fillArtistData(userDao, usersIds)
    fillArtistMembers(context, artistMemberDao, usersIds)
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
private suspend fun fillPurchases(
    purchaseDao: PurchaseDao,
    userIds: List<Long>,
    productIds: List<Long>
) {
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
    followDao.insertAllFollows(follows)
}

@RequiresApi(Build.VERSION_CODES.O)
private suspend fun fillMessages(messageDao: MessageDao, userIds: List<Long>) {
    val randomMessages = listOf(
        "Жду твоего ответа!",
        "Спасибо за отзыв!",
        "Напиши, когда освободишься...",
        "Спокойной ночи~",
        "как дела у вас, ребят?",
        "Вы уже видели dance практику? Хочу выучить партию Чанбина",
        "Привет!",
        "Как дела?",
        "Что нового?",
        "Пойдем гулять?",
        "Удачи!",
        "Круто!",
        "Где ты?",
        "Ага",
        "Ок"
    )

    val messages = mutableListOf<MessageEntity>()

    val sellerId = userIds[29]
    val imId = userIds[28]
    val yunaId = userIds[30]
    val btsGroupId = userIds[32]
    messages.add(
        MessageEntity(
            senderId = yunaId,
            receiverId = imId,
            text = "Привет! Как дела?",
            timestamp = LocalDateTime.now().minusHours(2)
        )
    )
    messages.add(
        MessageEntity(
            senderId = imId,
            receiverId = yunaId,
            text = "Все супер! Ты как?",
            timestamp = LocalDateTime.now().minusHours(1)
        )
    )

    messages.add(
        MessageEntity(
            senderId = sellerId,
            receiverId = imId,
            text = "Ваш заказ готов!",
            timestamp = LocalDateTime.now().minusHours(5)
        )
    )
    messages.add(
        MessageEntity(
            senderId = imId,
            receiverId = sellerId,
            text = "Спасибо! Скоро буду",
            timestamp = LocalDateTime.now().minusHours(4)
        )
    )

    messages.add(
        MessageEntity(
            senderId = imId,
            receiverId = btsGroupId,
            text = "Всем привет в группе BTS!",
            timestamp = LocalDateTime.now().minusMinutes(30)
        )
    )
    messages.add(
        MessageEntity(
            senderId = yunaId,
            receiverId = btsGroupId,
            text = "Обожаю BTS <3",
            timestamp = LocalDateTime.now().minusMinutes(25)
        )
    )
    messages.add(
        MessageEntity(
            senderId = sellerId,
            receiverId = btsGroupId,
            text = "Кто идет на концерт?",
            timestamp = LocalDateTime.now().minusMinutes(20)
        )
    )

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
        "BTS", "The Rose", "Ateez",
        "Jacksong Wang", "Le Sserafim", "TOMORROW X TOGETHER",
        "Тася", "Продавец", "Yuna", "Женя"
    )
    val avatars = listOf(
        R.drawable.interests_0, R.drawable.interests_1, R.drawable.interests_2,
        R.drawable.interests_3, R.drawable.interests_4, R.drawable.interests_5,
        R.drawable.interests_6, R.drawable.interests_7, R.drawable.interests_8,
        R.drawable.interests_9, R.drawable.interests_10, R.drawable.interests_11,
        R.drawable.interests_12, R.drawable.interests_13, R.drawable.interests_14,
        R.drawable.interests_15, R.drawable.interests_16, R.drawable.interests_17,
        R.drawable.interests_18, R.drawable.interests_19, R.drawable.interests_20,
        R.drawable.interests_21, R.drawable.bts_avatar_off, R.drawable.the_rose, R.drawable.ateez,
        R.drawable.jacksong_wang, R.drawable.lesserafim, R.drawable.txt_group,
        R.drawable.tasua, R.drawable.seller_image, R.drawable.yuna, R.drawable.avatar_2
    )
    val mails = listOf(
        "The_Boyz@gmail.com",
        "aespa@gmail.com",
        "DAY6@gmail.com",
        "TREASURE@gmail.com",
        "Kep1er@gmail.com",
        "Jay_Park@gmail.com",
        "P1Harmony@gmail.com",
        "IVE@gmail.com",
        "Super_Junior@gmail.com",
        "NCT_DREAM@gmail.com",
        "RIIZE@gmail.com",
        "WINNER@gmail.com",
        "SEVENTEEN@gmail.com",
        "TAN@gmail.com",
        "New_Jeans@gmail.com",
        "EXO@gmail.com",
        "PSY@gmail.com",
        "&TEAM@gmail.com",
        "KARD@gmail.com",
        "ENHYPEN@gmail.com",
        "Jessi@gmail.com",
        "Shine@gmail.com",
        "BTS@gmail.com",
        "TheRose@gmail.com",
        "Ateez@gmail.com",
        "jwang@gmail.com",
        "lesserafim@gmail.com",
        "txt@gmail.com",
        "seller@gmail.com",
        "im@gmail.com",
        "yuna@gmail.com",
        "jenya@gmail.com"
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
        val phoneIndex = i - 25
        UserEntity(
            name = names[i],
            avatarUri = avatarFile.absolutePath,
            mail = mails[i],
            rate = 5.0f,
            nickName = names[i],
            passwordHash = BCrypt.hashpw("a1!", BCrypt.gensalt(12)),
            dateOfBirth = LocalDate.parse("2018-10-24"),
            isArtist = false,
            isGroup = false,
            phone = if (i >= 25 && i <= 29 && phoneIndex < sellerPhones.size) sellerPhones[phoneIndex] else null,
            description = if (i == 29) "я супер Крутая" else ""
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
private suspend fun fillArtistData(
    userDao: UserDao,
    userIds: List<Long>
) {
    val soloIndices = setOf(5, 16, 20)
    val genders = listOf(
        Gender.MALE, Gender.FEMALE, Gender.MALE, Gender.MALE, Gender.FEMALE,
        Gender.MALE, Gender.MALE, Gender.FEMALE, Gender.MALE, Gender.MALE,
        Gender.MALE, Gender.MALE, Gender.MALE, Gender.MALE, Gender.FEMALE,
        Gender.MALE, Gender.MALE, Gender.MALE, Gender.MIXED, Gender.MALE,
        Gender.FEMALE, Gender.MALE, Gender.MALE, Gender.MALE, Gender.MALE,
        Gender.MALE, Gender.FEMALE, Gender.MALE
    )

    val descriptions = listOf(
        "The Boyz — южнокорейский бойзбенд, сформированный в 2017 году компанией Cre.Ker Entertainment. Группа состоит из 11 участников и дебютировала с мини-альбомом \"The First\". The Boyz известны своими мощными выступлениями и синхронной хореографией, за что получили прозвище \"Мастера выступлений\".",
        "aespa — южнокорейская гёрл-группа, созданная компанией SM Entertainment в 2020 году. Участницы: Карина, Жизель, Винтер и Ниннин. Группа известна своей уникальной концепцией, объединяющей реальный мир и виртуальную вселенную (метавселенная), а также хитами \"Black Mamba\", \"Next Level\" и \"Savage\".",
        "DAY6 — южнокорейская рок-группа, сформированная JYP Entertainment в 2015 году. Группа известна своим уникальным звучанием, сочетающим рок, поп и эмоциональные тексты. DAY6 выпустили множество хитов, включая \"Congratulations\", \"You Were Beautiful\" и \"Zombie\".",
        "TREASURE — южнокорейский бойзбенд, сформированный YG Entertainment в 2020 году. Группа из 10 участников дебютировала с альбомом \"The First Step: Chapter One\". TREASURE известны своей яркой энергией, харизматичными выступлениями и хитами \"Boy\", \"My Treasure\" и \"JIKJIN\".",
        "Kep1er — южнокорейская гёрл-группа, сформированная через шоу на выживание Girls Planet 999 в 2021 году. Группа дебютировала под руководством Wake One Entertainment и известна своими динамичными выступлениями и хитами \"WA DA DA\", \"Up!\" и \"We Fresh\".",
        "Jay Park (Пак Джэбом) — американский рэпер, певец и продюсер корейского происхождения. Бывший участник 2PM, основатель лейблов AOMG и H1GHR MUSIC. Известен своими хитами \"Joah\", \"All I Wanna Do\" и \"GANADARA\", а также вкладом в развитие корейской хип-хоп сцены.",
        "P1Harmony — южнокорейский бойзбенд, сформированный FNC Entertainment в 2020 году. Группа из 6 участников дебютировала с альбомом \"DISHARMONY: STAND OUT\". P1Harmony известны своим мощным звучанием и глубокими текстами, затрагивающими социальные темы.",
        "IVE — южнокорейская гёрл-группа, сформированная Starship Entertainment в 2021 году. Участницы: Юджин, Гаыль, Рэй, Вонён, Лиз и Лесо. Группа стала феноменом с дебютным хитом \"ELEVEN\" и продолжает покорять чарты с \"LOVE DIVE\", \"After LIKE\" и \"I AM\".",
        "Super Junior — легендарный южнокорейский бойзбенд, сформированный SM Entertainment в 2005 году. Группа известна как \"Короли K-pop\" и состоит из активных участников, выступающих в различных подгруппах. Суперхиты: \"Sorry, Sorry\", \"Mr. Simple\", \"Bonamana\" и \"Black Suit\".",
        "NCT DREAM — южнокорейский бойзбенд, подгруппа NCT, сформированная SM Entertainment в 2016 году. Изначально созданная как юнит с возрастным ограничением, группа стала постоянной и выпустила такие хиты, как \"Hot Sauce\", \"Hello Future\" и \"Beatbox\".",
        "RIIZE — южнокорейский бойзбенд, сформированный SM Entertainment в 2023 году. Группа дебютировала с синглом \"Get A Guitar\" и быстро завоевала популярность благодаря своему свежему звучанию и харизматичным участникам: Шотаро, Ынсок, Сончан, Вонбин, Сохи, Антон.",
        "WINNER — южнокорейский бойзбенд, сформированный YG Entertainment через шоу на выживание WIN: Who Is Next в 2013 году. Группа известна своим уникальным стилем, сочетающим поп, хип-хоп и R&B, а также хитами \"Empty\", \"Really Really\", \"Love Me Love Me\" и \"Millions\".",
        "SEVENTEEN — южнокорейский бойзбенд, сформированный Pledis Entertainment в 2015 году. Группа из 13 участников, разделенных на три юнита (хип-хоп, вокал, перформанс), известна своими самопродюсированными альбомами и сложной хореографией. Хиты: \"Don't Wanna Cry\", \"HOME;RUN\", \"Hot\" и \"Super\".",
        "TAN — южнокорейский бойзбенд, сформированный через шоу на выживание Extreme Debut: Wild Idol в 2022 году. Название расшифровывается как \"To All Nations\". Группа известна своими энергичными выступлениями и уникальной концепцией дикой природы.",
        "NewJeans — южнокорейская гёрл-группа, сформированная ADOR (дочерняя компания HYBE) в 2022 году. Участницы: Минджи, Ханни, Даниэль, Хэрин и Хеин. Группа стала мировым феноменом с дебютным альбомом \"New Jeans\" и хитами \"Attention\", \"Hype Boy\", \"Ditto\" и \"OMG\".",
        "EXO — южнокорейско-китайский бойзбенд, сформированный SM Entertainment в 2012 году. Группа дебютировала с двумя подгруппами (EXO-K и EXO-M) и стала одной из самых продаваемых групп в мире. Суперхиты: \"Growl\", \"Love Shot\", \"Call Me Baby\", \"Ko Ko Bop\" и \"Obsession\".",
        "PSY (Пак Чэсан) — южнокорейский певец, рэпер и продюсер, получивший мировую известность благодаря хиту \"Gangnam Style\" в 2012 году. Известен своими энергичными выступлениями, юмористическими клипами и хитами \"Gentleman\", \"Daddy\", \"New Face\" и \"That That\".",
        "&TEAM — японско-корейская бойзбенд-группа, сформированная HYBE Labels Japan в 2022 году. Группа дебютировала после участия в шоу на выживание &AUDITION. &TEAM известны своей гармоничной музыкой и выступлениями, объединяющими японскую и корейскую культуры.",
        "KARD — южнокорейская смешанная группа (кой-ед), сформированная DSP Media в 2016 году. Участники: Джейс, Джейси, Би.Эм и Соми. Группа известна своим уникальным стилем \"мумбатон-хип-хоп\" и хитами \"Hola Hola\", \"Dumb Litty\" и \"Bomb Bomb\".",
        "ENHYPEN — южнокорейский бойзбенд, сформированный Belift Lab в 2020 году через шоу на выживание I-LAND. Группа из 7 участников дебютировала с альбомом \"BORDER: DAY ONE\" и известна своей кинематографичной концепцией и хитами \"Given-Taken\", \"Drunk-Dazed\", \"FEVER\" и \"Polaroid Love\".",
        "Jessi (Джессика Хо) — американская певица и рэпер корейского происхождения. Известна своим дерзким стилем, мощным вокалом и хитами \"Nunu Nana\", \"Zoom\", \"Cold Blooded\" и \"Gucci\". Была участницей шоу Running Girls и продюсерского проекта Refund Sisters.",
        "SHINee (Shine) — южнокорейский бойзбенд, сформированный SM Entertainment в 2008 году. Легендарная группа, известная своим уникальным звучанием и сложной хореографией. Хиты: \"Replay\", \"Ring Ding Dong\", \"Lucifer\", \"Sherlock\", \"View\" и \"Don't Call Me\".",
        "BTS, сокращение от Bangtan Sonyeondan или \"За пределами сцены\", - это южнокорейская группа, номинированная на премию \"Грэмми\", которая завоевала сердца миллионов поклонников по всему миру с момента своего дебюта в июне 2013 года. Участниками BTS являются РМ, Джин, ШУГА, Джей-Хоуп, Чимин, Ви и Чонгук. Завоевав признание благодаря своей аутентичной музыке собственного производства, первоклассным выступлениям и тому, как они взаимодействуют со своими поклонниками, BTS зарекомендовали себя как \"Поп-иконы 21 века\", побив бесчисленные мировые рекорды. Оказывая положительное влияние с помощью таких мероприятий, как кампания LOVE MYSELF и выступление в ООН \"Speak Yourself\", группа мобилизовала миллионы поклонников по всему миру (под названием ARMY), собрала четыре песни № 1 за 9 месяцев, отыграла множество концертов на стадионах с аншлагами по всему миру, и был назван лучшим артистом 2020 года по версии журнала TIME. BTS были номинированы на 63-ю премию \"Грэмми\" в номинации \"Лучший поп-дуэт/группа\" и отмечены многочисленными престижными наградами, такими как Billboard Music Awards, American Music Awards и MTV Video Music Awards.",
        "The Rose — южнокорейская инди-рок группа, сформированная в 2017 году. Участники: Ким У Сон, Пак До Джун, Ли Ха Джун и Ли Джэ Хён. Группа известна своим эмоциональным звучанием, проникновенными текстами и хитами \"Sorry\", \"She's In The Rain\", \"RED\" и \"You're Beautiful\".",
        "ATEEZ — южнокорейский бойзбенд, сформированный KQ Entertainment в 2018 году. Группа из 8 участников известна своими мощными выступлениями, сложной хореографией и уникальной концепцией пиратов. Хиты: \"Wonderland\", \"Answer\", \"Inception\", \"Fireworks\" и \"Guerrilla\".",
        "Jacksong Wang — китайский певец, рэпер и танцор, участник группы GOT7. Известен своей харизмой на сцене, талантом в танцах и musique. Выпустил сольные хиты \"100 Ways\", \"LMLY\" и \"Blow\". Активно занимается благотворительностью и представляет китайскую культуру в мире.",
        "Le Sserafim — южнокорейская гёрл-группа, сформированная Source Music (дочерняя компания HYBE) в 2022 году. Участницы: Сакчхок, Хо Юнджин, Чхве Бона, Ким Чхэвон и Хон Ынчхэ. Группа дебютировала с альбомом \"FEARLESS\" и известна своими уверенными выступлениями и хитами \"Antifragile\" и \"Unforgiven\".",
        "TOMORROW X TOGETHER (TXT) — южнокорейский бойзбенд, сформированный Big Hit Music в 2019 году. Участники: Ёнджун, Субин, Бомгю, Хюнин Кай и Тэхён. Группа известна своим уникальным звучанием, сочетающим поп-рок и эмоциональные тексты. Хиты: \"Crown\", \"Blue Hour\", \"0X1=LOVESONG\", \"Sugar Rush Ride\" и \"Good Boy Gone Bad\"."
    )

    for (i in 0 until 28) {
        val userId = userIds[i]
        val isGroup = i !in soloIndices
        userDao.updateArtistData(
            userId,
            isArtist = true,
            isGroup = isGroup,
            gender = genders[i],
            description = descriptions[i]
        )
    }
}

private suspend fun fillArtistGenders(
    userDao: UserDao,
    userIds: List<Long>
) {
    val genders = listOf(
        Gender.MALE, Gender.FEMALE, Gender.MALE, Gender.MALE, Gender.FEMALE,
        Gender.MALE, Gender.MALE, Gender.FEMALE, Gender.MALE, Gender.MALE,
        Gender.MALE, Gender.MALE, Gender.MALE, Gender.MALE, Gender.FEMALE,
        Gender.MALE, Gender.MALE, Gender.MALE, Gender.MIXED, Gender.MALE,
        Gender.FEMALE, Gender.MALE, Gender.MALE, Gender.MALE, Gender.MALE,
        Gender.MALE, Gender.FEMALE, Gender.MALE
    )

    for (i in 0 until 28.coerceAtMost(userIds.size)) {
        userDao.updateGender(userIds[i], genders[i])
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private suspend fun fillProducts(
    context: Context,
    productDao: ProductDao,
    userIds: List<Long>
): List<Long> {
    val name = listOf(
        "Портрет Тэхёна BTS",
        "Карты BTS Fake love",
        "Брелок Тэхёе BTS",
        "BTS PTD карты",
        "Сюрприз бокс",
        "The Rose медиатор",
        "The Rose футболка",
        "The Rose лайтстик",
        "The Rose Heal альбом",
        "Портрет The Rose",
        "Ateez брелок",
        "Ateez открытка",
        "Ateez шоппер",
        "Ateez брелок",
        "Ateez карта Ёсан",
        "Нашивка Jacksong Wang",
        "Маскоты Le Sserafim",
        "Портрет Le Sserafim",
        "Брелок Le Sserafim",
        "Брелок TXT",
        "Портрет Ёнджун TXT",
        "Шопер TXT",
    )

    val imageResIds = listOf(
        R.drawable.merch_0,
        R.drawable.merch_5,
        R.drawable.merch_4,
        R.drawable.merch_6,
        R.drawable.merch_7,
        R.drawable.merch_8,
        R.drawable.merch_9,
        R.drawable.merch_10,
        R.drawable.merch_11,
        R.drawable.merch_12,
        R.drawable.merch_13,
        R.drawable.merch_14,
        R.drawable.merch_15,
        R.drawable.merch_16,
        R.drawable.merch_17,
        R.drawable.jwang_shop_1,
        R.drawable.less_shop_mascot,
        R.drawable.less_shop_portrait,
        R.drawable.less_shop_pendant,
        R.drawable.txt_shop_pendant,
        R.drawable.txt_shop_portrait,
        R.drawable.txt_shop_shopper,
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
        "Доставка в течение недели",
        "Бесплатная доставка",
        "Бесплатная доставка",
        "Доставка по всей России 3-7 дней",
        "Отправка в день заказа",
        "Бесплатная доставка",
        "Доставка курьером по городу",
        "Доставка в течение недели",
    )

    val productDescriptions = listOf(
        "Описание товара 'Портрет Тэхёна BTS'",
        "Описание товара 'Карты BTS Fake love'",
        "Описание товара 'Брелок Тэхёе BTS'",
        "Описание товара 'BTS PTD карты'",
        "Описание товара 'Сюрприз бокс'",
        "Описание товара 'The Rose медиатор'",
        "Описание товара 'The Rose футболка'",
        "Описание товара 'The Rose лайтстик'",
        "Описание товара 'The Rose Heal альбом'",
        "Описание товара 'Портрет The Rose'",
        "Описание товара 'Ateez брелок'",
        "Описание товара 'Ateez открытка'",
        "Описание товара 'Ateez шоппер'",
        "Описание товара 'Ateez брелок'",
        "Описание товара 'Ateez карта Ёсан'",
        "Эксклюзивная нашивка с логотипом Jacksong Wang. Высококачественная вышивка, можно крепить на одежду, рюкзак или аксессуары.",
        "Мягкие маскоты Le Sserafim в виде участниц. Отличный подарок для любого фаната. Материал — высококачественный плюш.",
        "Красивый портрет Le Sserafim на плотной бумаге. Размер A3. Идеально подходит для оформления комнаты.",
        "Металлический брелок с логотипом Le Sserafim. Компактный и стильный аксессуар для ключей или сумки.",
        "Металлический брелок с логотипом TXT. Компактный и стильный аксессуар для ключей или сумки.",
        "Портрет Ёнджуна из TXT на плотной бумаге. Размер A3. Высокое качество печати.",
        "Удобный шопер TXT из плотного материала. Подходит для повседневного использования.",
    )

    val initialProducts = imageUris.indices.map { i ->
        ProductEntity(
            name = name[i],
            image = imageUris[i],
            price = when (i) {
                15 -> 500
                16 -> 1000
                17 -> 2500
                18 -> 700
                19 -> 980
                20 -> 2500
                21 -> 1500
                else -> 1000
            },
            currency = Currency.RUB,
            description = productDescriptions[i],
            deliveryPrice = when (i) {
                15, 16, 18, 19 -> 0
                else -> 500
            },
            dayBeforeDelivery = when (i) {
                15, 18 -> 3
                else -> 2
            },
            deliveryDescription = deliveryDescriptions[i],
            sellerId = userIds[
                when (i) {
                    15 -> 25
                    in 16..18 -> 26
                    in 19..21 -> 27
                    in 0..4 -> 22
                    in 5..9 -> 23
                    in 10..14 -> 24
                    else -> 22
                }
            ]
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
    val postResIds = listOf(
        R.drawable.post_0, R.drawable.post_1,
        R.drawable.jwang_post_1, R.drawable.jwang_post_2,
        R.drawable.less_post, R.drawable.txt_post_1
    )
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
            image = listOf(postUris[2], postUris[3]),
            likesCount = 0,
            repostsCount = 0,
            description = "Джексон написал: \"Счастливого 32-летия. Всё, что я хочу сказать: мама и папа, спасибо, что привели меня на эту землю. Для меня большая честь быть вашим сыном. Я люблю вас больше, чем люблю себя. Спасибо всем моим поклонникам. Каждый год моё желание на день рождения — сделать так, чтобы вы все мной гордились. То же самое касается и этого года. Это никогда не менялось. Меня бы здесь не было без вас всех. У меня нет менеджмента, лейбла, издательства или какой-либо структурированной команды на данный момент. Так что именно ваша поддержка привела меня сюда. Я храню это в своём сердце и дорожу этим каждый день. Именно поэтому я хочу, чтобы вы гордились мной. Спасибо, что верите и поддерживаете моё творчество. Люблю вас очень сильно. Сейчас я в Мексике. Думаю, в день рождения по этому часовому поясу я буду в самолёте. Также с нетерпением жду возможности объявить обо всех новинках этого года. Я очень надеюсь, что перемены в моей жизни в этом году станут новым началом. Я надеюсь, что смогу начать всё заново: свежий ум, свежий дух, новая система. Если честно, такое чувство, будто я только что закончил один марафон и начинаю новый. Это будет большой вызов, но LFG (let's fucking go)\".\n\n10 мая, 14:00",
            dateOfPublication = LocalDateTime.parse("2026-05-10T14:00:00"),
            authorId = userIds[25]
        ),
        PostEntity(
            image = listOf(postUris[4]),
            likesCount = 0,
            repostsCount = 0,
            description = "LE SSERAFIM неожиданно представили совместный музыкальный проект с новым экшен-блокбастером \"Супергёрл\". Коллаборация объединила музыку группы и сюжет фильма от студии DC, подчеркнув общие темы уверенности в себе, личностного роста и преодоления трудностей.\n\nСпециально для фильма была выпущена композиция \"CELEBRATION (Supergirl Ver.)\", которая станет частью киноленты в версиях для показа в Корее и других странах Азии. По мнению создателей проекта, история героини фильма органично перекликается с концепцией и посланием LE SSERAFIM.",
            dateOfPublication = LocalDateTime.now().minusDays(1).withHour(10).withMinute(0),
            authorId = userIds[26]
        ),
        PostEntity(
            image = listOf(postUris[5]),
            likesCount = 0,
            repostsCount = 0,
            description = "Группа TXT (Tomorrow x Together) отпраздновала свое 7-летие в рамках \"2026 DREAM WEEK\", поделившись откровенными мыслями о карьере, фанатах и продлении контракта с агентством BigHit Music. Артисты подчеркнули, что решение о повторном подписании соглашения было для них безоговорочным.\n\nОдновременно коллектив объявил о проведении шоукейса в честь выхода нового мини-альбома \"7TH YEAR: A Moment of Stillness in the Thorns 展\", который станет первым релизом после переподписания контрактов.",
            dateOfPublication = LocalDateTime.now().minusDays(1).withHour(10).withMinute(0),
            authorId = userIds[27]
        )
    )
    postDao.insertAll(initialPosts)
}

@RequiresApi(Build.VERSION_CODES.O)
private suspend fun fillArtistMembers(
    context: Context,
    artistMemberDao: ArtistMemberDao,
    userIds: List<Long>
) {
    val btsId = userIds[22]
    val memberAvatars = listOf(
        R.drawable.bts_rm, R.drawable.bts_jin, R.drawable.bts_shugar, R.drawable.bts_jhoup,
        R.drawable.bts_chimin, R.drawable.bts_v, R.drawable.bts_chon
    )
    val avatarDir = java.io.File(context.filesDir, "avatars").also { it.mkdirs() }

    val members = listOf(
        ArtistMemberEntity(
            artistId = btsId, name = "РМ", realName = "Ким Намджун",
            role = "Лидер, главный рэпер", birthday = LocalDate.parse("1994-09-12")
        ),
        ArtistMemberEntity(
            artistId = btsId, name = "Джин", realName = "Ким Сокджин",
            role = "Вижуал, вокалист", birthday = LocalDate.parse("1992-12-04")
        ),
        ArtistMemberEntity(
            artistId = btsId, name = "Шуга", realName = "Мин Юнги",
            role = "Ведущий рэпер", birthday = LocalDate.parse("1993-03-09")
        ),
        ArtistMemberEntity(
            artistId = btsId, name = "Джей-Хоуп", realName = "Чон Хосок",
            role = "Главный танцор, рэпер", birthday = LocalDate.parse("1994-02-18")
        ),
        ArtistMemberEntity(
            artistId = btsId, name = "Чимин", realName = "Пак Чимин",
            role = "Ведущий вокалист, главный танцор", birthday = LocalDate.parse("1995-10-13")
        ),
        ArtistMemberEntity(
            artistId = btsId, name = "Ви", realName = "Ким Тэхён",
            role = "Ведущий вокалист, вижуал", birthday = LocalDate.parse("1995-12-30")
        ),
        ArtistMemberEntity(
            artistId = btsId, name = "Чонгук", realName = "Чон Чонгук",
            role = "Ведущий танцор, вокалист, макнэ", birthday = LocalDate.parse("1997-09-01")
        )
    ).mapIndexed { index, member ->
        val avatarFile = java.io.File(avatarDir, "bts_member_$index.png")
        if (!avatarFile.exists()) {
            context.resources.openRawResource(memberAvatars[index]).use { input ->
                avatarFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }
        member.copy(avatarUri = avatarFile.absolutePath)
    }
    artistMemberDao.insertAll(members)

    val leSserafimId = userIds[26]
    val lessMemberAvatars = listOf(
        R.drawable.less_sac,
        R.drawable.less_kim,
        R.drawable.less_ho,
        R.drawable.less_kazuha,
        R.drawable.less_hon,
    )

    val lessMembers = listOf(
        ArtistMemberEntity(
            artistId = leSserafimId, name = "Сакура", realName = "Мияваки Сакура",
            role = "", birthday = LocalDate.parse("1998-03-19")
        ),
        ArtistMemberEntity(
            artistId = leSserafimId, name = "Ким Чэвон", realName = "Ким Чэвон",
            role = "", birthday = LocalDate.parse("2000-08-01")
        ),
        ArtistMemberEntity(
            artistId = leSserafimId, name = "Хо Юнджин", realName = "Хо Юнджин",
            role = "", birthday = LocalDate.parse("2001-10-08")
        ),
        ArtistMemberEntity(
            artistId = leSserafimId, name = "Казуха", realName = "Накамура Казуха",
            role = "", birthday = LocalDate.parse("2003-08-09")
        ),
        ArtistMemberEntity(
            artistId = leSserafimId, name = "Хон Ынче", realName = "Хон Ынче",
            role = "", birthday = LocalDate.parse("2006-11-10")
        )
    ).mapIndexed { index, member ->
        val avatarFile = java.io.File(avatarDir, "less_member_$index.png")
        if (!avatarFile.exists()) {
            context.resources.openRawResource(lessMemberAvatars[index]).use { input ->
                avatarFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }
        member.copy(avatarUri = avatarFile.absolutePath)
    }
    artistMemberDao.insertAll(lessMembers)

    val txtId = userIds[27]
    val txtMemberAvatars = listOf(
        R.drawable.txt_sunbin,
        R.drawable.txt_enjun,
        R.drawable.txt_bomgu,
        R.drawable.txt_kai,
        R.drawable.txt_kan,
    )

    val txtMembers = listOf(
        ArtistMemberEntity(
            artistId = txtId, name = "Чхве Субин", realName = "Чхве Субин",
            role = "", birthday = LocalDate.parse("2000-12-05")
        ),
        ArtistMemberEntity(
            artistId = txtId, name = "Чхве Ёнджун", realName = "Чхве Ёнджун",
            role = "", birthday = LocalDate.parse("1999-09-13")
        ),
        ArtistMemberEntity(
            artistId = txtId, name = "Чхве Бомгю", realName = "Чхве Бомгю",
            role = "", birthday = LocalDate.parse("2001-03-13")
        ),
        ArtistMemberEntity(
            artistId = txtId, name = "Хюнин Кай", realName = "Кай Камал Хюнин",
            role = "", birthday = LocalDate.parse("2002-08-14")
        ),
        ArtistMemberEntity(
            artistId = txtId, name = "Кан Тэхён", realName = "Кан Тэхён",
            role = "", birthday = LocalDate.parse("2002-02-05")
        )
    ).mapIndexed { index, member ->
        val avatarFile = java.io.File(avatarDir, "txt_member_$index.png")
        if (!avatarFile.exists()) {
            context.resources.openRawResource(txtMemberAvatars[index]).use { input ->
                avatarFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }
        member.copy(avatarUri = avatarFile.absolutePath)
    }
    artistMemberDao.insertAll(txtMembers)
}


