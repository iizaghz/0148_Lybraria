package com.izaya.lybraria.uicontroller.view

import android.content.res.Resources
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.izaya.lybraria.R
import com.izaya.lybraria.modeldata.DataDenda
import com.izaya.lybraria.modeldata.DataPeminjaman
import com.izaya.lybraria.modeldata.DataRingkasanDasbor
import com.izaya.lybraria.modeldata.UiText
import com.izaya.lybraria.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Content<T>(val data: T) : UiState<T>()
    data class Empty(val pesan: UiText) : UiState<Nothing>()
    data class Error(val pesan: UiText) : UiState<Nothing>()
}

@Composable
fun LoadingStateView(message: String = stringResource(R.string.loading)) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_large)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LybrariaPullToRefreshBox(
    isLoading: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    var userTriggeredRefresh by remember { mutableStateOf(false) }

    LaunchedEffect(isLoading) {
        if (!isLoading) {
            userTriggeredRefresh = false
        }
    }

    PullToRefreshBox(
        isRefreshing = userTriggeredRefresh && isLoading,
        onRefresh = {
            userTriggeredRefresh = true
            onRefresh()
        },
        modifier = modifier,
        content = content
    )
}

@Composable
fun EmptyStateView(
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_large)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Outlined.Inbox,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
                OutlinedButton(onClick = onAction) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun ErrorStateView(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_large)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
            Button(onClick = onRetry) {
                Text(stringResource(R.string.retry))
            }
        }
    }
}

@Composable
fun SearchBarField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = stringResource(R.string.search)) },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.clear))
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp)
    )
}

@Composable
fun StatusBadge(
    statusCode: String,
    modifier: Modifier = Modifier
) {
    val upper = statusCode.uppercase(Locale.ROOT)
    val (bg, fg) = when (upper) {
        "AKTIF", "DIKEMBALIKAN", "LUNAS", "TERSEDIA" -> StatusGreenBg to StatusGreenText
        "DIAJUKAN", "BELUM_LUNAS" -> StatusAmberBg to StatusAmberText
        "TERLAMBAT", "DITOLAK", "NONAKTIF", "HABIS" -> StatusRedBg to StatusRedText
        "DIPINJAM" -> StatusBlueBg to StatusBlueText
        else -> StatusGrayBg to StatusGrayText
    }
    val label = when (upper) {
        "AKTIF" -> stringResource(R.string.status_aktif)
        "NONAKTIF" -> stringResource(R.string.status_nonaktif)
        "TERSEDIA" -> stringResource(R.string.status_tersedia)
        "HABIS" -> stringResource(R.string.status_habis)
        "DIAJUKAN" -> stringResource(R.string.status_diajukan)
        "DIPINJAM" -> stringResource(R.string.status_dipinjam)
        "TERLAMBAT" -> stringResource(R.string.status_terlambat)
        "DIKEMBALIKAN" -> stringResource(R.string.status_dikembalikan)
        "DITOLAK" -> stringResource(R.string.status_ditolak)
        "DIBATALKAN" -> stringResource(R.string.status_dibatalkan)
        "BELUM_LUNAS" -> stringResource(R.string.status_belum_lunas)
        "LUNAS" -> stringResource(R.string.status_lunas)
        else -> statusCode.replace("_", " ")
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun DialogKonfirmasi(
    title: String,
    message: String,
    confirmText: String = stringResource(R.string.confirm),
    dismissText: String = stringResource(R.string.cancel),
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = if (isDestructive) {
                    ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                } else {
                    ButtonDefaults.buttonColors()
                }
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(dismissText)
            }
        }
    )
}

@Composable
fun LybrariaFormDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = true
        )
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 620.dp)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    })
                }
        ) {
            Column(
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(14.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                    content = content
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissButton != null) {
                        dismissButton()
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_small)))
                    }
                    confirmButton()
                }
            }
        }
    }
}

@Composable
fun LybrariaNoteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    maxLength: Int = 250,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(InputFilter.multiLineText(it, maxLength)) },
        label = { Text(label) },
        enabled = enabled,
        maxLines = 3,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(
            onDone = {
                focusManager.clearFocus()
                keyboardController?.hide()
            }
        ),
        modifier = modifier.fillMaxWidth()
    )
}

fun formatRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}

