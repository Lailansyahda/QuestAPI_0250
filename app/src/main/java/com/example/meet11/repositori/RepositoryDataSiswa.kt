package com.example.meet11.repositori

import com.example.meet11.apiservice.ServiceApiSiswa
import com.example.meet11.modeldata.DataSiswa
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

    override suspend fun getDataSiswa(): List<DataSiswa> {
        return serviceApiSiswa.getSiswa()
    }

    override suspend fun postDataSiswa(dataSiswa: DataSiswa): Response<Void> {
        return serviceApiSiswa.postSiswa(dataSiswa)
    }

    override suspend fun getSatuSiswa(id: Int): DataSiswa {
        return serviceApiSiswa.getSatuSiswa(id)
    }

    override suspend fun editSatuSiswa(id: Int, dataSiswa: DataSiswa): Response<Void> {
        return serviceApiSiswa.editSatuSiswa(id, dataSiswa)
    }

    override suspend fun hapusSatuSiswa(id: Int): Response<Void> {
        return serviceApiSiswa.hapusSatuSiswa(id)
    }
}