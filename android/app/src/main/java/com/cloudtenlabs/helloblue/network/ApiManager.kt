package com.cloudtenlabs.helloblue.network

import com.cloudtenlabs.helloblue.common.CommonUtils
import com.cloudtenlabs.helloblue.model.response.CompanyResponse
import com.cloudtenlabs.helloblue.model.response.HistoryResponse
import com.cloudtenlabs.helloblue.model.response.LoginResponse
import com.cloudtenlabs.helloblue.model.response.UploadResponse
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import okhttp3.RequestBody
import retrofit2.Response

class ApiManager {

    fun login(email:String,password:String):Observable<Response<LoginResponse>> =
            ApiClient.create().login(hashMapOf("email" to CommonUtils.StringtoRequestBody(email),"password" to CommonUtils.StringtoRequestBody(password)))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())

    fun upload(map:HashMap<String, RequestBody>):Observable<Response<UploadResponse>> =
        ApiClient.create().uploadFile(map)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())

    fun register(firstname:String,lastname:String,phone:String,photo:String?,email:String,password:String):Observable<Response<LoginResponse>> =
        ApiClient.create().register(if (photo == null) hashMapOf("email" to CommonUtils.StringtoRequestBody(email),"password" to CommonUtils.StringtoRequestBody(password),
            "firstName" to CommonUtils.StringtoRequestBody(firstname),"lastName" to CommonUtils.StringtoRequestBody(lastname),"phone" to CommonUtils.StringtoRequestBody(phone))
        else hashMapOf("email" to CommonUtils.StringtoRequestBody(email),"password" to CommonUtils.StringtoRequestBody(password),
            "firstName" to CommonUtils.StringtoRequestBody(firstname),"lastName" to CommonUtils.StringtoRequestBody(lastname),"phone" to CommonUtils.StringtoRequestBody(phone),"photo" to CommonUtils.StringtoRequestBody(photo)))
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())

    fun forgot(email:String):Observable<Response<LoginResponse>> =
        ApiClient.create().forgot(hashMapOf("email" to CommonUtils.StringtoRequestBody(email)))
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())

    fun update(firstname:String,lastname:String,phone:String,photo:String?,email:String):Observable<Response<LoginResponse>> =
        ApiClient.create().update(CommonUtils.getUser().id.toString(),if (photo == null) hashMapOf("email" to email,"firstName" to firstname,"lastName" to lastname,"phone" to phone)
        else hashMapOf("email" to email,"firstName" to firstname,"lastName" to lastname,"phone" to phone,"photo" to photo))
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())

    fun changePassword(current:String,new:String):Observable<Response<LoginResponse>> =
        ApiClient.create().changePassword(CommonUtils.getUser().id.toString(),hashMapOf("currentPassword" to current,"newPassword" to new))
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())

    fun loadCompanies(pageLimit:Int = 50,offset:Int,keyword:String):Observable<Response<CompanyResponse>> =
        ApiClient.create().loadCompanies(hashMapOf("userId" to CommonUtils.getUser().id.toString(),"pageLimit" to pageLimit.toString(),"offset" to offset.toString(),"keyword" to keyword))
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())

    fun favoriteCompany(companyId:Int):Observable<Response<LoginResponse>> =
        ApiClient.create().favoriteCompany(hashMapOf("userId" to CommonUtils.getUser().id.toString(),"companyId" to companyId.toString()))
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())

    fun unfavoriteCompany(favoriteId:String):Observable<Response<LoginResponse>> =
        ApiClient.create().unfavoriteCompany(favoriteId)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())

    fun addHistory(companyId:Int):Observable<Response<LoginResponse>> =
        ApiClient.create().addHistory(hashMapOf("userId" to CommonUtils.getUser().id.toString(),"companyId" to companyId.toString()))
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())

    fun loadFavoriteCompanies(pageLimit:Int = 50,offset:Int,keyword:String):Observable<Response<CompanyResponse>> =
        ApiClient.create().loadFavoriteCompanies(hashMapOf("userId" to CommonUtils.getUser().id.toString(),"pageLimit" to pageLimit.toString(),"offset" to offset.toString(),"keyword" to keyword))
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())

    fun loadHistory(pageLimit:Int = 50,offset:Int,keyword:String):Observable<Response<HistoryResponse>> =
        ApiClient.create().loadHistory(hashMapOf("userId" to CommonUtils.getUser().id.toString(),"pageLimit" to pageLimit.toString(),"offset" to offset.toString(),"keyword" to keyword))
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())

    fun deleteHistory(historyId:String):Observable<Response<LoginResponse>> =
        ApiClient.create().deleteHistory(historyId)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())

    fun loadCompaniesByName(name:String):Observable<Response<CompanyResponse>> =
        ApiClient.create().loadCompaniesByName(hashMapOf("userId" to CommonUtils.getUser().id.toString(),"name" to name))
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())

    fun addCompany(name:String,phone:String,email: String,url:String,photo: String):Observable<Response<LoginResponse>> =
        ApiClient.create().addCompany(hashMapOf("userId" to CommonUtils.getUser().id.toString(),"name" to name,"phone" to phone,"email" to email,"url" to url,"photo" to photo))
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
}