fun formatFileSize(bytes: Long): String {
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> String.format(Locale.ROOT, "%.1f KB", bytes / 1024.0)
        else -> String.format(Locale.ROOT, "%.2f MB", bytes / (1024.0 * 1024.0))
    }
}

fun formatDateTime(millis: Long): String {
    return SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID")).format(Date(millis))
}

object InputFilter {
    private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
    private val DISPLAY_DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
    const val MAX_FINE_AMOUNT: Double = 99_999_999.99

    /** Hanya huruf (termasuk huruf beraksen) dan spasi — tanpa angka dan tanpa simbol. */
    fun lettersAndSpacesOnly(value: String, maxLength: Int = 150): String =
        value.filter { it.isLetter() || it == ' ' }.take(maxLength)

    /** Nama penulis: huruf, spasi, titik (inisial seperti Robert C. Martin), dan koma (multi-penulis). */
    fun authorNameOnly(value: String, maxLength: Int = 150): String =
        value.filter { it.isLetter() || it == ' ' || it == '.' || it == ',' }.take(maxLength)

    /** Nama kategori: huruf, spasi, '&', dan '-' (contoh: Sains & Matematika). */
    fun categoryNameOnly(value: String, maxLength: Int = 100): String =
        value.filter { it.isLetter() || it == ' ' || it == '&' || it == '-' }.take(maxLength)

    /** Nama penerbit: huruf, angka, spasi, '.', ',', '&', apostrof, dan '-'. */
    fun publisherNameOnly(value: String, maxLength: Int = 150): String =
        value.filter {
            it.isLetterOrDigit() || it == ' ' || it == '.' || it == ',' || it == '&' || it == '\'' || it == '-'
        }.take(maxLength)

    /** Hanya angka 0-9. */
    fun digitsOnly(value: String, maxLength: Int = 20): String =
        value.filter { it.isDigit() }.take(maxLength)

    /** Kode buku: huruf kapital/angka, '-', dan '_' (contoh: BK-TI-001). */
    fun bookCodeOnly(value: String, maxLength: Int = 30): String =
        value.uppercase(Locale.ROOT)
            .filter { it.isLetterOrDigit() || it == '-' || it == '_' }
            .take(maxLength)

