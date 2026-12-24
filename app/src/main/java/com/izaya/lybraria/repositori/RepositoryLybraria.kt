package com.izaya.lybraria.repositori

import com.izaya.lybraria.R
import com.izaya.lybraria.apiservice.ServiceApiLybraria
import com.izaya.lybraria.modeldata.*
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

sealed class HasilApi<out T> {
    data class Sukses<T>(val data: T, val message: String = "") : HasilApi<T>()
    data class Gagal(val pesan: UiText, val code: Int? = null) : HasilApi<Nothing>()
}

interface RepositoryLybraria {
    val sessionManager: SessionManager

    suspend fun login(identifier: String, password: String): HasilApi<AuthData>
    suspend fun logout(): HasilApi<Unit>
    suspend fun getMyProfile(): HasilApi<DataAnggota>
    suspend fun getDashboardSummary(): HasilApi<DataRingkasanDasbor>

    suspend fun getCategories(query: String? = null): HasilApi<List<DataKategori>>
    suspend fun createCategory(request: KategoriRequest): HasilApi<DataKategori>
    suspend fun updateCategory(id: Int, request: KategoriRequest): HasilApi<DataKategori>
    suspend fun deleteCategory(id: Int): HasilApi<DataKategori>

    suspend fun getBooks(
        query: String? = null,
        idKategori: Int? = null,
        availableOnly: Boolean? = null
    ): HasilApi<List<DataBuku>>
    suspend fun createBook(request: BukuRequest): HasilApi<DataBuku>
    suspend fun updateBook(id: Int, request: BukuRequest): HasilApi<DataBuku>
    suspend fun deleteBook(id: Int): HasilApi<DataBuku>

    suspend fun getMembers(query: String? = null, statusAkun: String? = null): HasilApi<List<DataAnggota>>
    suspend fun createMember(request: AnggotaCreateRequest): HasilApi<DataAnggota>
    suspend fun updateMember(id: Int, request: AnggotaUpdateRequest): HasilApi<DataAnggota>
    suspend fun deleteMember(id: Int): HasilApi<DataAnggota>

    suspend fun getLoans(query: String? = null, status: String? = null): HasilApi<List<DataPeminjaman>>
    suspend fun createLoan(request: PeminjamanCreateRequest): HasilApi<DataPeminjaman>
    suspend fun approveLoan(id: Int, request: PeminjamanApproveRequest = PeminjamanApproveRequest()): HasilApi<DataPeminjaman>
    suspend fun rejectLoan(id: Int, catatan: String? = null): HasilApi<DataPeminjaman>
    suspend fun cancelLoan(id: Int, catatan: String? = null): HasilApi<DataPeminjaman>
    suspend fun returnLoan(id: Int, tanggalKembali: String?, catatan: String?): HasilApi<DataPeminjaman>
    suspend fun deleteLoan(id: Int): HasilApi<DataPeminjaman>

    suspend fun getFines(query: String? = null, status: String? = null): HasilApi<List<DataDenda>>
    suspend fun createFine(request: DendaCreateRequest): HasilApi<DataDenda>
    suspend fun updateFine(id: Int, request: DendaUpdateRequest): HasilApi<DataDenda>
    suspend fun payFine(id: Int, tanggalBayar: String? = null, keterangan: String? = null): HasilApi<DataDenda>
    suspend fun deleteFine(id: Int): HasilApi<DataDenda>
}

