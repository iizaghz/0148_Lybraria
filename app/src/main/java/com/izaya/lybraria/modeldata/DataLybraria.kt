package com.izaya.lybraria.modeldata

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Representasi teks UI agar seluruh teks statis selalu berasal dari res/values/strings.xml
 * (tanpa hardcoded string pada ViewModel maupun UI), sementara pesan dinamis dari server tetap didukung.
 */
sealed class UiText {
    data class DynamicString(val value: String) : UiText()
    class StringResource(
        @param:StringRes val resId: Int,
        vararg val args: Any
    ) : UiText()

    @Composable
    fun asString(): String = when (this) {
        is DynamicString -> value
        is StringResource -> stringResource(resId, *args)
    }
}

@Serializable
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T? = null,
    val meta: ApiMeta? = null,
    val errors: List<ApiFieldError>? = null
)

@Serializable
data class ApiErrorResponse(
    val success: Boolean = false,
    val message: String = "",
    val errors: List<ApiFieldError>? = null
)

@Serializable
data class ApiMeta(
    val total: Int = 0
)

@Serializable
data class ApiFieldError(
    val field: String = "",
    val message: String = ""
)

// ==================== AUTH & ANGGOTA ====================

@Serializable
data class LoginRequest(
    val identifier: String,
    val password: String
)