    /** Prefix singkat kategori untuk kode buku (contoh: "Teknologi Informasi" -> "TI"). */
    fun categoryPrefix(categoryName: String?): String {
        val stopWords = setOf("dan", "and", "of", "di", "ke", "dari", "yang")
        val words = categoryName
            .orEmpty()
            .split(Regex("[^A-Za-z]+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() && it.lowercase(Locale.ROOT) !in stopWords }
        return when {
            words.size >= 2 -> words.take(3).joinToString("") { it.first().uppercaseChar().toString() }
            words.size == 1 -> words.first().take(2).uppercase(Locale.ROOT).ifEmpty { "UM" }
            else -> "UM"
        }
    }

    /** Menghasilkan kode buku otomatis berikutnya dalam format BK-<KODE_KATEGORI>-<NNN>. */
    fun generateNextBookCode(categoryName: String?, existingCodes: Collection<String>): String {
        val prefix = "BK-${categoryPrefix(categoryName)}-"
        val maxNumber = existingCodes.mapNotNull { raw ->
            val upper = raw.trim().uppercase(Locale.ROOT)
            if (upper.startsWith(prefix)) upper.removePrefix(prefix).toIntOrNull() else null
        }.maxOrNull() ?: 0
        return String.format(Locale.ROOT, "%s%03d", prefix, maxNumber + 1)
    }

    /** ISBN: angka, '-', dan huruf X (untuk ISBN-10). */
    fun isbnOnly(value: String, maxLength: Int = 20): String =
        value.uppercase(Locale.ROOT)
            .filter { it.isDigit() || it == '-' || it == 'X' }
            .take(maxLength)

    /** Lokasi rak: huruf, angka, spasi, '-', '.', '/'. */
    fun rackLocationOnly(value: String, maxLength: Int = 50): String =
        value.filter {
            it.isLetterOrDigit() || it == ' ' || it == '-' || it == '.' || it == '/'
        }.take(maxLength)

    /** Teks satu baris aman tanpa karakter kontrol/baris baru. */
    fun singleLineText(value: String, maxLength: Int = 200): String =
        value.filter { !it.isISOControl() }.take(maxLength)

    /** Teks multi-baris aman dengan batas panjang. */
    fun multiLineText(value: String, maxLength: Int = 500): String =
        value.filter { !it.isISOControl() || it == '\n' }.take(maxLength)

    /** Tanpa spasi (untuk email, identifier, atau URL). */
    fun noWhitespace(value: String, maxLength: Int = 150): String =
        value.filter { !it.isWhitespace() && !it.isISOControl() }.take(maxLength)

    fun normalizeSpaces(value: String): String =
        value.trim().replace(Regex("\\s+"), " ")

    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())

    fun isValidHttpUrl(url: String): Boolean {
        val trimmed = url.trim()
        return (trimmed.startsWith("http://") || trimmed.startsWith("https://")) &&
            trimmed.length > 10 &&
            trimmed.none { it.isWhitespace() }
    }

    fun isPureLettersAndSpaces(value: String): Boolean {
        val normalized = normalizeSpaces(value)
        return normalized.isNotEmpty() && normalized.all { it.isLetter() || it == ' ' }
    }

    fun todayIsoDate(): String = LocalDate.now().toString()

    fun addDaysIsoDate(baseIso: String, days: Long): String {
        val parsed = runCatching { LocalDate.parse(baseIso) }.getOrElse { LocalDate.now() }
        return parsed.plusDays(days).toString()
    }

    fun formatIsoDateDisplay(isoDate: String): String {
        val parsed = runCatching { LocalDate.parse(isoDate) }.getOrNull() ?: return isoDate
        return "${parsed.format(DISPLAY_DATE_FMT)} ($isoDate)"
    }

    fun isoDateToUtcMillis(isoDate: String): Long? = runCatching {
        LocalDate.parse(isoDate).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }.getOrNull()

    fun utcMillisToIsoDate(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LybrariaDatePickerField(
    label: String,
    selectedIsoDate: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    minIsoDate: String? = null,
    enabled: Boolean = true
) {
    var showPicker by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = InputFilter.formatIsoDateDisplay(selectedIsoDate),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            trailingIcon = {
                IconButton(
                    onClick = { if (enabled) showPicker = true },
                    enabled = enabled
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = stringResource(R.string.select_date_desc)
                    )
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { showPicker = true }
            )
        }
    }

    if (showPicker) {
        val minMillis = minIsoDate?.let { InputFilter.isoDateToUtcMillis(it) }
        val minYear = minIsoDate?.let { runCatching { LocalDate.parse(it).year }.getOrNull() }
        val initialMillis = InputFilter.isoDateToUtcMillis(selectedIsoDate)
            ?: InputFilter.isoDateToUtcMillis(InputFilter.todayIsoDate())
        val safeInitialMillis = if (minMillis != null && initialMillis != null && initialMillis < minMillis) {
            minMillis
        } else {
            initialMillis
        }
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = safeInitialMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return minMillis == null || utcTimeMillis >= minMillis
                }

                override fun isSelectableYear(year: Int): Boolean {
                    return minYear == null || year >= minYear
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                Button(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            if (minMillis == null || millis >= minMillis) {
                                onDateSelected(InputFilter.utcMillisToIsoDate(millis))
                            }
                        }
                        showPicker = false
                    }
                ) {
                    Text(stringResource(R.string.btn_choose_date))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
fun <T> SearchablePickerField(
    label: String,
    selectedText: String,
    placeholder: String,
    dialogTitle: String,
    searchPlaceholder: String,
    items: List<T>,
    selectedKey: Any?,
    itemKey: (T) -> Any,
    itemTitle: (T) -> String,
    itemSubtitle: (T) -> String,
    matchesQuery: (T, String) -> Boolean,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var showDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            trailingIcon = {
                IconButton(
                    onClick = { if (enabled) showDialog = true },
                    enabled = enabled
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ArrowDropDown,
                        contentDescription = dialogTitle
                    )
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { showDialog = true }
            )
        }
    }

    if (showDialog) {
        var query by remember { mutableStateOf("") }
        val filtered = remember(items, query) {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) items else items.filter { matchesQuery(it, trimmed) }
        }

