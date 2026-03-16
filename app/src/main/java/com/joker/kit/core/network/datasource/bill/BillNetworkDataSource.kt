package com.joker.kit.core.network.datasource.bill

import com.joker.kit.core.model.entity.Bill
import com.joker.kit.core.model.network.NetworkBill
import com.joker.kit.core.model.network.NetworkResponse

interface BillNetworkDataSource {
    suspend fun getBills(offset: Int = -1, limit: Int = -1): NetworkResponse<List<NetworkBill>>
    suspend fun addBill(bill: Bill): NetworkResponse<List<NetworkBill>>
    suspend fun addBillList(bills: List<Bill>): NetworkResponse<List<NetworkBill>>
    suspend fun updateBill(bill: Bill): NetworkResponse<List<NetworkBill>>
    suspend fun deleteBill(id: Long): NetworkResponse<Unit>
}
