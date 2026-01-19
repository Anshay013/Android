package com.example.myapplication.hilt

import android.content.Context
import com.example.myapplication.controller.WeatherApi
import com.example.myapplication.repository.ImageRepository
import com.example.myapplication.viewmodel.ProductViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)

/*SingletonComponent::class → app-wide singletons

ActivityRetainedComponent::class → survives config changes, useful for ViewModels

ActivityComponent::class → tied to Activity

FragmentComponent::class → tied to Fragment*/
class NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttp(): OkHttpClient =
        OkHttpClient.Builder().build()


    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://api.weatherstack.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideWeatherApi(retrofit: Retrofit): WeatherApi =
        retrofit.create(WeatherApi::class.java)


}


@EntryPoint
@InstallIn(SingletonComponent::class)
interface ProductViewModelFactoryEntryPoint {
    fun productViewModelFactory(): ProductViewModel.Factory
}

@Provides
@Singleton
fun provideImageRepository(
    @ApplicationContext context: Context
): ImageRepository {
    return ImageRepository(context)
}