        Dialog(
            onDismissRequest = { showDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .heightIn(max = 540.dp)
            ) {
                Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))) {
                    Text(
                        text = dialogTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SearchBarField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = searchPlaceholder
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.empty_search_picker),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .heightIn(max = 320.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(filtered, key = { itemKey(it) }) { item ->
                                val isSelected = selectedKey != null && itemKey(item) == selectedKey
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onItemSelected(item)
                                            showDialog = false
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = itemTitle(item),
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = itemSubtitle(item),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showDialog = false }) {
                            Text(stringResource(R.string.close))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuantityStepperField(
    value: Int,
    minValue: Int = 1,
    maxValue: Int,
    label: String,
    enabled: Boolean = true,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeMax = maxValue.coerceAtLeast(minValue)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        FilledTonalIconButton(
            onClick = { onValueChange((value - 1).coerceAtLeast(minValue)) },
            enabled = enabled && value > minValue
        ) {
            Icon(Icons.Outlined.Remove, contentDescription = stringResource(R.string.btn_decrease_qty))
        }
        OutlinedTextField(
            value = value.toString(),
            onValueChange = { raw ->
                val digits = InputFilter.digitsOnly(raw, 4)
                val parsed = digits.toIntOrNull()
                if (parsed != null) {
                    onValueChange(parsed.coerceIn(minValue, safeMax))
                }
            },
            label = { Text(label) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            enabled = enabled,
            modifier = Modifier.weight(1f)
        )
        FilledTonalIconButton(
            onClick = { onValueChange((value + 1).coerceAtMost(safeMax)) },
            enabled = enabled && value < safeMax
        ) {
            Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.btn_increase_qty))
        }
    }
}

@Composable
fun StockStepperField(
    value: String,
    onValueChange: (String) -> Unit,
    minValue: Int = 0,
    maxValue: Int = 99_999,
    label: String,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val safeMin = minValue.coerceAtLeast(0)
    val safeMax = maxValue.coerceAtLeast(safeMin)
    val currentInt = value.toIntOrNull()
    val canDecrease = enabled && currentInt != null && currentInt > safeMin
    val canIncrease = enabled && (currentInt == null || currentInt < safeMax)
    val outlineColor = MaterialTheme.colorScheme.outline
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    val shape = RoundedCornerShape(8.dp)

    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(shape)
                .border(1.dp, outlineColor, shape),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .fillMaxHeight()
                    .clickable(enabled = canDecrease) {
                        val next = ((currentInt ?: safeMin) - 1).coerceAtLeast(safeMin)
                        onValueChange(next.toString())
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Remove,
                    contentDescription = stringResource(R.string.btn_decrease_qty),
                    modifier = Modifier.size(18.dp),
                    tint = if (canDecrease) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    }
                )
            }

            VerticalDivider(modifier = Modifier.fillMaxHeight(), color = dividerColor)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = { raw -> onValueChange(InputFilter.digitsOnly(raw, 5)) },
                    enabled = enabled,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                )
            }

            VerticalDivider(modifier = Modifier.fillMaxHeight(), color = dividerColor)

            Box(
                modifier = Modifier
                    .width(40.dp)
                    .fillMaxHeight()
                    .clickable(enabled = canIncrease) {
                        val next = ((currentInt ?: (safeMin - 1)) + 1).coerceIn(safeMin, safeMax)
                        onValueChange(next.toString())
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = stringResource(R.string.btn_increase_qty),
                    modifier = Modifier.size(18.dp),
                    tint = if (canIncrease) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    }
                )
            }
        }
    }
}

data class LokasiRakOption(
    val kode: String,
    val keterangan: String
)

object KatalogAkademik {
    private val prodiArrayResIds = intArrayOf(
        R.array.prodi_fsip,
        R.array.prodi_feb,
        R.array.prodi_fisipol,
        R.array.prodi_fh,
        R.array.prodi_fkik,
        R.array.prodi_fkg,
        R.array.prodi_fp,
        R.array.prodi_ft,
        R.array.prodi_fph,
        R.array.prodi_vokasi
    )

