package com.izaya.lybraria.uicontroller.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.izaya.lybraria.R
import com.izaya.lybraria.modeldata.BukuRequest
import com.izaya.lybraria.modeldata.DataBuku
import com.izaya.lybraria.modeldata.DataKategori
import com.izaya.lybraria.uicontroller.viewmodel.BukuViewModel
import com.izaya.lybraria.uicontroller.viewmodel.PenyediaViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanBuku(
    isAdmin: Boolean,
    showTopBar: Boolean = true,
    viewModel: BukuViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val booksState by viewModel.booksState.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val allBookCodes by viewModel.allBookCodes.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()
    val feedbackText = feedback?.asString()

    val snackbarHostState = remember { SnackbarHostState() }
    var selectedBookForDetail by remember { mutableStateOf<DataBuku?>(null) }
    var bookToEdit by remember { mutableStateOf<DataBuku?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var bookToDelete by remember { mutableStateOf<DataBuku?>(null) }

    LaunchedEffect(Unit) {
        viewModel.refreshAll()
    }

    LaunchedEffect(feedbackText) {
        feedbackText?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                onValueChange = viewModel::onSearchChange,
                placeholder = stringResource(R.string.search_books_placeholder)
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            val totalRegisteredBooks = categories.sumOf { it.jumlahBuku }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { viewModel.onCategorySelected(null) },
                        label = {
                            Text(
                                stringResource(
                                    R.string.filter_with_count,
                                    stringResource(R.string.all),
                                    totalRegisteredBooks
                                )
                            )
                        }
                    )
                }
                items(categories, key = { it.idKategori }) { cat ->
                    FilterChip(
                        selected = selectedCategoryId == cat.idKategori,
                        onClick = { viewModel.onCategorySelected(cat.idKategori) },
                        label = {
                            Text(
                                stringResource(
                                    R.string.filter_with_count,
                                    cat.namaKategori,
                                    cat.jumlahBuku
                                )
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            LybrariaPullToRefreshBox(
                isLoading = booksState is UiState.Loading,
                onRefresh = viewModel::refreshAll,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (val state = booksState) {
                    is UiState.Loading -> LoadingStateView(stringResource(R.string.loading_books))
                    is UiState.Empty -> EmptyStateView(message = state.pesan.asString())
                    is UiState.Error -> ErrorStateView(state.pesan.asString(), viewModel::refreshAll)
                    is UiState.Content -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 84.dp)
                        ) {
                            items(state.data, key = { it.idBuku }) { book ->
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
        }
    }

    selectedBookForDetail?.let { book ->
        DialogDetailBuku(
            book = book,
            isAdmin = isAdmin,
            isSubmitting = isSubmitting,
            onDismiss = { selectedBookForDetail = null },
            onRequestLoan = { jumlah, catatan ->
                viewModel.requestLoan(book.idBuku, jumlah, catatan) {
                    selectedBookForDetail = null
                }
            }
        )
    }

    if (showCreateDialog || bookToEdit != null) {
        DialogFormBuku(
            existingBook = bookToEdit,
            categories = categories,
            existingBookCodes = allBookCodes,
            isSubmitting = isSubmitting,
            onDismiss = {
                showCreateDialog = false
                bookToEdit = null
            },
            onSubmit = { req ->
                val editing = bookToEdit
                if (editing == null) {
                    viewModel.createBook(req) { showCreateDialog = false }
                } else {
                    viewModel.updateBook(editing.idBuku, req) { bookToEdit = null }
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
                viewModel.deleteBook(book.idBuku)
                bookToDelete = null
            },
            onDismiss = { bookToDelete = null }
        )
    }
}

@Composable
private fun KartuBuku(
    book: DataBuku,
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
    book: DataBuku,
    isAdmin: Boolean,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onRequestLoan: (Int, String?) -> Unit
) {
    val dash = stringResource(R.string.dash)
    var jumlah by remember(book.idBuku) { mutableIntStateOf(1) }
    var catatan by remember { mutableStateOf("") }
    var localErrorRes by remember { mutableStateOf<Int?>(null) }

    LybrariaFormDialog(
        title = book.judul,
        onDismiss = onDismiss,
        confirmButton = {
            if (!isAdmin) {
                Button(
                    enabled = book.stokTersedia > 0 && !isSubmitting,
                    onClick = {
                        when {
                            jumlah < 1 -> localErrorRes = R.string.err_qty_min
                            jumlah > book.stokTersedia -> localErrorRes = R.string.err_qty_exceeds_stock
                            else -> onRequestLoan(jumlah, catatan.trim().ifEmpty { null })
                        }
                    }
                ) {
                    Text(stringResource(if (isSubmitting) R.string.sending else R.string.btn_request_loan))
                }
            } else {
                Button(onClick = onDismiss) { Text(stringResource(R.string.close)) }
            }
        },
        dismissButton = if (!isAdmin) {
            { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } }
        } else {
            null
        }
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
            QuantityStepperField(
                value = jumlah,
                minValue = 1,
                maxValue = book.stokTersedia.coerceAtLeast(1),
                label = stringResource(R.string.label_loan_qty),
                enabled = book.stokTersedia > 0 && !isSubmitting,
                onValueChange = {
                    jumlah = it
                    localErrorRes = null
                }
            )
            LybrariaNoteTextField(
                value = catatan,
                onValueChange = { catatan = it },
                label = stringResource(R.string.label_note_optional),
                maxLength = 250,
                enabled = book.stokTersedia > 0 && !isSubmitting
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogFormBuku(
    existingBook: DataBuku?,
    categories: List<DataKategori>,
    existingBookCodes: List<String>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (BukuRequest) -> Unit
) {
    val context = LocalContext.current
    val rackOptions = remember(existingBook?.lokasiRak) {
        KatalogAkademik.daftarLokasiRak(context.resources, existingBook?.lokasiRak)
    }
    val maxValidYear = LocalDate.now().year
    val borrowedCopies = existingBook?.let { (it.stokTotal - it.stokTersedia).coerceAtLeast(0) } ?: 0
    var selectedCatId by remember(existingBook, categories) {
        mutableStateOf(existingBook?.idKategori ?: categories.firstOrNull()?.idKategori ?: 0)
    }
    var isKodeAutoGenerated by remember(existingBook) { mutableStateOf(existingBook == null) }
    var kodeBuku by remember(existingBook) {
        val initialCode = existingBook?.kodeBuku ?: categories.firstOrNull()?.namaKategori?.let {
            InputFilter.generateNextBookCode(it, existingBookCodes)
        }.orEmpty()
        mutableStateOf(initialCode)
    }
    var isbn by remember { mutableStateOf(existingBook?.isbn ?: "") }
    var judul by remember { mutableStateOf(existingBook?.judul ?: "") }
    var penulis by remember { mutableStateOf(existingBook?.penulis ?: "") }
    var penerbit by remember { mutableStateOf(existingBook?.penerbit ?: "") }
    var tahunTerbit by remember { mutableStateOf(existingBook?.tahunTerbit?.toString() ?: LocalDate.now().year.toString()) }
    var stokTotal by remember { mutableStateOf(existingBook?.stokTotal?.toString() ?: "1") }
    var lokasiRak by remember { mutableStateOf(existingBook?.lokasiRak ?: "") }
    var deskripsi by remember { mutableStateOf(existingBook?.deskripsi ?: "") }
    var catMenuExpanded by remember { mutableStateOf(false) }
    var errorRes by remember { mutableStateOf<Int?>(null) }

    val selectedCatName = categories.firstOrNull { it.idKategori == selectedCatId }?.namaKategori
        ?: stringResource(R.string.placeholder_choose_category)

    LaunchedEffect(selectedCatId, categories, existingBookCodes, isKodeAutoGenerated) {
        if (existingBook == null && isKodeAutoGenerated) {
            val catName = categories.firstOrNull { it.idKategori == selectedCatId }?.namaKategori
            if (catName != null) {
                kodeBuku = InputFilter.generateNextBookCode(catName, existingBookCodes)
            }
        }
    }

    val parsedYear = tahunTerbit.toIntOrNull()
    val isYearOutOfRange = tahunTerbit.length == 4 && (parsedYear == null || parsedYear !in 1900..maxValidYear)
    val isRequiredFilled = kodeBuku.isNotBlank() &&
        judul.isNotBlank() &&
        penulis.isNotBlank() &&
        penerbit.isNotBlank() &&
        selectedCatId > 0 &&
        tahunTerbit.length == 4 &&
        !isYearOutOfRange &&
        stokTotal.isNotBlank()
    val hasChanges = existingBook == null ||
        kodeBuku.trim() != existingBook.kodeBuku ||
        isbn.trim() != (existingBook.isbn ?: "") ||
        InputFilter.normalizeSpaces(judul) != existingBook.judul ||
        InputFilter.normalizeSpaces(penulis) != existingBook.penulis ||
        InputFilter.normalizeSpaces(penerbit) != existingBook.penerbit ||
        selectedCatId != existingBook.idKategori ||
        tahunTerbit.trim() != existingBook.tahunTerbit.toString() ||
        stokTotal.trim() != existingBook.stokTotal.toString() ||
        lokasiRak.trim() != (existingBook.lokasiRak ?: "") ||
        deskripsi.trim() != (existingBook.deskripsi ?: "")

    LybrariaFormDialog(
        title = stringResource(if (existingBook == null) R.string.dialog_add_book else R.string.dialog_edit_book),
        onDismiss = onDismiss,
        confirmButton = {
            Button(
                enabled = !isSubmitting && isRequiredFilled && hasChanges,
                onClick = {
                    val tahun = tahunTerbit.toIntOrNull()
                    val stok = stokTotal.toIntOrNull()
                    val cleanKode = kodeBuku.trim()
                    val cleanJudul = InputFilter.normalizeSpaces(judul)
                    val cleanPenulis = InputFilter.normalizeSpaces(penulis)
                    val cleanPenerbit = InputFilter.normalizeSpaces(penerbit)
                    when {
                        cleanKode.isEmpty() || cleanJudul.isEmpty() || cleanPenulis.isEmpty() || cleanPenerbit.isEmpty() ->
                            errorRes = R.string.err_book_required_fields
                        selectedCatId <= 0 -> errorRes = R.string.err_category_required
                        tahun == null || tahun !in 1900..maxValidYear -> errorRes = R.string.err_year_range
                        stok == null || stok < 0 -> errorRes = R.string.err_stock_invalid
                        stok < borrowedCopies -> errorRes = R.string.err_stock_below_borrowed
                        else -> onSubmit(
                            BukuRequest(
                                idKategori = selectedCatId,
                                kodeBuku = cleanKode,
                                isbn = isbn.trim().ifEmpty { null },
                                judul = cleanJudul,
                                penulis = cleanPenulis,
                                penerbit = cleanPenerbit,
                                tahunTerbit = tahun,
                                stokTotal = stok,
                                lokasiRak = lokasiRak.trim().ifEmpty { null },
                                deskripsi = deskripsi.trim().ifEmpty { null }
                            )
                        )
                    }
                }
            ) {
                Text(stringResource(if (isSubmitting) R.string.saving else R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    ) {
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
                            if (existingBook == null && kodeBuku.isBlank()) {
                                isKodeAutoGenerated = true
                            }
                            catMenuExpanded = false
                        }
                    )
                }
            }
        }
        OutlinedTextField(
            value = kodeBuku,
            onValueChange = {
                kodeBuku = InputFilter.bookCodeOnly(it, 30)
                if (existingBook == null) {
                    isKodeAutoGenerated = false
                }
                errorRes = null
            },
            label = { Text(stringResource(R.string.label_book_code)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = isbn,
            onValueChange = { isbn = InputFilter.isbnOnly(it, 20) },
            label = { Text(stringResource(R.string.label_isbn)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = judul,
            onValueChange = { judul = InputFilter.singleLineText(it, 200); errorRes = null },
            label = { Text(stringResource(R.string.label_book_title)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = penulis,
            onValueChange = { penulis = InputFilter.authorNameOnly(it, 150); errorRes = null },
            label = { Text(stringResource(R.string.label_author)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = penerbit,
            onValueChange = { penerbit = InputFilter.publisherNameOnly(it, 150); errorRes = null },
            label = { Text(stringResource(R.string.label_publisher)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = tahunTerbit,
                onValueChange = { tahunTerbit = InputFilter.digitsOnly(it, 4); errorRes = null },
                label = { Text(stringResource(R.string.label_year)) },
                isError = isYearOutOfRange,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(0.95f)
            )
            StockStepperField(
                value = stokTotal,
                onValueChange = { stokTotal = it; errorRes = null },
                minValue = borrowedCopies.coerceAtLeast(0),
                maxValue = 99_999,
                label = stringResource(R.string.label_stock_total),
                enabled = !isSubmitting,
                modifier = Modifier.weight(1.25f)
            )
        }
        if (isYearOutOfRange) {
            Text(
                text = stringResource(R.string.err_year_range, 1900, maxValidYear),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
        SearchablePickerField(
            label = stringResource(R.string.label_rack),
            selectedText = lokasiRak,
            placeholder = stringResource(R.string.placeholder_choose_rack),
            dialogTitle = stringResource(R.string.dialog_pick_rack),
            searchPlaceholder = stringResource(R.string.search_pick_rack_placeholder),
            items = rackOptions,
            selectedKey = lokasiRak.ifBlank { null },
            itemKey = { it.kode },
            itemTitle = { it.kode },
            itemSubtitle = { it.keterangan },
            matchesQuery = { rack, query ->
                rack.kode.contains(query, ignoreCase = true) ||
                    rack.keterangan.contains(query, ignoreCase = true)
            },
            onItemSelected = { lokasiRak = it.kode },
            enabled = !isSubmitting
        )
        LybrariaNoteTextField(
            value = deskripsi,
            onValueChange = { deskripsi = it },
            label = stringResource(R.string.label_description),
            maxLength = 500
        )

        errorRes?.let { resId ->
            val errText = when (resId) {
                R.string.err_year_range -> stringResource(resId, 1900, maxValidYear)
                R.string.err_stock_below_borrowed -> stringResource(resId, borrowedCopies)
                else -> stringResource(resId)
            }
            Text(errText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}
