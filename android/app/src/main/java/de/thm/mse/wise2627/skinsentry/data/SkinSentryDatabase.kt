package de.thm.mse.wise2627.skinsentry.data

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver

@Database(entities = [SkinSpotEntity::class, CaptureEntity::class], version = 1)
abstract class SkinSentryDatabase : RoomDatabase() {

    abstract fun skinSpotDao(): SkinSpotDao

    companion object {
        const val NAME = "skinsentry.db"

        /** Je App nur eine Instanz erzeugen; [name] weicht nur in Tests ab. */
        fun create(context: Context, name: String = NAME): SkinSentryDatabase =
            Room.databaseBuilder<SkinSentryDatabase>(context.applicationContext, name)
                .setDriver(AndroidSQLiteDriver())
                .build()
    }
}
