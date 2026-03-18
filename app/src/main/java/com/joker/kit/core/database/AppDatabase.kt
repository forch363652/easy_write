package com.joker.kit.core.database

import androidx.room3.DaoReturnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.TypeConverters
import androidx.room3.migration.Migration
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.joker.kit.core.database.converter.BigDecimalConverter
import com.joker.kit.core.database.converter.LocalDateConverter
import com.joker.kit.core.database.converter.LocalDateTimeConverter
import com.joker.kit.core.database.converter.StringListConverter
import com.joker.kit.core.database.dao.BillDao
import com.joker.kit.core.database.dao.BillUserDao
import com.joker.kit.core.database.dao.DemoDao
import com.joker.kit.core.database.entity.BillEntity
import com.joker.kit.core.database.entity.BillUserEntity
import com.joker.kit.core.database.entity.DemoEntity

/**
 * 应用数据库，仅保留一张 Demo 表用于演示 Room 的基本 CRUD
 *
 * @author Joker.X
 */
@Database(
    entities = [
        DemoEntity::class,
        BillEntity::class,
        BillUserEntity::class
    ],
    version = 3,
    exportSchema = true
)
@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)
@TypeConverters(
    LocalDateTimeConverter::class,
    LocalDateConverter::class,
    BigDecimalConverter::class,
    StringListConverter::class
)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Demo DAO：用于演示最基础的数据库操作
     *
     * @return DemoDao
     * @author Joker.X
     */
    abstract fun demoDao(): DemoDao
    abstract fun billDao(): BillDao
    abstract fun billUserDao(): BillUserDao

    companion object {
        const val DATABASE_NAME = "app-database"

        /**
         * 从 V2 升级到 V3：
         * 1) 新增 users 表
         * 2) 新增 bills 表及索引
         *
         * 使用手写 Migration 可绕过 AutoMigration 对历史 schema(json) 的强依赖，
         * 适合当前项目没有保留 2.json 的场景。
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `users` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `username` TEXT NOT NULL,
                        `nickname` TEXT NOT NULL,
                        `avatar` TEXT NOT NULL,
                        `is_active` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `bills` (
                        `local_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `cloud_id` INTEGER NOT NULL,
                        `third_party_id` TEXT,
                        `username` TEXT NOT NULL,
                        `amount` INTEGER NOT NULL,
                        `comment` TEXT NOT NULL,
                        `datetime` INTEGER NOT NULL,
                        `date` INTEGER NOT NULL,
                        `category` TEXT NOT NULL,
                        `transaction_partner` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `created_at` INTEGER,
                        `updated_at` INTEGER,
                        `deleted_at` INTEGER,
                        `is_synced` INTEGER,
                        `images_comment` TEXT
                    )
                    """.trimIndent()
                )
                connection.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_users_username_is_active` ON `users` (`username`, `is_active`)"
                )
                connection.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_bills_username_cloud_id` ON `bills` (`username`, `cloud_id`)"
                )
                connection.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_bills_third_party_id` ON `bills` (`third_party_id`)"
                )
            }
        }
    }
}
