package com.joker.kit.core.network.datasource.bill

import com.joker.kit.core.model.entity.Bill
import com.joker.kit.core.model.network.NetworkBill
import com.joker.kit.core.model.network.NetworkResponse
import com.joker.kit.core.network.base.BaseNetworkDataSource
import com.joker.kit.core.network.mapper.toNetworkModel
import com.joker.kit.core.network.service.BillService
import javax.inject.Inject

class BillNetworkDataSourceImpl @Inject constructor(
    private val billService: BillService
) : BaseNetworkDataSource(), BillNetworkDataSource {
    override suspend fun getBills(offset: Int, limit: Int): NetworkResponse<List<NetworkBill>> {
        return billService.getBills(offset, limit)
    }

    override suspend fun addBill(bill: Bill): NetworkResponse<List<NetworkBill>> {
        return billService.addBill(bill.toNetworkModel())
    }

    override suspend fun addBillList(bills: List<Bill>): NetworkResponse<List<NetworkBill>> {
        return billService.addBillList(bills.map { it.toNetworkModel() })
    }

    override suspend fun updateBill(bill: Bill): NetworkResponse<List<NetworkBill>> {
        return billService.updateBill(bill.toNetworkModel())
    }

    override suspend fun deleteBill(id: Long): NetworkResponse<Unit> {
        return billService.deleteBill(id)
    }
}