class JaringanRepositoryLybraria(
    private val serviceApi: ServiceApiLybraria,
    override val sessionManager: SessionManager,
    private val json: Json
) : RepositoryLybraria {

    override suspend fun login(identifier: String, password: String): HasilApi<AuthData> {
        val result = safeApiCall { serviceApi.login(LoginRequest(identifier, password)) }
        if (result is HasilApi.Sukses) {
            sessionManager.saveSession(
                accessToken = result.data.accessToken,
                refreshToken = result.data.refreshToken,
                user = result.data.user
            )
        }
        return result
    }

    override suspend fun logout(): HasilApi<Unit> {
        runCatching { serviceApi.logout() }
        sessionManager.clearSession()
        return HasilApi.Sukses(Unit)
    }

    override suspend fun getMyProfile(): HasilApi<DataAnggota> {
        val result = safeApiCall { serviceApi.getMyMemberProfile() }
        if (result is HasilApi.Sukses) {
            sessionManager.updateUser(result.data)
        }
        return result
    }

    override suspend fun getDashboardSummary(): HasilApi<DataRingkasanDasbor> =
        safeApiCall { serviceApi.getDashboardSummary() }

    override suspend fun getCategories(query: String?): HasilApi<List<DataKategori>> =
        safeApiCall { serviceApi.getCategories(query?.takeIf { it.isNotBlank() }) }

    override suspend fun createCategory(request: KategoriRequest): HasilApi<DataKategori> =
        safeApiCall { serviceApi.createCategory(request) }

    override suspend fun updateCategory(id: Int, request: KategoriRequest): HasilApi<DataKategori> =
        safeApiCall { serviceApi.updateCategory(id, request) }

    override suspend fun deleteCategory(id: Int): HasilApi<DataKategori> =
        safeApiCall { serviceApi.deleteCategory(id) }

    override suspend fun getBooks(
        query: String?,
        idKategori: Int?,
        availableOnly: Boolean?
    ): HasilApi<List<DataBuku>> = safeApiCall {
        serviceApi.getBooks(
            query = query?.takeIf { it.isNotBlank() },
            idKategori = idKategori,
            availableOnly = availableOnly
        )
    }

    override suspend fun createBook(request: BukuRequest): HasilApi<DataBuku> =
        safeApiCall { serviceApi.createBook(request) }

    override suspend fun updateBook(id: Int, request: BukuRequest): HasilApi<DataBuku> =
        safeApiCall { serviceApi.updateBook(id, request) }

    override suspend fun deleteBook(id: Int): HasilApi<DataBuku> =
        safeApiCall { serviceApi.deleteBook(id) }

    override suspend fun getMembers(query: String?, statusAkun: String?): HasilApi<List<DataAnggota>> =
        safeApiCall {
            serviceApi.getMembers(
                query = query?.takeIf { it.isNotBlank() },
                statusAkun = statusAkun?.takeIf { it.isNotBlank() }
            )
        }

    override suspend fun createMember(request: AnggotaCreateRequest): HasilApi<DataAnggota> =
        safeApiCall { serviceApi.createMember(request) }

    override suspend fun updateMember(id: Int, request: AnggotaUpdateRequest): HasilApi<DataAnggota> =
        safeApiCall { serviceApi.updateMember(id, request) }

    override suspend fun deleteMember(id: Int): HasilApi<DataAnggota> =
        safeApiCall { serviceApi.deleteMember(id) }

    override suspend fun getLoans(query: String?, status: String?): HasilApi<List<DataPeminjaman>> =
        safeApiCall {
            serviceApi.getLoans(
                query = query?.takeIf { it.isNotBlank() },
                status = status?.takeIf { it.isNotBlank() }
            )
        }

    override suspend fun createLoan(request: PeminjamanCreateRequest): HasilApi<DataPeminjaman> =
        safeApiCall { serviceApi.createLoan(request) }

    override suspend fun approveLoan(id: Int, request: PeminjamanApproveRequest): HasilApi<DataPeminjaman> =
        safeApiCall { serviceApi.approveLoan(id, request) }

    override suspend fun rejectLoan(id: Int, catatan: String?): HasilApi<DataPeminjaman> =
        safeApiCall { serviceApi.rejectLoan(id, PeminjamanCatatanRequest(catatan)) }

    override suspend fun cancelLoan(id: Int, catatan: String?): HasilApi<DataPeminjaman> =
        safeApiCall { serviceApi.cancelLoan(id, PeminjamanCatatanRequest(catatan)) }

    override suspend fun returnLoan(
        id: Int,
        tanggalKembali: String?,
        catatan: String?
    ): HasilApi<DataPeminjaman> = safeApiCall {
        serviceApi.returnLoan(id, PeminjamanReturnRequest(tanggalKembali, catatan))
    }

    override suspend fun deleteLoan(id: Int): HasilApi<DataPeminjaman> =
        safeApiCall { serviceApi.deleteLoan(id) }

    override suspend fun getFines(query: String?, status: String?): HasilApi<List<DataDenda>> =
        safeApiCall {
            serviceApi.getFines(
                query = query?.takeIf { it.isNotBlank() },
                status = status?.takeIf { it.isNotBlank() }
            )
        }

    override suspend fun createFine(request: DendaCreateRequest): HasilApi<DataDenda> =
        safeApiCall { serviceApi.createFine(request) }

    override suspend fun updateFine(id: Int, request: DendaUpdateRequest): HasilApi<DataDenda> =
        safeApiCall { serviceApi.updateFine(id, request) }

    override suspend fun payFine(
        id: Int,
        tanggalBayar: String?,
        keterangan: String?
    ): HasilApi<DataDenda> = safeApiCall {
        serviceApi.payFine(id, DendaBayarRequest(tanggalBayar, keterangan))
    }

    override suspend fun deleteFine(id: Int): HasilApi<DataDenda> =
        safeApiCall { serviceApi.deleteFine(id) }

    private suspend fun <T> safeApiCall(block: suspend () -> Response<ApiResponse<T>>): HasilApi<T> {
        return try {
            val response = block()
            val body = response.body()
            if (response.isSuccessful && body != null && body.success && body.data != null) {
                HasilApi.Sukses(body.data, body.message)
            } else {
                HasilApi.Gagal(parseErrorMessage(response), response.code())
            }
        } catch (_: SocketTimeoutException) {
            HasilApi.Gagal(UiText.StringResource(R.string.err_network_timeout))
        } catch (_: IOException) {
            HasilApi.Gagal(UiText.StringResource(R.string.err_network_io))
        } catch (e: Exception) {
            val msg = e.message?.takeIf { it.isNotBlank() }
            if (msg != null) {
                HasilApi.Gagal(UiText.DynamicString(msg))
            } else {
                HasilApi.Gagal(UiText.StringResource(R.string.err_unexpected))
            }
        }
    }

    private fun <T> parseErrorMessage(response: Response<ApiResponse<T>>): UiText {
        val rawError = runCatching { response.errorBody()?.string() }.getOrNull()
        if (!rawError.isNullOrBlank()) {
            val parsed = runCatching { json.decodeFromString<ApiErrorResponse>(rawError) }.getOrNull()
            if (parsed != null) {
                val fieldDetail = parsed.errors?.firstOrNull()?.message?.takeIf { it.isNotBlank() }
                if (!fieldDetail.isNullOrBlank()) return UiText.DynamicString(fieldDetail)
                if (parsed.message.isNotBlank()) return UiText.DynamicString(parsed.message)
            }
        }
        return when (response.code()) {
            401 -> UiText.StringResource(R.string.err_http_401)
            403 -> UiText.StringResource(R.string.err_http_403)
            404 -> UiText.StringResource(R.string.err_http_404)
            409 -> UiText.StringResource(R.string.err_http_409)
            in 500..599 -> UiText.StringResource(R.string.err_http_500)
            else -> UiText.StringResource(R.string.err_http_generic, response.code())
        }
    }
}
