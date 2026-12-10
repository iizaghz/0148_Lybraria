package com.izaya.lybraria.uicontroller.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.izaya.lybraria.R
import kotlinx.coroutines.launch

data class ItemBukuUi(
    val idBuku: Int,
    val idKategori: Int,
    val namaKategori: String,
    val kodeBuku: String,
    val isbn: String? = null,
    val judul: String,
    val penulis: String,
    val penerbit: String,
    val tahunTerbit: Int,
    val stokTotal: Int,
    val stokTersedia: Int,
    val lokasiRak: String? = null,
    val deskripsi: String? = null
)

fun sampleBukuUi(): List<ItemBukuUi> = listOf(
    ItemBukuUi(
        idBuku = 1,
        idKategori = 1,
        namaKategori = "Pemrograman",
        kodeBuku = "BK-001",
        isbn = "978-602-001-001-1",
        judul = "Kotlin & Jetpack Compose Modern",
        penulis = "Andi Pratama",
        penerbit = "Informatika Kampus",
        tahunTerbit = 2025,
        stokTotal = 6,
        stokTersedia = 5,
        lokasiRak = "Rak A-01",
        deskripsi = "Panduan praktis membangun antarmuka Android modern menggunakan Kotlin dan Jetpack Compose."
    ),
    ItemBukuUi(
        idBuku = 2,
        idKategori = 2,
        namaKategori = "Basis Data",
        kodeBuku = "BK-002",
        isbn = "978-602-001-002-8",
        judul = "Sistem Basis Data PostgreSQL",
        penulis = "Budi Santoso",
        penerbit = "Pustaka Sains",
        tahunTerbit = 2024,
        stokTotal = 5,
        stokTersedia = 4,
        lokasiRak = "Rak B-02",
        deskripsi = "Konsep ERD, normalisasi, transaksi ACID, serta optimasi query PostgreSQL."
    ),
    ItemBukuUi(
        idBuku = 3,
        idKategori = 3,
        namaKategori = "Jaringan Komputer",
        kodeBuku = "BK-003",
        isbn = "978-602-001-003-5",
        judul = "Arsitektur Jaringan & Keamanan",
        penulis = "Citra Lestari",
        penerbit = "Graha Teknologi",
        tahunTerbit = 2023,
        stokTotal = 3,
        stokTersedia = 0,
        lokasiRak = "Rak C-04",
        deskripsi = "Dasar protokol jaringan komputer, routing, serta keamanan layanan REST API."
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanBuku(
    isAdmin: Boolean,
    showTopBar: Boolean = true
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val categories = remember { sampleKategoriUi() }
    val books = remember { mutableStateListOf<ItemBukuUi>().apply { addAll(sampleBukuUi()) } }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }
    var selectedBookForDetail by remember { mutableStateOf<ItemBukuUi?>(null) }
    var bookToEdit by remember { mutableStateOf<ItemBukuUi?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var bookToDelete by remember { mutableStateOf<ItemBukuUi?>(null) }

    val filteredBooks = remember(books.toList(), searchQuery, selectedCategoryId) {
        val q = searchQuery.trim()
        books.filter { book ->
            val matchCategory = selectedCategoryId == null || book.idKategori == selectedCategoryId
            val matchQuery = q.isEmpty() ||
                book.judul.contains(q, ignoreCase = true) ||
                book.penulis.contains(q, ignoreCase = true) ||
                book.kodeBuku.contains(q, ignoreCase = true) ||
                (book.isbn?.contains(q, ignoreCase = true) == true)
            matchCategory && matchQuery
        }
    }

    Scaffold(
        topBar = {
            if (showTopBar) {
                LybrariaTopAppBar(
                    title = stringResource(if (isAdmin) R.string.title_books_admin else R.string.title_books_member)
                )
            }
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(onClick = { showCreateDialog = true }) {
                    Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.add_book))
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = dimensionResource(R.dimen.padding_medium))
        ) {
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
            SearchBarField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = stringResource(R.string.search_books_placeholder)
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { selectedCategoryId = null },
                        label = { Text(stringResource(R.string.all)) }
                    )
                }
                items(categories, key = { it.idKategori }) { cat ->
                    FilterChip(
                        selected = selectedCategoryId == cat.idKategori,
                        onClick = { selectedCategoryId = cat.idKategori },
                        label = { Text(cat.namaKategori) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            if (filteredBooks.isEmpty()) {
                EmptyStateView(
                    message = stringResource(R.string.empty_books),
                    actionLabel = stringResource(R.string.clear),
                    onAction = {
                        searchQuery = ""
                        selectedCategoryId = null
                    }
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    items(filteredBooks, key = { it.idBuku }) { book ->
                        KartuBuku(
                            book = book,
                            isAdmin = isAdmin,
                            onClick = { selectedBookForDetail = book },
                            onEdit = { bookToEdit = book },
                            onDelete = { bookToDelete = book }
                        )
                    }
                }
            }
        }
    }

    selectedBookForDetail?.let { book ->
        DialogDetailBuku(
            book = book,
            isAdmin = isAdmin,
            onDismiss = { selectedBookForDetail = null },
            onRequestLoan = { _, _ ->
                selectedBookForDetail = null
                scope.launch {
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.msg_loan_requested, book.kodeBuku)
                    )
                }
            }
        )
    }

    if (showCreateDialog || bookToEdit != null) {
        DialogFormBuku(
            existingBook = bookToEdit,
            categories = categories,
            onDismiss = {
                showCreateDialog = false
                bookToEdit = null
            },
            onSubmit = { submitted ->
                val editing = bookToEdit
                if (editing == null) {
                    val nextId = (books.maxOfOrNull { it.idBuku } ?: 0) + 1
                    books.add(0, submitted.copy(idBuku = nextId))
                    showCreateDialog = false
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            context.getString(R.string.msg_book_created, submitted.judul)
                        )
                    }
                } else {
                    val idx = books.indexOfFirst { it.idBuku == editing.idBuku }
                    if (idx >= 0) {
                        books[idx] = submitted.copy(idBuku = editing.idBuku)
                    }
                    bookToEdit = null
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            context.getString(R.string.msg_book_updated, submitted.judul)
                        )
                    }
                }
            }
        )
    }

    bookToDelete?.let { book ->
        DialogKonfirmasi(
            title = stringResource(R.string.delete_book_title),
            message = stringResource(R.string.delete_book_msg, book.judul, book.kodeBuku),
            confirmText = stringResource(R.string.btn_deactivate),
            isDestructive = true,
            onConfirm = {
                books.removeAll { it.idBuku == book.idBuku }
                bookToDelete = null
                scope.launch {
                    snackbarHostState.showSnackbar(context.getString(R.string.msg_book_deleted))
                }
            },
            onDismiss = { bookToDelete = null }
        )
    }
}

