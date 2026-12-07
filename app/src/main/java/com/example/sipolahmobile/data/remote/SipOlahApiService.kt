package com.example.sipolahmobile.data.remote

import com.example.sipolahmobile.data.remote.dto.AdminDto
import com.example.sipolahmobile.data.remote.dto.ApiListResponse
import com.example.sipolahmobile.data.remote.dto.ApiResponse
import com.example.sipolahmobile.data.remote.dto.ChangePasswordRequest
import com.example.sipolahmobile.data.remote.dto.JenisOlahanDto
import com.example.sipolahmobile.data.remote.dto.JenisOlahanRequest
import com.example.sipolahmobile.data.remote.dto.JenisSampahDto
import com.example.sipolahmobile.data.remote.dto.JenisSampahRequest
import com.example.sipolahmobile.data.remote.dto.KomposisiDto
import com.example.sipolahmobile.data.remote.dto.LaravelPageDto
import com.example.sipolahmobile.data.remote.dto.LoginDataDto
import com.example.sipolahmobile.data.remote.dto.LoginRequest
import com.example.sipolahmobile.data.remote.dto.PicPengolahDto
import com.example.sipolahmobile.data.remote.dto.PicPengolahRequest
import com.example.sipolahmobile.data.remote.dto.StatusOperasionalDto
import com.example.sipolahmobile.data.remote.dto.StoreKomposisiRequest
import com.example.sipolahmobile.data.remote.dto.UpdateStatusOperasionalRequest
import com.example.sipolahmobile.data.remote.dto.WargaDto
import com.example.sipolahmobile.data.remote.dto.WargaRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface SipOlahApiService {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<LoginDataDto>>

    @GET("auth/me")
    suspend fun getMe(): Response<ApiResponse<AdminDto>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Any>>

    @PATCH("auth/me/password")
    suspend fun changePassword(@Body body: ChangePasswordRequest): Response<ApiResponse<Any>>

    // Status Operasional
    @GET("status-operasional")
    suspend fun getStatusOperasional(): Response<ApiResponse<StatusOperasionalDto>>

    @PATCH("status-operasional")
    suspend fun updateStatusOperasional(
        @Body body: UpdateStatusOperasionalRequest
    ): Response<ApiResponse<StatusOperasionalDto>>

    // Jenis Sampah
    @GET("jenis-sampah")
    suspend fun getJenisSampah(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): Response<ApiResponse<LaravelPageDto<JenisSampahDto>>>

    @POST("jenis-sampah")
    suspend fun createJenisSampah(
        @Body body: JenisSampahRequest
    ): Response<ApiResponse<JenisSampahDto>>

    @PUT("jenis-sampah/{id}")
    suspend fun updateJenisSampah(
        @Path("id") id: Long,
        @Body body: JenisSampahRequest
    ): Response<ApiResponse<JenisSampahDto>>

    // Jenis Olahan & Komposisi
    @GET("jenis-olahan")
    suspend fun getJenisOlahan(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): Response<ApiResponse<LaravelPageDto<JenisOlahanDto>>>

    @POST("jenis-olahan")
    suspend fun createJenisOlahan(
        @Body body: JenisOlahanRequest
    ): Response<ApiResponse<JenisOlahanDto>>

    @PUT("jenis-olahan/{id}")
    suspend fun updateJenisOlahan(
        @Path("id") id: Long,
        @Body body: JenisOlahanRequest
    ): Response<ApiResponse<JenisOlahanDto>>

    @GET("jenis-olahan/{id}/komposisi")
    suspend fun getKomposisi(
        @Path("id") idJenisOlahan: Long
    ): Response<ApiResponse<List<KomposisiDto>>>

    @POST("jenis-olahan/{id}/komposisi")
    suspend fun addKomposisi(
        @Path("id") idJenisOlahan: Long,
        @Body body: StoreKomposisiRequest
    ): Response<ApiResponse<KomposisiDto>>

    @DELETE("jenis-olahan/{id}/komposisi/{idKomposisi}")
    suspend fun deleteKomposisi(
        @Path("id") idJenisOlahan: Long,
        @Path("idKomposisi") idKomposisi: Long
    ): Response<ApiResponse<Any>>

    // PIC Pengolah
    @GET("pic-pengolah")
    suspend fun getPicPengolah(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): Response<ApiListResponse<PicPengolahDto>>

    @POST("pic-pengolah")
    suspend fun createPicPengolah(
        @Body body: PicPengolahRequest
    ): Response<ApiResponse<PicPengolahDto>>

    // Warga
    @GET("warga")
    suspend fun getWarga(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): Response<ApiListResponse<WargaDto>>

    @POST("warga")
    suspend fun createWarga(
        @Body body: WargaRequest
    ): Response<ApiResponse<WargaDto>>
}
