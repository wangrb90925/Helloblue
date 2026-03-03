package com.cloudtenlabs.helloblue.network

import com.cloudtenlabs.helloblue.model.response.CompanyResponse
import com.cloudtenlabs.helloblue.model.response.HistoryResponse
import com.cloudtenlabs.helloblue.model.response.LoginResponse
import com.cloudtenlabs.helloblue.model.response.UploadResponse
import io.reactivex.Observable
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiHelper {

    @Multipart
    @POST("index.php/api/apis/login/")
    fun login(
        @PartMap map:HashMap<String, RequestBody>
    ): Observable<Response<LoginResponse>>

    @Multipart
    @POST("index.php/api/upload/do_upload/")
    fun uploadFile(
        @PartMap map:HashMap<String, RequestBody>
    ): Observable<Response<UploadResponse>>

    @Multipart
    @POST("index.php/api/apis/registration/")
    fun register(
        @PartMap map:HashMap<String, RequestBody>
    ): Observable<Response<LoginResponse>>

    @Multipart
    @POST("index.php/api/apis/forgot_password/")
    fun forgot(
        @PartMap map:HashMap<String, RequestBody>
    ): Observable<Response<LoginResponse>>

    @FormUrlEncoded
    @PUT("index.php/api/apis/update_user/{userid}")
    fun update(
        @Path("userid") userid:String,
        @FieldMap map:HashMap<String, String>
    ): Observable<Response<LoginResponse>>

    @FormUrlEncoded
    @PUT("index.php/api/apis/change_password/{userid}")
    fun changePassword(
        @Path("userid") userid:String,
        @FieldMap map:HashMap<String, String>
    ): Observable<Response<LoginResponse>>

    @GET("index.php/api/apis/load_companies")
    fun loadCompanies(
        @QueryMap map:HashMap<String, String>
    ): Observable<Response<CompanyResponse>>

    @FormUrlEncoded
    @POST("index.php/api/apis/favorite_company")
    fun favoriteCompany(
        @FieldMap map:HashMap<String, String>
    ): Observable<Response<LoginResponse>>

    @DELETE("index.php/api/apis/unfavorite_company/{userid}")
    fun unfavoriteCompany(
        @Path("userid") userid:String
    ): Observable<Response<LoginResponse>>

    @FormUrlEncoded
    @POST("index.php/api/apis/add_history_company")
    fun addHistory(
        @FieldMap map:HashMap<String, String>
    ): Observable<Response<LoginResponse>>

    @GET("index.php/api/apis/load_favorite_companies")
    fun loadFavoriteCompanies(
        @QueryMap map:HashMap<String, String>
    ): Observable<Response<CompanyResponse>>

    @GET("index.php/api/apis/load_histories")
    fun loadHistory(
        @QueryMap map:HashMap<String, String>
    ): Observable<Response<HistoryResponse>>

    @DELETE("index.php/api/apis/delete_history/{userid}")
    fun deleteHistory(
        @Path("userid") userid:String
    ): Observable<Response<LoginResponse>>

    @GET("index.php/api/apis/load_companies_by_name")
    fun loadCompaniesByName(
        @QueryMap map:HashMap<String, String>
    ): Observable<Response<CompanyResponse>>

    @FormUrlEncoded
    @POST("index.php/api/apis/add_company")
    fun addCompany(
        @FieldMap map:HashMap<String, String>
    ): Observable<Response<LoginResponse>>
}