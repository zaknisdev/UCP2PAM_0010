package com.example.ternakku.ui.hewan.form

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.components.TernakTextField
import com.example.ternakku.util.capitalizeFirst
import com.example.ternakku.util.formatTanggal
import com.example.ternakku.util.toUtcMillis
import com.example.ternakku.util.utcMillisToLocalDate
import java.time.LocalDate

// Form hewan yang STATELESS: tidak menyimpan data sendiri.
// Isi diterima lewat `state`, setiap perubahan dikirim lewat callback ke ViewModel.
// Dipakai di layar tambah dan (nanti) edit; tombol simpan ada di masing-masing screen.
@Composable
fun HewanForm(
    state: HewanFormState,
    onNamaChange: (String) -> Unit,
    onJenisChange: (String) -> Unit,
    onHargaChange: (String) -> Unit,
    onTanggalLahirChange: (LocalDate?) -> Unit,
    onStatusChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        TernakTextField(
            value = state.nama,
            onValueChange = onNamaChange,
            label = "Nama Hewan",
            errorMessage = state.namaError,
            enabled = enabled,
        )
        TernakTextField(
            value = state.jenis,
            onValueChange = onJenisChange,
            label = "Jenis (sapi, kambing, ...)",
            errorMessage = state.jenisError,
            enabled = enabled,
        )
        TernakTextField(
            value = state.harga,
            onValueChange = onHargaChange,
            label = "Harga (Rp)",
            errorMessage = state.hargaError,
            enabled = enabled,
            keyboardType = KeyboardType.Number,
        )
        TanggalLahirField(
            tanggal = state.tanggalLahir,
            onTanggalChange = onTanggalLahirChange,
            errorMessage = state.tanggalLahirError,
            enabled = enabled,
        )
        StatusDropdown(
            status = state.status,
            onStatusChange = onStatusChange,
            enabled = enabled,
        )
    }
}

// Field tanggal lahir: ketuk untuk membuka DatePicker, "Hapus" untuk mengosongkan.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TanggalLahirField(
    tanggal: LocalDate?,
    onTanggalChange: (LocalDate?) -> Unit,
    errorMessage: String?,
    enabled: Boolean,
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }

    // TextField readOnly tidak bisa diberi onClick biasa, jadi ketukan dideteksi
    // lewat interactionSource: saat jari diangkat (Release) -> buka DatePicker.
    val interactionSource = remember { MutableInteractionSource() }
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) showPicker = true
        }
    }

    OutlinedTextField(
        value = tanggal?.let { formatTanggal(it) } ?: "",
        onValueChange = {},
        readOnly = true,
        enabled = enabled,
        label = { Text("Tanggal Lahir (opsional)") },
        placeholder = { Text("Ketuk untuk memilih") },
        singleLine = true,
        isError = errorMessage != null,
        supportingText = errorMessage?.let { { Text(it) } },
        trailingIcon = if (tanggal != null && enabled) {
            { TextButton(onClick = { onTanggalChange(null) }) { Text("Hapus") } }
        } else {
            null
        },
        interactionSource = interactionSource,
        modifier = Modifier.fillMaxWidth(),
    )

    if (showPicker) {
        // Batas akhir = hari ini (dalam milidetik UTC, sama seperti DatePicker).
        val hariIniMillis = LocalDate.now().toUtcMillis()
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = tanggal?.toUtcMillis(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= hariIniMillis
                override fun isSelectableYear(year: Int) = year <= LocalDate.now().year
            },
        )

        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onTanggalChange(utcMillisToLocalDate(millis))
                        }
                        showPicker = false
                    },
                    enabled = pickerState.selectedDateMillis != null,
                ) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Batal") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

// Dropdown status: hanya bisa memilih "tersedia" atau "terjual".
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatusDropdown(
    status: String,
    onStatusChange: (String) -> Unit,
    enabled: Boolean,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = it },
    ) {
        OutlinedTextField(
            value = status.capitalizeFirst(),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text("Status") },
            singleLine = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            STATUS_HEWAN.forEach { pilihan ->
                DropdownMenuItem(
                    text = { Text(pilihan.capitalizeFirst()) },
                    onClick = {
                        onStatusChange(pilihan)
                        expanded = false
                    },
                )
            }
        }
    }
}
