package com.joker.kit.core.database.di

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.joker.kit.core.database.AppDatabase
import com.joker.kit.core.database.dao.BillDao
import com.joker.kit.core.database.dao.BillUserDao
import com.joker.kit.core.database.dao.DemoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton
import timber.log.Timber

/**
 * 数据库模块
 * 负责提供数据库实例及相关DAO的依赖注入
 *
 * @author Joker.X
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * 提供数据库实例
     *
     * @param context 应用上下文
     * @return 应用数据库实例
     * @author Joker.X
     */
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .setDriver(AndroidSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .addMigrations(AppDatabase.MIGRATION_2_3)
            .addCallback(
                object : RoomDatabase.Callback() {
                    override suspend fun onOpen(connection: androidx.sqlite.SQLiteConnection) {
                        Timber.tag("RoomDatabase").d("Room 3 database opened: %s", AppDatabase.DATABASE_NAME)
                    }
                }
            )
            .build()
    }

    /**
     * 提供 Demo DAO
     *
     * @param database Room 数据库
     * @return Demo DAO
     * @author Joker.X
     */
    @Provides
    @Singleton
    fun provideDemoDao(database: AppDatabase): DemoDao {
        return database.demoDao()
    }

    @Provides
    @Singleton
    fun provideBillDao(database: AppDatabase): BillDao {
        return database.billDao()
    }

    @Provides
    @Singleton
    fun provideBillUserDao(database: AppDatabase): BillUserDao {
        return database.billUserDao()
    }
}