    fun daftarLokasiRak(resources: Resources, currentCode: String? = null): List<LokasiRakOption> {
        val base = resources.getStringArray(R.array.daftar_lokasi_rak).mapNotNull { entry ->
            val parts = entry.split("|", limit = 2)
            val kode = parts.getOrNull(0)?.trim().orEmpty()
            val ket = parts.getOrNull(1)?.trim().orEmpty()
            if (kode.isNotEmpty()) LokasiRakOption(kode, ket) else null
        }
        val cleanCurrent = currentCode?.trim().orEmpty()
        return if (cleanCurrent.isNotEmpty() && base.none { it.kode.equals(cleanCurrent, ignoreCase = true) }) {
            listOf(LokasiRakOption(cleanCurrent, resources.getString(R.string.rack_custom_subtitle))) + base
        } else {
            base
        }
    }

    fun daftarFakultas(resources: Resources): List<String> =
        resources.getStringArray(R.array.daftar_fakultas).toList()

    fun daftarProdiUntukFakultas(resources: Resources, fakultas: String): List<String> {
        val idx = daftarFakultas(resources).indexOfFirst { it.equals(fakultas, ignoreCase = true) }
        if (idx !in prodiArrayResIds.indices) return emptyList()
        return resources.getStringArray(prodiArrayResIds[idx]).toList()
    }

    fun cariFakultasDariProdi(resources: Resources, prodi: String?): String? {
        val target = prodi?.trim().takeIf { !it.isNullOrEmpty() } ?: return null
        val fakultasList = daftarFakultas(resources)
        fakultasList.forEachIndexed { idx, namaFakultas ->
            val prodis = resources.getStringArray(prodiArrayResIds[idx])
            if (prodis.any { it.equals(target, ignoreCase = true) }) {
                return namaFakultas
            }
        }
        return null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FakultasProdiDropdowns(
    selectedFakultas: String,
    selectedProdi: String,
    onFakultasSelected: (fakultas: String, autoSelectedProdi: String) -> Unit,
    onProdiSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val resources = LocalContext.current.resources
    val daftarFakultas = remember(resources) { KatalogAkademik.daftarFakultas(resources) }
    val daftarProdi = remember(resources, selectedFakultas) {
        KatalogAkademik.daftarProdiUntukFakultas(resources, selectedFakultas)
    }

    var fakultasExpanded by remember { mutableStateOf(false) }
    var prodiExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        ExposedDropdownMenuBox(
            expanded = fakultasExpanded && enabled,
            onExpandedChange = { if (enabled) fakultasExpanded = !fakultasExpanded }
        ) {
            OutlinedTextField(
                value = selectedFakultas,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                label = { Text(stringResource(R.string.label_faculty)) },
                placeholder = { Text(stringResource(R.string.placeholder_choose_faculty)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fakultasExpanded) },
                singleLine = true,
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = fakultasExpanded && enabled,
                onDismissRequest = { fakultasExpanded = false }
            ) {
                daftarFakultas.forEach { fakultas ->
                    DropdownMenuItem(
                        text = { Text(fakultas) },
                        onClick = {
                            val prodis = KatalogAkademik.daftarProdiUntukFakultas(resources, fakultas)
                            val nextProdi = if (prodis.size == 1) prodis.first() else ""
                            onFakultasSelected(fakultas, nextProdi)
                            fakultasExpanded = false
                        }
                    )
                }
            }
        }

        val prodiEnabled = enabled && daftarProdi.isNotEmpty()
        ExposedDropdownMenuBox(
            expanded = prodiExpanded && prodiEnabled,
            onExpandedChange = { if (prodiEnabled) prodiExpanded = !prodiExpanded }
        ) {
            OutlinedTextField(
                value = selectedProdi,
                onValueChange = {},
                readOnly = true,
                enabled = prodiEnabled,
                label = { Text(stringResource(R.string.label_study_program)) },
                placeholder = {
                    Text(
                        stringResource(
                            if (selectedFakultas.isBlank()) R.string.placeholder_choose_faculty_first
                            else R.string.placeholder_choose_prodi
                        )
                    )
                },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = prodiExpanded && prodiEnabled) },
                singleLine = true,
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = prodiExpanded && prodiEnabled,
                onDismissRequest = { prodiExpanded = false }
            ) {
                daftarProdi.forEach { prodi ->
                    DropdownMenuItem(
                        text = { Text(prodi) },
                        onClick = {
                            onProdiSelected(prodi)
                            prodiExpanded = false
                        }
                    )
                }
            }
        }
    }
}

