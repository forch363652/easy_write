package com.joker.kit.core.data.di

import com.joker.kit.core.data.repository.BillRepository
import com.joker.kit.core.data.repository.BillUserRepository
import com.joker.kit.core.data.repository.OfflineFirstBillRepository
import com.joker.kit.core.data.repository.OfflineFirstBillUserRepository
import com.joker.kit.core.database.datasource.bill.BillLocalDataSource
import com.joker.kit.core.database.datasource.bill.BillUserLocalDataSource
import com.joker.kit.core.database.datasource.bill.RoomBillLocalDataSource
import com.joker.kit.core.database.datasource.bill.RoomBillUserLocalDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BillRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBillLocalDataSource(
        impl: RoomBillLocalDataSource
    ): BillLocalDataSource

    @Binds
    @Singleton
    abstract fun bindBillUserLocalDataSource(
        impl: RoomBillUserLocalDataSource
    ): BillUserLocalDataSource

    @Binds
    @Singleton
    abstract fun bindBillRepository(
        impl: OfflineFirstBillRepository
    ): BillRepository

    @Binds
    @Singleton
    abstract fun bindBillUserRepository(
        impl: OfflineFirstBillUserRepository
    ): BillUserRepository
}
