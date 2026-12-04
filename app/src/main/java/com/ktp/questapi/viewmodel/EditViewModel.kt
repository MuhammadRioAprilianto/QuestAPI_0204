package com.ktp.questapi.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ktp.questapi.repositori.RepositoryDataSiswa
import com.ktp.questapi.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch
import retrofit2.Response

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataSiswa: RepositoryDataSiswa
) : ViewModel() {
    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    private val idSiswa: Int = checkNotNull(
        savedStateHandle.get<Int>(DestinasiEdit.itemIdArg)
            ?: savedStateHandle.get<String>(DestinasiEdit.itemIdArg)?.toInt()
    )

    init {
        viewModelScope.launch {
            try {
                val dataSiswa = repositoryDataSiswa.getSatuSiswa(idSiswa)
                uiStateSiswa = dataSiswa.toUiStateSiswa(isEntryValid = true)
            } catch (e: Exception) {
                println("Error loading siswa for edit: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        val updatedDetail = detailSiswa.copy(id = idSiswa)
        uiStateSiswa = UIStateSiswa(
            detailSiswa = updatedDetail,
            isEntryValid = validasiInput(updatedDetail)
        )
    }

    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    suspend fun editSatuSiswa() {
        if (validasiInput(uiStateSiswa.detailSiswa)) {
            try {
                val dataToUpdate = uiStateSiswa.detailSiswa.copy(id = idSiswa).toDataSiswa()
                val call: Response<Void> =
                    repositoryDataSiswa.editSatuSiswa(idSiswa, dataToUpdate)

                if (call.isSuccessful) {
                    println("Update Sukses : ${call.message()}")
                } else {
                    println("Update Error (${call.code()}): ${call.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                println("Update Exception : ${e.message}")
                e.printStackTrace()
            }
        }
    }
}