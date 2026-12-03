package com.example.meet11.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meet11.modeldata.DataSiswa
import com.example.meet11.repositori.RepositoryDataSiswa
import com.example.meet11.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface StatusUIDetail {
    data class Success(val satusiswa: DataSiswa) : StatusUIDetail
    data object Error : StatusUIDetail
    data object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataSiswa: RepositoryDataSiswa
) : ViewModel() {

    val idSiswa: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set

    var sedangMenghapus: Boolean by mutableStateOf(false)
        private set

    init {
        getSatuSiswa()
    }

    fun getSatuSiswa() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetail.Loading

            statusUIDetail = try {
                val siswa = repositoryDataSiswa.getSatuSiswa(idSiswa)
                Log.d("DETAIL_SISWA", "Berhasil load id=$idSiswa: $siswa")
                StatusUIDetail.Success(satusiswa = siswa)
            } catch (e: Exception) {
                Log.e("DETAIL_SISWA", "Gagal mengambil data id=$idSiswa", e)
                StatusUIDetail.Error
            }
        }
    }

    fun hapusSatuSiswa(
        onResult: (berhasil: Boolean) -> Unit
    ) {
        if (sedangMenghapus) return

        viewModelScope.launch {
            sedangMenghapus = true
            val berhasil = try {
                val response = repositoryDataSiswa.hapusSatuSiswa(idSiswa)
                val bodyError = response.errorBody()?.string()

                Log.d(
                    "DELETE_SISWA",
                    "ID: $idSiswa | HTTP: ${response.code()} | Message: ${response.message()}"
                )

                if (response.isSuccessful) {
                    Log.d("DELETE_SISWA", "Data berhasil dihapus")
                    true
                } else {
                    Log.e("DELETE_SISWA", "Gagal hapus. ErrorBody: $bodyError")
                    false
                }
            } catch (e: Exception) {
                Log.e("DELETE_SISWA", "Exception saat menghapus id=$idSiswa", e)
                false
            } finally {
                sedangMenghapus = false
            }

            onResult(berhasil)
        }
    }
}