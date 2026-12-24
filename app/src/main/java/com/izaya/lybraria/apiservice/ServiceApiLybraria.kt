package com.izaya.lybraria.apiservice

import com.izaya.lybraria.modeldata.*
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface ServiceApiLybraria {

    // ==================== AUTH ====================

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthData>>

    @POST("api/auth/refresh")
    fun refreshSync(@Body request: RefreshRequest): Call<ApiResponse<AuthData>>

    @POST("api/auth/logout")
    suspend fun logout(): Response<ApiResponse<String?>>

    // ==================== DASBOR ====================

    @GET("api/dashboard/summary")
    suspend fun getDashboardSummary(): Response<ApiResponse<DataRingkasanDasbor>>

    // ==================== KATEGORI ====================

    @GET("api/categories")
    suspend fun getCategories(
        @Query("q") query: String? = null
    ): Response<ApiResponse<List<DataKategori>>>

    @POST("api/categories")
    suspend fun createCategory(@Body request: KategoriRequest): Response<ApiResponse<DataKategori>>

    @PUT("api/categories/{id}")
    suspend fun updateCategory(
        @Path("id") id: Int,
        @Body request: KategoriRequest
    ): Response<ApiResponse<DataKategori>>

    @DELETE("api/categories/{id}")
    suspend fun deleteCategory(@Path("id") id: Int): Response<ApiResponse<DataKategori>>

    // ==================== BUKU ====================

    @GET("api/books")
    suspend fun getBooks(
        @Query("q") query: String? = null,
        @Query("id_kategori") idKategori: Int? = null,
        @Query("available_only") availableOnly: Boolean? = null
    ): Response<ApiResponse<List<DataBuku>>>

    @POST("api/books")
    suspend fun createBook(@Body request: BukuRequest): Response<ApiResponse<DataBuku>>

    @PUT("api/books/{id}")
    suspend fun updateBook(
        @Path("id") id: Int,
        @Body request: BukuRequest
    ): Response<ApiResponse<DataBuku>>

    @DELETE("api/books/{id}")
    suspend fun deleteBook(@Path("id") id: Int): Response<ApiResponse<DataBuku>>

    // ==================== ANGGOTA ====================

    @GET("api/members/me")
    suspend fun getMyMemberProfile(): Response<ApiResponse<DataAnggota>>

    @GET("api/members")
    suspend fun getMembers(
        @Query("q") query: String? = null,
        @Query("status_akun") statusAkun: String? = null
    ): Response<ApiResponse<List<DataAnggota>>>

    @POST("api/members")
    suspend fun createMember(@Body request: AnggotaCreateRequest): Response<ApiResponse<DataAnggota>>

    @PATCH("api/members/{id}")
    suspend fun updateMember(
        @Path("id") id: Int,
        @Body request: AnggotaUpdateRequest
    ): Response<ApiResponse<DataAnggota>>

    @DELETE("api/members/{id}")
    suspend fun deleteMember(@Path("id") id: Int): Response<ApiResponse<DataAnggota>>

    // ==================== PEMINJAMAN ====================

    @GET("api/loans")
    suspend fun getLoans(
        @Query("q") query: String? = null,
        @Query("status_peminjaman") status: String? = null
    ): Response<ApiResponse<List<DataPeminjaman>>>

    @POST("api/loans")
    suspend fun createLoan(@Body request: PeminjamanCreateRequest): Response<ApiResponse<DataPeminjaman>>

    @PATCH("api/loans/{id}/approve")
    suspend fun approveLoan(
        @Path("id") id: Int,
        @Body request: PeminjamanApproveRequest = PeminjamanApproveRequest()
    ): Response<ApiResponse<DataPeminjaman>>

    @PATCH("api/loans/{id}/reject")
    suspend fun rejectLoan(
        @Path("id") id: Int,
        @Body request: PeminjamanCatatanRequest = PeminjamanCatatanRequest()
    ): Response<ApiResponse<DataPeminjaman>>

    @PATCH("api/loans/{id}/cancel")
    suspend fun cancelLoan(
        @Path("id") id: Int,
        @Body request: PeminjamanCatatanRequest = PeminjamanCatatanRequest()
    ): Response<ApiResponse<DataPeminjaman>>

    @PATCH("api/loans/{id}/return")
    suspend fun returnLoan(
        @Path("id") id: Int,
        @Body request: PeminjamanReturnRequest = PeminjamanReturnRequest()
    ): Response<ApiResponse<DataPeminjaman>>

    @DELETE("api/loans/{id}")
    suspend fun deleteLoan(@Path("id") id: Int): Response<ApiResponse<DataPeminjaman>>

    // ==================== DENDA ====================

    @GET("api/fines")
    suspend fun getFines(
        @Query("q") query: String? = null,
        @Query("status_denda") status: String? = null
    ): Response<ApiResponse<List<DataDenda>>>

    @POST("api/fines")
    suspend fun createFine(@Body request: DendaCreateRequest): Response<ApiResponse<DataDenda>>

    @PATCH("api/fines/{id}")
    suspend fun updateFine(
        @Path("id") id: Int,
        @Body request: DendaUpdateRequest
    ): Response<ApiResponse<DataDenda>>

    @PATCH("api/fines/{id}/pay")
    suspend fun payFine(
        @Path("id") id: Int,
        @Body request: DendaBayarRequest = DendaBayarRequest()
    ): Response<ApiResponse<DataDenda>>

    @DELETE("api/fines/{id}")
    suspend fun deleteFine(@Path("id") id: Int): Response<ApiResponse<DataDenda>>
}
