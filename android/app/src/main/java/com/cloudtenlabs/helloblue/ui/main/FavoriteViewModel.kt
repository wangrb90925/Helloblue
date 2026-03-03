package com.cloudtenlabs.helloblue.ui.main

import android.util.Log
import androidx.databinding.Bindable
import androidx.lifecycle.MutableLiveData
import com.cloudtenlabs.helloblue.BR
import com.cloudtenlabs.helloblue.common.CommonUtils
import com.cloudtenlabs.helloblue.model.Company
import com.cloudtenlabs.helloblue.model.response.LoginResponse
import com.cloudtenlabs.helloblue.ui.base.BaseViewModel
import com.cloudtenlabs.helloblue.ui.base.Event
import com.google.gson.Gson

class FavoriteViewModel : BaseViewModel() {
    @Bindable
    var search = ""
        set(value) {
            field = value
            search()
        }
    var hasMoreRows = false
    private var companies : List<Company> = arrayListOf()
    var companyResponse = MutableLiveData<Event<List<Company>>>()
    var isProgressing = MutableLiveData<Event<Int>>()

    private fun search(){
        loadCompanies(0)
    }

    fun reload(){
        loadCompanies(0)
    }

    fun addHistory(id:Int){
        mCompositeDisposable.add(
            apiManager.addHistory(id)
                .doOnSubscribe { }
                .doOnComplete { }
                .doOnError { }
                .subscribe ({response->
                    if (response.isSuccessful){
                        Log.e("Success","SUCCESS")
                    }else{
                        Log.e("Error","ERROR")
                    }
                },{ t:Throwable?->
                    Log.e("Error","ERROR")
                })
        )
    }
    fun favoriteCompany(id:Int){
        mCompositeDisposable.add(
            apiManager.favoriteCompany(id)
                .doOnSubscribe { isProgressing.value = Event(1) }
                .doOnComplete { isProgressing.value = Event(0) }
                .doOnError { isProgressing.value = Event(0) }
                .subscribe ({response->
                    isProgressing.value = Event(0)
                    if (response.isSuccessful){
                        if (response.body()?.success == true){
                            companies.first { it.id == id }.favoriteId = response.body()?.id?.toString()
                            companyResponse.value = Event(companies)
                        }
                    }else{
                        Gson().fromJson(response.errorBody()?.string(), LoginResponse::class.java)?.let {
                            initializeApiError(it.message)
                        }?:initializeApiError("Some problems occurred, please try again.")
                    }
                },{ t:Throwable?->
                    initializeApiError("Some problems occurred, please try again.")
                    isProgressing.value = Event(0)
                })
        )
    }
    fun unfavoriteCompany(id:Int,favoriteId:String){
        mCompositeDisposable.add(
            apiManager.unfavoriteCompany(favoriteId)
                .doOnSubscribe { isProgressing.value = Event(1) }
                .doOnComplete { isProgressing.value = Event(0) }
                .doOnError { isProgressing.value = Event(0) }
                .subscribe ({response->
                    isProgressing.value = Event(0)
                    if (response.isSuccessful){
                        if (response.body()?.success == true){
                            companies.first { it.id == id }.favoriteId = null
                            companyResponse.value = Event(companies)
                        }
                    }else{
                        Gson().fromJson(response.errorBody()?.string(), LoginResponse::class.java)?.let {
                            initializeApiError(it.message)
                        }?:initializeApiError("Some problems occurred, please try again.")
                    }
                },{ t:Throwable?->
                    initializeApiError("Some problems occurred, please try again.")
                    isProgressing.value = Event(0)
                })
        )
    }

    fun loadCompanies(offset:Int){
        mCompositeDisposable.add(
            apiManager.loadFavoriteCompanies(offset = offset,keyword = search)
                .doOnSubscribe { isLoading.value = 1 }
                .doOnComplete { isLoading.value = 0 }
                .doOnError { isLoading.value = 0 }
                .subscribe ({response->
                    isLoading.value = 0
                    if (response.isSuccessful){
                        if (response.body()?.success == true){
                            hasMoreRows = response.body()?.has_more_rows ?:false
                            companies = if (offset == 0){
                                response.body()?.companies ?: arrayListOf()
                            }else{
                                val temp = companies.toMutableList()
                                temp.addAll(response.body()?.companies ?: arrayListOf())
                                temp.toList()
                            }
                            companyResponse.value = Event(companies)
                        }
                    }else{
                        Gson().fromJson(response.errorBody()?.string(), LoginResponse::class.java)?.let {
                            initializeApiError(it.message)
                        }?:initializeApiError("Some problems occurred, please try again.")
                    }
                },{ t:Throwable?->
                    initializeApiError("Some problems occurred, please try again.")
                    isLoading.value = 0
                })
        )
    }
}
