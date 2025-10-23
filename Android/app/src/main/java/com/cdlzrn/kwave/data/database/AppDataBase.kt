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
import com.cdlzrn.kwave.data.converter.LocalDateConverter
import com.cdlzrn.kwave.data.converter.LocalDateTimeConverter
import com.cdlzrn.kwave.data.dao.UserDao
import com.cdlzrn.kwave.data.dao.UserFollowDao
import com.cdlzrn.kwave.data.entity.CommentEntity
import com.cdlzrn.kwave.data.entity.PostEntity
import com.cdlzrn.kwave.data.entity.ProductEntity
import com.cdlzrn.kwave.data.entity.UserEntity
import com.cdlzrn.kwave.data.entity.UserFollowStaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.mindrot.jbcrypt.BCrypt
import java.time.LocalDate

@TypeConverters( value = [
    LocalDateTimeConverter::class,
    LocalDateConverter::class,
    CommentTargetConverter::class,
    CurrencyConverter::class] )
@Database(
    entities = [
        UserEntity::class,
        PostEntity::class,
        ProductEntity::class,
        CommentEntity::class,
        UserFollowStaging::class],
    version = 3,
    exportSchema = false
)
abstract class AppDataBase: RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun followDao(): UserFollowDao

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
                .addCallback(DatabaseCallback(scope))
                .build()

                INSTANCE = instance
                return instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : Callback() {

        @RequiresApi(Build.VERSION_CODES.O)
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)

            scope.launch(Dispatchers.IO) {
                INSTANCE?.let { database ->
                    populateDatabase(database.userDao())
                } ?: Log.e("KwaveDB", "Fatal: AppDataBase INSTANCE was null after creation.")
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
suspend fun populateDatabase(userDao: UserDao) {
    val names = listOf(
        "The Boyz", "aespa", "DAY6", "TREASURE", "Kep1er", "Jay Park", "P1Harmony",
        "IVE", "Super Junior", "NCT DREAM", "RIIZE", "WINNER", "SEVENTEEN", "TAN",
        "New Jeans", "EXO", "PSY", "&TEAM", "KARD", "ENHYPEN", "Jessi", "Shine",
        "BTS"
    )
    val avatars = listOf(
        R.drawable.interests_0, R.drawable.interests_1, R.drawable.interests_2,
        R.drawable.interests_3, R.drawable.interests_4, R.drawable.interests_5,
        R.drawable.interests_6, R.drawable.interests_7, R.drawable.interests_8,
        R.drawable.interests_9, R.drawable.interests_10, R.drawable.interests_11,
        R.drawable.interests_12, R.drawable.interests_13, R.drawable.interests_14,
        R.drawable.interests_15, R.drawable.interests_16, R.drawable.interests_17,
        R.drawable.interests_18, R.drawable.interests_19, R.drawable.interests_20,
        R.drawable.interests_21, R.drawable.bts)
    val mails = listOf(
        "The_Boyz@gmail.com", "aespa@gmail.com", "DAY6@gmail.com", "TREASURE@gmail.com", "Kep1er@gmail.com", "Jay_Park@gmail.com", "P1Harmony@gmail.com",
        "IVE@gmail.com", "Super_Junior@gmail.com", "NCT_DREAM@gmail.com", "RIIZE@gmail.com", "WINNER@gmail.com", "SEVENTEEN@gmail.com", "TAN@gmail.com",
        "New_Jeans@gmail.com", "EXO@gmail.com", "PSY@gmail.com", "&TEAM@gmail.com", "KARD@gmail.com", "ENHYPEN@gmail.com", "Jessi@gmail.com", "Shine@gmail.com",
        "BTS@gmail.com"
    )
    val phones = listOf(
        "+70000000000", "+70000000001", "+70000000002", "+70000000003", "+70000000004",
        "+70000000005", "+70000000006", "+70000000007", "+70000000008", "+70000000009",
        "+70000000010", "+70000000011", "+70000000012", "+70000000013", "+70000000014",
        "+70000000015", "+70000000016", "+70000000017", "+70000000018", "+70000000019",
        "+70000000020", "+70000000021", "+70000000022")
    val rates = listOf(
        5.0f, 4.9f, 4.8f, 5.0f, 4.9f, 4.8f, 5.0f, 4.9f, 4.8f, 5.0f,
        5.0f, 4.9f, 4.8f, 5.0f, 4.9f, 4.8f, 5.0f, 4.9f, 4.8f, 5.0f,
        5.0f, 4.9f, 4.8f
    )
    val nickNames = names
    val dateOfBirth = listOf(
        LocalDate.parse("2017-12-06"), LocalDate.parse("2020-11-17"), LocalDate.parse("2015-09-07"),
        LocalDate.parse("2020-08-07"), LocalDate.parse("2022-01-03"), LocalDate.parse("1987-04-25"),
        LocalDate.parse("2020-10-28"), LocalDate.parse("2021-12-01"), LocalDate.parse("2005-11-06"),
        LocalDate.parse("2016-08-25"), LocalDate.parse("2023-09-04"), LocalDate.parse("2014-08-17"),
        LocalDate.parse("2015-05-26"), LocalDate.parse("2022-03-10"), LocalDate.parse("2022-07-22"),
        LocalDate.parse("2014-08-05"), LocalDate.parse("2001-05-10"), LocalDate.parse("2022-12-07"),
        LocalDate.parse("2017-07-19"), LocalDate.parse("2020-11-30"), LocalDate.parse("1988-12-17"),
        LocalDate.parse("2008-05-25"), LocalDate.parse("2013-06-13")
    )
    val initialUsers: List<UserEntity> = buildList {
        for (i in 0..names.size-1) {
            add(
                UserEntity(
                    name = names[i],
                    avatar = avatars[i],
                    mail = mails[i],
                    phone = phones[i],
                    rate = rates[i],
                    nickName = nickNames[i],
                    passwordHash = BCrypt.hashpw(names[i].reversed(),BCrypt.gensalt(12)),
                    dateOfBirth = dateOfBirth[i], isArtist = true
                )
            )
        }
    }

    userDao.insertAll(initialUsers)
}