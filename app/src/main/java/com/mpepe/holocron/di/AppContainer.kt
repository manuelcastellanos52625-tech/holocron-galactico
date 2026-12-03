package com.mpepe.holocron.di

import com.mpepe.holocron.data.remote.RetrofitClient
import com.mpepe.holocron.data.repository.StarWarsRepository

/** Inyección de dependencias manual: RetrofitClient -> ApiService -> Repository. */
class AppContainer {
    val repository: StarWarsRepository by lazy { StarWarsRepository(RetrofitClient.api) }
}