@Serializable
data class RefreshRequest(
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class AuthData(
    @SerialName("access_token") val accessToken: String = "",
    @SerialName("refresh_token") val refreshToken: String = "",
    @SerialName("token_type") val tokenType: String = "Bearer",
    val user: DataAnggota = DataAnggota()
)

@Serializable
data class DataAnggota(
    @SerialName("id_anggota") val idAnggota: Int = 0,
    val nim: String? = null,
    @SerialName("nama_lengkap") val namaLengkap: String = "",
    val email: String = "",
    @SerialName("program_studi") val programStudi: String? = null,
    @SerialName("no_telepon") val noTelepon: String? = null,
    val role: String = "",
    @SerialName("status_akun") val statusAkun: String = "AKTIF",
    @SerialName("jumlah_peminjaman_aktif") val jumlahPeminjamanAktif: Int = 0,
    @SerialName("jumlah_denda_belum_lunas") val jumlahDendaBelumLunas: Int = 0,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class AnggotaCreateRequest(
    val nim: String,
    @SerialName("nama_lengkap") val namaLengkap: String,
    val email: String,
    val password: String,
    @SerialName("program_studi") val programStudi: String? = null,
    @SerialName("no_telepon") val noTelepon: String? = null
)

@Serializable
data class AnggotaUpdateRequest(
    val nim: String? = null,
    @SerialName("nama_lengkap") val namaLengkap: String? = null,
    val email: String? = null,
    val password: String? = null,
    @SerialName("program_studi") val programStudi: String? = null,
    @SerialName("no_telepon") val noTelepon: String? = null,
    @SerialName("status_akun") val statusAkun: String? = null
)

// ==================== DASBOR ====================

@Serializable
data class DataRingkasanDasbor(
    @SerialName("total_buku_aktif") val totalBukuAktif: Int = 0,
    @SerialName("total_eksemplar_tersedia") val totalEksemplarTersedia: Int = 0,
    @SerialName("total_kategori") val totalKategori: Int = 0,
    @SerialName("total_anggota_aktif") val totalAnggotaAktif: Int = 0,
    @SerialName("total_anggota_nonaktif") val totalAnggotaNonaktif: Int = 0,
    @SerialName("peminjaman_diajukan") val peminjamanDiajukan: Int = 0,
    @SerialName("peminjaman_dipinjam") val peminjamanDipinjam: Int = 0,
    @SerialName("peminjaman_terlambat") val peminjamanTerlambat: Int = 0,
    @SerialName("denda_belum_lunas_count") val dendaBelumLunasCount: Int = 0,
    @SerialName("denda_belum_lunas_nominal") val dendaBelumLunasNominal: Double = 0.0
)

// ==================== KATEGORI ====================

@Serializable
data class DataKategori(
    @SerialName("id_kategori") val idKategori: Int = 0,
    @SerialName("nama_kategori") val namaKategori: String = "",
    val deskripsi: String? = null,
    @SerialName("jumlah_buku") val jumlahBuku: Int = 0,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class KategoriRequest(
    @SerialName("nama_kategori") val namaKategori: String,
    val deskripsi: String? = null
)

// ==================== BUKU ====================

@Serializable
data class DataBuku(
    @SerialName("id_buku") val idBuku: Int = 0,
    @SerialName("id_kategori") val idKategori: Int = 0,
    @SerialName("nama_kategori") val namaKategori: String = "",
    @SerialName("kode_buku") val kodeBuku: String = "",
    val isbn: String? = null,
    val judul: String = "",
    val penulis: String = "",
    val penerbit: String = "",
    @SerialName("tahun_terbit") val tahunTerbit: Int = 0,
    @SerialName("stok_total") val stokTotal: Int = 0,
    @SerialName("stok_tersedia") val stokTersedia: Int = 0,
    @SerialName("lokasi_rak") val lokasiRak: String? = null,
    val deskripsi: String? = null,
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class BukuRequest(
    @SerialName("id_kategori") val idKategori: Int,
    @SerialName("kode_buku") val kodeBuku: String,
    val isbn: String? = null,
    val judul: String,
    val penulis: String,
    val penerbit: String,
    @SerialName("tahun_terbit") val tahunTerbit: Int,
    @SerialName("stok_total") val stokTotal: Int,
    @SerialName("lokasi_rak") val lokasiRak: String? = null,
    val deskripsi: String? = null
)

// ==================== PEMINJAMAN ====================

@Serializable
data class DataPeminjaman(
    @SerialName("id_peminjaman") val idPeminjaman: Int = 0,
    @SerialName("kode_peminjaman") val kodePeminjaman: String = "",
    @SerialName("id_anggota") val idAnggota: Int = 0,
    @SerialName("anggota_nim") val anggotaNim: String? = null,
    @SerialName("anggota_nama") val anggotaNama: String = "",
    @SerialName("anggota_email") val anggotaEmail: String = "",
    @SerialName("anggota_program_studi") val anggotaProgramStudi: String? = null,
    @SerialName("id_buku") val idBuku: Int = 0,
    @SerialName("buku_kode") val bukuKode: String = "",
    @SerialName("buku_judul") val bukuJudul: String = "",
    @SerialName("buku_penulis") val bukuPenulis: String = "",
    @SerialName("buku_lokasi_rak") val bukuLokasiRak: String? = null,
    val jumlah: Int = 1,
    @SerialName("tanggal_pengajuan") val tanggalPengajuan: String = "",
    @SerialName("tanggal_pinjam") val tanggalPinjam: String? = null,
    @SerialName("tanggal_jatuh_tempo") val tanggalJatuhTempo: String? = null,
    @SerialName("tanggal_kembali") val tanggalKembali: String? = null,
    @SerialName("status_peminjaman") val statusPeminjaman: String = "",
    val catatan: String? = null,
    @SerialName("id_denda") val idDenda: Int? = null,
    @SerialName("hari_terlambat") val hariTerlambat: Int? = null,
    @SerialName("tarif_per_hari") val tarifPerHari: Double? = null,
    @SerialName("total_denda") val totalDenda: Double? = null,
    @SerialName("status_denda") val statusDenda: String? = null,
    @SerialName("tanggal_bayar_denda") val tanggalBayarDenda: String? = null
)

@Serializable
data class PeminjamanCreateRequest(
    @SerialName("id_anggota") val idAnggota: Int? = null,
    @SerialName("id_buku") val idBuku: Int,
    val jumlah: Int = 1,
    @SerialName("tanggal_pinjam") val tanggalPinjam: String? = null,
    @SerialName("tanggal_jatuh_tempo") val tanggalJatuhTempo: String? = null,
    val catatan: String? = null
)

@Serializable
data class PeminjamanApproveRequest(
    @SerialName("tanggal_pinjam") val tanggalPinjam: String? = null,
    @SerialName("tanggal_jatuh_tempo") val tanggalJatuhTempo: String? = null,
    val catatan: String? = null
)

@Serializable
data class PeminjamanCatatanRequest(
    val catatan: String? = null
)

@Serializable
data class PeminjamanReturnRequest(
    @SerialName("tanggal_kembali") val tanggalKembali: String? = null,
    val catatan: String? = null
)

// ==================== DENDA ====================

@Serializable
data class DataDenda(
    @SerialName("id_denda") val idDenda: Int = 0,
    @SerialName("id_peminjaman") val idPeminjaman: Int = 0,
    @SerialName("kode_peminjaman") val kodePeminjaman: String = "",
    @SerialName("id_anggota") val idAnggota: Int = 0,
    @SerialName("anggota_nim") val anggotaNim: String? = null,
    @SerialName("anggota_nama") val anggotaNama: String = "",
    @SerialName("anggota_email") val anggotaEmail: String = "",
    @SerialName("id_buku") val idBuku: Int = 0,
    @SerialName("buku_kode") val bukuKode: String = "",
    @SerialName("buku_judul") val bukuJudul: String = "",
    @SerialName("tanggal_pinjam") val tanggalPinjam: String? = null,
    @SerialName("tanggal_jatuh_tempo") val tanggalJatuhTempo: String? = null,
    @SerialName("tanggal_kembali") val tanggalKembali: String? = null,
    @SerialName("status_peminjaman") val statusPeminjaman: String? = null,
    @SerialName("hari_terlambat") val hariTerlambat: Int = 0,
    @SerialName("tarif_per_hari") val tarifPerHari: Double = 1000.0,
    @SerialName("total_denda") val totalDenda: Double = 0.0,
    @SerialName("status_denda") val statusDenda: String = "BELUM_LUNAS",
    @SerialName("tanggal_bayar") val tanggalBayar: String? = null,
    val keterangan: String? = null
)

@Serializable
data class DendaCreateRequest(
    @SerialName("id_peminjaman") val idPeminjaman: Int,
    @SerialName("hari_terlambat") val hariTerlambat: Int,
    @SerialName("tarif_per_hari") val tarifPerHari: Double = 1000.0,
    @SerialName("total_denda") val totalDenda: Double? = null,
    val keterangan: String? = null
)

@Serializable
data class DendaUpdateRequest(
    @SerialName("hari_terlambat") val hariTerlambat: Int? = null,
    @SerialName("tarif_per_hari") val tarifPerHari: Double? = null,
    @SerialName("total_denda") val totalDenda: Double? = null,
    val keterangan: String? = null
)

@Serializable
data class DendaBayarRequest(
    @SerialName("tanggal_bayar") val tanggalBayar: String? = null,
    val keterangan: String? = null
)
