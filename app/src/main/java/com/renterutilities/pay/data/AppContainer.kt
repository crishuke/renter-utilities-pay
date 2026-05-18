package com.renterutilities.pay.data

import android.content.Context
import com.renterutilities.pay.BuildConfig
import com.renterutilities.pay.data.remote.TenantApi
import com.renterutilities.pay.data.remote.TenantClientHeaders
import com.renterutilities.pay.data.repository.DemoTenantDataSource
import com.renterutilities.pay.data.repository.TenantRepository
import com.renterutilities.pay.data.session.SessionStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
  private val useDemoBackend = true

  private val tenantInterceptor = Interceptor { chain ->
    val request = chain.request().newBuilder()
      .header(TenantClientHeaders.CLIENT_APP, TenantClientHeaders.CLIENT_APP_VALUE)
      .header(TenantClientHeaders.API_VERSION, TenantClientHeaders.API_VERSION_VALUE)
      .build()
    chain.proceed(request)
  }

  private val okHttp = OkHttpClient.Builder()
    .connectTimeout(30, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .addInterceptor(tenantInterceptor)
    .apply {
      if (BuildConfig.DEBUG) {
        addInterceptor(HttpLoggingInterceptor().apply {
          level = HttpLoggingInterceptor.Level.BASIC
        })
      }
    }
    .build()

  private val moshi = Moshi.Builder()
    .add(KotlinJsonAdapterFactory())
    .build()

  private val retrofit = Retrofit.Builder()
    .baseUrl(BuildConfig.API_BASE_URL)
    .client(okHttp)
    .addConverterFactory(MoshiConverterFactory.create(moshi))
    .build()

  private val tenantApi: TenantApi = retrofit.create(TenantApi::class.java)
  private val sessionStore = SessionStore(context.applicationContext)
  private val demoDataSource = DemoTenantDataSource()

  val tenantRepository = TenantRepository(
    api = tenantApi,
    sessionStore = sessionStore,
    demoDataSource = demoDataSource,
    useDemoBackend = useDemoBackend,
  )
}
