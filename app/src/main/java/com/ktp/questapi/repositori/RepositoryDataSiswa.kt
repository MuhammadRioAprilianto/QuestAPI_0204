package com.ktp.questapi.repositori

import com.ktp.questapi.apiservice.ServiceApiSiswa
import com.ktp.questapi.modeldata.DataSiswa
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonArray
import retrofit2.Response

interface RepositoryDataSiswa {
    suspend fun getDataSiswa(): List<DataSiswa>
    suspend fun postDataSiswa(dataSiswa: DataSiswa): Response<Void>
    suspend fun getSatuSiswa(id: Int): DataSiswa
    suspend fun editSatuSiswa(id: Int, dataSiswa: DataSiswa): Response<Void>
    suspend fun hapusSatuSiswa(id: Int): Response<Void>
}

class JaringanRepositoryDataSiswa(
    private val serviceApiSiswa: ServiceApiSiswa
) : RepositoryDataSiswa {
    private val jsonDecoder = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    override suspend fun getDataSiswa(): List<DataSiswa> =
        serviceApiSiswa.getSiswa()

    override suspend fun postDataSiswa(dataSiswa: DataSiswa): Response<Void> =
        serviceApiSiswa.postSiswa(dataSiswa)

    override suspend fun getSatuSiswa(id: Int): DataSiswa {
        val jsonElement = serviceApiSiswa.getSatuSiswa(id)
        return when (jsonElement) {
            is JsonArray -> {
                jsonDecoder.decodeFromJsonElement<DataSiswa>(jsonElement.first())
            }
            is JsonObject -> {
                if (jsonElement.containsKey("result")) {
                    val array = jsonElement["result"]?.jsonArray
                    jsonDecoder.decodeFromJsonElement<DataSiswa>(array!!.first())
                } else if (jsonElement.containsKey("data")) {
                    val data = jsonElement["data"]
                    if (data is JsonArray) {
                        jsonDecoder.decodeFromJsonElement<DataSiswa>(data.first())
                    } else {
                        jsonDecoder.decodeFromJsonElement<DataSiswa>(data!!)
                    }
                } else {
                    jsonDecoder.decodeFromJsonElement<DataSiswa>(jsonElement)
                }
            }
            else -> error("Format JSON dari baca1Teman.php tidak sesuai: $jsonElement")
        }
    }

    override suspend fun editSatuSiswa(id: Int, dataSiswa: DataSiswa): Response<Void> =
        serviceApiSiswa.editSatuSiswa(id, dataSiswa)

    override suspend fun hapusSatuSiswa(id: Int): Response<Void> =
        serviceApiSiswa.hapusSatuSiswa(id)
}