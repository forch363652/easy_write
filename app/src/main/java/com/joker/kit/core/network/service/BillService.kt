package com.joker.kit.core.network.service

import com.joker.kit.core.model.network.NetworkBill
import com.joker.kit.core.model.network.NetworkResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

/**
 * 账单相关接口
 */
interface BillService {
    @GET("bill")
    suspend fun getBills(
        @Query("offset") offset: Int = -1,
        @Query("limit") limit: Int = -1
    ): NetworkResponse<List<NetworkBill>>

    @POST("bill")
    suspend fun addBill(@Body bill: NetworkBill): NetworkResponse<List<NetworkBill>>

    @POST("bill/list")
    suspend fun addBillList(@Body bills: List<NetworkBill>): NetworkResponse<List<NetworkBill>>

    @PUT("bill")
    suspend fun updateBill(@Body bill: NetworkBill): NetworkResponse<List<NetworkBill>>

    @DELETE("bill")
    suspend fun deleteBill(@Query("id") id: Long): NetworkResponse<Unit>
}