object FormatArsip {
    fun formatBuktiPeminjamanTxt(loan: DataPeminjaman): String = buildString {
        appendLine("==========================================")
        appendLine("         BUKTI TRANSAKSI LYBRARIA         ")
        appendLine("==========================================")
        appendLine("Kode Peminjaman : ${loan.kodePeminjaman}")
        appendLine("Status          : ${loan.statusPeminjaman}")
        appendLine("Anggota         : ${loan.anggotaNama} (${loan.anggotaNim ?: "-"})")
        appendLine("Judul Buku      : ${loan.bukuJudul}")
        appendLine("Kode Buku       : ${loan.bukuKode}")
        appendLine("Jumlah          : ${loan.jumlah} eksemplar")
        appendLine("Tgl Pengajuan   : ${loan.tanggalPengajuan}")
        appendLine("Tgl Pinjam      : ${loan.tanggalPinjam ?: "-"}")
        appendLine("Jatuh Tempo     : ${loan.tanggalJatuhTempo ?: "-"}")
        appendLine("Tgl Kembali     : ${loan.tanggalKembali ?: "-"}")
        if (loan.idDenda != null) {
            appendLine("------------------------------------------")
            appendLine("Keterlambatan   : ${loan.hariTerlambat ?: 0} hari")
            appendLine("Total Denda     : ${formatRupiah(loan.totalDenda ?: 0.0)}")
            appendLine("Status Denda    : ${loan.statusDenda ?: "-"}")
        }
        if (!loan.catatan.isNullOrBlank()) {
            appendLine("Catatan         : ${loan.catatan}")
        }
        appendLine("==========================================")
    }

    fun formatLaporanPeminjamanTxt(loans: List<DataPeminjaman>): String = buildString {
        appendLine("LAPORAN RIWAYAT PEMINJAMAN LYBRARIA")
        appendLine("Total Transaksi: ${loans.size}")
        appendLine("------------------------------------------")
        loans.forEachIndexed { idx, l ->
            appendLine("${idx + 1}. [${l.kodePeminjaman}] ${l.bukuJudul}")
            appendLine("   Anggota: ${l.anggotaNama} (${l.anggotaNim ?: "-"}) | Jumlah: ${l.jumlah}")
            appendLine("   Status: ${l.statusPeminjaman} | Jatuh Tempo: ${l.tanggalJatuhTempo ?: "-"}")
        }
    }

    fun formatLaporanDendaTxt(fines: List<DataDenda>): String = buildString {
        appendLine("LAPORAN DENDA KETERLAMBATAN LYBRARIA")
        appendLine("Total Catatan: ${fines.size}")
        appendLine("------------------------------------------")
        fines.forEachIndexed { idx, f ->
            appendLine("${idx + 1}. [${f.kodePeminjaman}] ${f.bukuJudul}")
            appendLine("   Anggota: ${f.anggotaNama} (${f.anggotaNim ?: "-"})")
            appendLine("   Terlambat: ${f.hariTerlambat} hari | Total: ${formatRupiah(f.totalDenda)} | Status: ${f.statusDenda}")
            if (!f.tanggalBayar.isNullOrBlank()) {
                appendLine("   Tgl Bayar Tunai: ${f.tanggalBayar}")
            }
        }
    }

    fun formatDasborTxt(summary: DataRingkasanDasbor): String = buildString {
        appendLine("RINGKASAN STATISTIK PERPUSTAKAAN LYBRARIA")
        appendLine("==========================================")
        appendLine("Total Buku Aktif          : ${summary.totalBukuAktif}")
        appendLine("Total Eksemplar Tersedia  : ${summary.totalEksemplarTersedia}")
        appendLine("Total Kategori            : ${summary.totalKategori}")
        appendLine("Anggota Aktif             : ${summary.totalAnggotaAktif}")
        appendLine("Anggota Nonaktif          : ${summary.totalAnggotaNonaktif}")
        appendLine("Pengajuan Menunggu        : ${summary.peminjamanDiajukan}")
        appendLine("Sedang Dipinjam           : ${summary.peminjamanDipinjam}")
        appendLine("Terlambat                 : ${summary.peminjamanTerlambat}")
        appendLine("Denda Belum Lunas         : ${summary.dendaBelumLunasCount} (${formatRupiah(summary.dendaBelumLunasNominal)})")
    }
}