@Composable
private fun KartuBuku(
    book: ItemBukuUi,
    isAdmin: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dash = stringResource(R.string.dash)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.book_meta_line, book.kodeBuku, book.namaKategori),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                StatusBadge(if (book.stokTersedia > 0) "TERSEDIA" else "HABIS")
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = book.judul,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.book_author_line, book.penulis, book.tahunTerbit, book.penerbit),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        R.string.book_stock_rack_line,
                        book.stokTersedia,
                        book.stokTotal,
                        book.lokasiRak ?: dash
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
                if (isAdmin) {
                    Row {
                        IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.edit), modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.delete),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogDetailBuku(
    book: ItemBukuUi,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onRequestLoan: (Int, String?) -> Unit
) {
    val dash = stringResource(R.string.dash)
    var jumlahStr by remember { mutableStateOf("1") }
    var catatan by remember { mutableStateOf("") }
    var localErrorRes by remember { mutableStateOf<Int?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(book.judul, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(stringResource(R.string.book_detail_code, book.kodeBuku), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.book_detail_isbn, book.isbn ?: dash), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.book_detail_category, book.namaKategori), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.book_detail_author, book.penulis), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.book_detail_publisher, book.penerbit, book.tahunTerbit), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.book_detail_rack, book.lokasiRak ?: dash), style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = stringResource(R.string.book_detail_availability, book.stokTersedia, book.stokTotal),
                    fontWeight = FontWeight.SemiBold,
                    color = if (book.stokTersedia > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
                if (!book.deskripsi.isNullOrBlank()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(book.deskripsi, style = MaterialTheme.typography.bodySmall)
                }

                if (!isAdmin) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    Text(
                        stringResource(R.string.book_request_section),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = jumlahStr,
                        onValueChange = {
                            jumlahStr = it.filter { ch -> ch.isDigit() }
                            localErrorRes = null
                        },
                        label = { Text(stringResource(R.string.label_loan_qty)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        enabled = book.stokTersedia > 0,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = catatan,
                        onValueChange = { catatan = it },
                        label = { Text(stringResource(R.string.label_note_optional)) },
                        enabled = book.stokTersedia > 0,
                        modifier = Modifier.fillMaxWidth()
                    )
                    localErrorRes?.let { resId ->
                        val msg = if (resId == R.string.err_qty_exceeds_stock) {
                            stringResource(resId, book.stokTersedia)
                        } else {
                            stringResource(resId)
                        }
                        Text(msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    if (book.stokTersedia == 0) {
                        Text(
                            stringResource(R.string.book_out_of_stock_notice),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (!isAdmin) {
                Button(
                    enabled = book.stokTersedia > 0,
                    onClick = {
                        val qty = jumlahStr.toIntOrNull()
                        when {
                            qty == null || qty < 1 -> localErrorRes = R.string.err_qty_min
                            qty > book.stokTersedia -> localErrorRes = R.string.err_qty_exceeds_stock
                            else -> onRequestLoan(qty, catatan.trim().ifEmpty { null })
                        }
                    }
                ) {
                    Text(stringResource(R.string.btn_request_loan))
                }
            } else {
                Button(onClick = onDismiss) { Text(stringResource(R.string.close)) }
            }
        },
        dismissButton = {
            if (!isAdmin) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogFormBuku(
    existingBook: ItemBukuUi?,
    categories: List<ItemKategoriUi>,
    onDismiss: () -> Unit,
    onSubmit: (ItemBukuUi) -> Unit
) {
    var kodeBuku by remember { mutableStateOf(existingBook?.kodeBuku ?: "") }
    var isbn by remember { mutableStateOf(existingBook?.isbn ?: "") }
    var judul by remember { mutableStateOf(existingBook?.judul ?: "") }
    var penulis by remember { mutableStateOf(existingBook?.penulis ?: "") }
    var penerbit by remember { mutableStateOf(existingBook?.penerbit ?: "") }
    var tahunTerbit by remember { mutableStateOf(existingBook?.tahunTerbit?.toString() ?: "2026") }
    var stokTotal by remember { mutableStateOf(existingBook?.stokTotal?.toString() ?: "1") }
    var lokasiRak by remember { mutableStateOf(existingBook?.lokasiRak ?: "") }
    var deskripsi by remember { mutableStateOf(existingBook?.deskripsi ?: "") }
    var selectedCatId by remember {
        mutableStateOf(existingBook?.idKategori ?: categories.firstOrNull()?.idKategori ?: 0)
    }
    var catMenuExpanded by remember { mutableStateOf(false) }
    var errorRes by remember { mutableStateOf<Int?>(null) }

    val selectedCat = categories.firstOrNull { it.idKategori == selectedCatId }
    val selectedCatName = selectedCat?.namaKategori
        ?: stringResource(R.string.placeholder_choose_category)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(if (existingBook == null) R.string.dialog_add_book else R.string.dialog_edit_book),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                OutlinedTextField(value = kodeBuku, onValueChange = { kodeBuku = it; errorRes = null }, label = { Text(stringResource(R.string.label_book_code)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = isbn, onValueChange = { isbn = it }, label = { Text(stringResource(R.string.label_isbn)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = judul, onValueChange = { judul = it; errorRes = null }, label = { Text(stringResource(R.string.label_book_title)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = penulis, onValueChange = { penulis = it; errorRes = null }, label = { Text(stringResource(R.string.label_author)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = penerbit, onValueChange = { penerbit = it; errorRes = null }, label = { Text(stringResource(R.string.label_publisher)) }, singleLine = true, modifier = Modifier.fillMaxWidth())

                ExposedDropdownMenuBox(expanded = catMenuExpanded, onExpandedChange = { catMenuExpanded = !catMenuExpanded }) {
                    OutlinedTextField(
                        value = selectedCatName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.label_category)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catMenuExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = catMenuExpanded, onDismissRequest = { catMenuExpanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.namaKategori) },
                                onClick = {
                                    selectedCatId = cat.idKategori
                                    catMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    OutlinedTextField(
                        value = tahunTerbit,
                        onValueChange = { tahunTerbit = it.filter { c -> c.isDigit() }; errorRes = null },
                        label = { Text(stringResource(R.string.label_year)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stokTotal,
                        onValueChange = { stokTotal = it.filter { c -> c.isDigit() }; errorRes = null },
                        label = { Text(stringResource(R.string.label_stock_total)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(value = lokasiRak, onValueChange = { lokasiRak = it }, label = { Text(stringResource(R.string.label_rack)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = deskripsi, onValueChange = { deskripsi = it }, label = { Text(stringResource(R.string.label_description)) }, modifier = Modifier.fillMaxWidth())

                errorRes?.let { resId ->
                    Text(stringResource(resId), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val tahun = tahunTerbit.toIntOrNull()
                    val stok = stokTotal.toIntOrNull()
                    when {
                        kodeBuku.isBlank() || judul.isBlank() || penulis.isBlank() || penerbit.isBlank() ->
                            errorRes = R.string.err_book_required_fields
                        selectedCat == null -> errorRes = R.string.err_category_required
                        tahun == null || tahun < 1000 || tahun > 9999 -> errorRes = R.string.err_year_invalid
                        stok == null || stok < 0 -> errorRes = R.string.err_stock_invalid
                        else -> onSubmit(
                            ItemBukuUi(
                                idBuku = existingBook?.idBuku ?: 0,
                                idKategori = selectedCat.idKategori,
                                namaKategori = selectedCat.namaKategori,
                                kodeBuku = kodeBuku.trim(),
                                isbn = isbn.trim().ifEmpty { null },
                                judul = judul.trim(),
                                penulis = penulis.trim(),
                                penerbit = penerbit.trim(),
                                tahunTerbit = tahun,
                                stokTotal = stok,
                                stokTersedia = stok,
                                lokasiRak = lokasiRak.trim().ifEmpty { null },
                                deskripsi = deskripsi.trim().ifEmpty { null }
                            )
                        )
                    }
                }
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}
