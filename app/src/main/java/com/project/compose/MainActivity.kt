package com.project.compose

import android.os.Bundle
import android.os.Process
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

// 1. Simulasi API dengan penghitung jumlah panggilan
object ProdiApi {
    var totalPanggilan: Int = 0
        private set

    fun loadProdi(): List<String> {
        totalPanggilan++
        Log.d("CEK_API", "api.loadProdi() DIPANGGIL ke-$totalPanggilan (PID: ${Process.myPid()})")
        return listOf(
            "Teknik Informatika",
            "Sistem Informasi",
            "Teknik Elektro",
            "Manajemen"
        )
    }
}

// 2. ViewModel + SavedStateHandle untuk menjaga state saat rotasi & process death
class FormulirViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    var nama by mutableStateOf(savedStateHandle.get<String>("nama") ?: "")
        private set

    var selectedProdi by mutableStateOf(savedStateHandle.get<String>("prodi") ?: "")
        private set

    var daftarProdi by mutableStateOf<List<String>>(emptyList())
        private set

    var jumlahPanggilanApi by mutableStateOf(0)
        private set

    // Bernilai true jika ViewModel dibuat ulang dengan data dari SavedStateHandle
    val pulihDariSavedState: Boolean =
        savedStateHandle.get<Boolean>("pernah_diisi") == true

    // Nomor proses sistem Android saat ini (berubah jika terjadi process death)
    val processId: Int = Process.myPid()

    // Dipanggil tepat 1 kali saat ViewModel dibuat (aman dari rekomposisi & rotasi)
    init {
        daftarProdi = ProdiApi.loadProdi()
        jumlahPanggilanApi = ProdiApi.totalPanggilan
    }

    fun onNamaChange(inputBaru: String) {
        nama = inputBaru
        savedStateHandle["nama"] = inputBaru
        savedStateHandle["pernah_diisi"] = true
    }

    fun onProdiChange(prodiBaru: String) {
        selectedProdi = prodiBaru
        savedStateHandle["prodi"] = prodiBaru
        savedStateHandle["pernah_diisi"] = true
    }
}

// 3. Activity Utama
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val viewModel = ViewModelProvider(this)[FormulirViewModel::class.java]

        setContent {
            MaterialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    FormulirMahasiswaScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

// 4. Tampilan Layar (Composable)
@Composable
fun FormulirMahasiswaScreen(
    viewModel: FormulirViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Formulir Mahasiswa",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = viewModel.nama,
            onValueChange = { viewModel.onNamaChange(it) },
            label = { Text("Nama Lengkap") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Pilih Program Studi:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        viewModel.daftarProdi.forEach { prodi ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.onProdiChange(prodi) }
                    .padding(vertical = 2.dp)
            ) {
                RadioButton(
                    selected = (viewModel.selectedProdi == prodi),
                    onClick = { viewModel.onProdiChange(prodi) }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = prodi)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Panel Bukti Screenshot untuk Tugas P3
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Panel Bukti State (Tugas P3)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(text = "Nama tersimpan : ${viewModel.nama.ifEmpty { "-" }}")
                Text(text = "Prodi terpilih : ${viewModel.selectedProdi.ifEmpty { "-" }}")
                Text(
                    text = "Panggilan api.loadProdi() : ${viewModel.jumlahPanggilanApi} kali",
                    fontWeight = FontWeight.Bold
                )
                Text(text = "Process ID (PID) : ${viewModel.processId}")
                Text(
                    text = if (viewModel.pulihDariSavedState) {
                        "Status : Pulih dari SavedStateHandle"
                    } else {
                        "Status : Sesi Aktif"
                    },
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
