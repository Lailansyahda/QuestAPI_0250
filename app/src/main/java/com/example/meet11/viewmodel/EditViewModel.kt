
package com.example.meet11.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meet11.modeldata.DetailSiswa
import com.example.meet11.modeldata.UIStateSiswa
import com.example.meet11.modeldata.toDataSiswa
import com.example.meet11.modeldata.toUiStateSiswa
import com.example.meet11.repositori.RepositoryDataSiswa
import com.example.meet11.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataSiswa: RepositoryDataSiswa
) : ViewModel() {

    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    private val idSiswa: Int =
        checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    init {
        viewModelScope.launch {
            try {
                val data = repositoryDataSiswa.getSatuSiswa(idSiswa)
                uiStateSiswa = data.toUiStateSiswa(true)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa = UIStateSiswa(
            detailSiswa = detailSiswa,
            isEntryValid = validasiInput(detailSiswa)
        )
    }

    private fun validasiInput(
        uiState: DetailSiswa = uiStateSiswa.detailSiswa
    ): Boolean {
        return with(uiState) {
            nama.isNotBlank() &&
                    alamat.isNotBlank() &&
                    telpon.isNotBlank()
        }
    }

    suspend fun editSatuSiswa(): Boolean {
        if (!validasiInput()) {
            return false
        }

        return try {
            val data = uiStateSiswa.detailSiswa.copy(
                id = idSiswa
            ).toDataSiswa()

            val call = repositoryDataSiswa.editSatuSiswa(
                idSiswa,
                data
            )

            if (call.isSuccessful) {
                println("Update Sukses: ${call.message()}")
                true
            } else {
                println("Update Error: ${call.errorBody()?.string()}")
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
