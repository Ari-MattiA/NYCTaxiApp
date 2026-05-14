package com.example.nyctaxisovellus.data

import retrofit2.http.GET
import retrofit2.http.Path

data class AvgAmountItem(
    val dt: String?,
    val avg_amount: Double?
)

data class PaymentType(
    val id: Int?,
    val name: String?
)

interface TaxiApi {
    @GET("api/v1/yellow_trips/{dt}/{step}/avg_amount")
    suspend fun getAverageAmounts(
        @Path("dt") dt: String,
        @Path("step") step: String
    ): List<AvgAmountItem>


    @GET("api/v1/payment_types")
    suspend fun getPaymentTypes(): List<PaymentType>
}