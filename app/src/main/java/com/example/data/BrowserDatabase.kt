// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Bookmark::class,
        HistoryItem::class,
        TabItem::class,
        TabGroup::class,
        ExtensionItem::class,
        DownloadItem::class
    ],
    // Schema version. RULE: any change to an @Entity requires bumping this
    // number and adding a Migration (see MIGRATIONS below). Never add
    // fallbackToDestructiveMigration: it silently deletes bookmarks, history,
    // tabs and downloads on upgrade.
    version = 1,
    exportSchema = true
)
abstract class BrowserDatabase : RoomDatabase() {
    abstract fun browserDao(): BrowserDao

    companion object {
        // Add Migration objects here when bumping the version, e.g.
        // val MIGRATION_1_2 = object : Migration(1, 2) { override fun migrate(db: SupportSQLiteDatabase) { ... } }
        private val MIGRATIONS: Array<Migration> = arrayOf()

        @Volatile
        private var INSTANCE: BrowserDatabase? = null

        fun getDatabase(context: Context): BrowserDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BrowserDatabase::class.java,
                    "lesspecad_browser_db"
                )
                    // No destructive fallback. If a migration is missing, the database
                    // fails to open (a visible error) instead of silently erasing user data.
                    .addMigrations(*MIGRATIONS)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
