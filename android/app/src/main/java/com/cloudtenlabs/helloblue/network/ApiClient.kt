package com.cloudtenlabs.helloblue.network

import com.cloudtenlabs.helloblue.common.Constant
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit

class ApiClient {
    companion object {
        private var mRetrofit: Retrofit? = null
        private var okHttpClient: OkHttpClient? = null

        fun create(): ApiHelper {
            //val rxAdapter = RxJava2CallAdapterFactory.createWithScheduler(Schedulers.io())
            getOkHttpClient()
            if (mRetrofit == null) {
                mRetrofit = Retrofit.Builder().baseUrl(Constant.BASE_URL)
                        .client(okHttpClient)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create())
                        .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                        .build()
            }
            return mRetrofit!!.create(ApiHelper::class.java)
        }

        private fun getOkHttpClient() {
            if (okHttpClient == null) {
                val interceptor = HttpLoggingInterceptor()
                interceptor.level = HttpLoggingInterceptor.Level.BODY
                okHttpClient = OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .retryOnConnectionFailure(true)
                    .addInterceptor(interceptor)
                    .addInterceptor {chain->
                        val newRequest: Request = chain.request().newBuilder()
                            .addHeader("Authorization","Basic ${Constant.AUTH_KEY}")
                            .addHeader("Accept","application/json")
                            .addHeader("X-API-KEY","CLOUDTENLABS_WANG")
                            .build()
                        return@addInterceptor chain.proceed(newRequest)
                    }
                    //.addInterceptor(ConnectivityInterceptor())
                    .build()
            }
        }

    }
}