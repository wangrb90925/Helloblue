package com.cloudtenlabs.helloblue.ui.main

import android.util.Log
import androidx.databinding.Bindable
import androidx.lifecycle.MutableLiveData
import com.cloudtenlabs.helloblue.BR
import com.cloudtenlabs.helloblue.common.CommonUtils
import com.cloudtenlabs.helloblue.model.Company
import com.cloudtenlabs.helloblue.model.History
import com.cloudtenlabs.helloblue.model.response.LoginResponse
import com.cloudtenlabs.helloblue.ui.base.BaseViewModel
import com.cloudtenlabs.helloblue.ui.base.Event
import com.google.gson.Gson

class HistoryViewModel : BaseViewModel() {
    @Bindable
    var search = ""
        set(value) {
            field = value
            search()
        }

    var hasMoreRows = false
    private var companies : List<History> = arrayListOf()
    var companyResponse = MutableLiveData<Event<List<History>>>()

    var isProgressing = MutableLiveData<Event<Int>>()

    private fun search(){
        loadHistory(0)
    }

    fun reload(){
        loadHistory(0)
    }

    fun delete(id:Int){
        mCompositeDisposable.add(
            apiManager.deleteHistory(id.toString())
                .doOnSubscribe { }
                .doOnComplete { }
                .doOnError { }
                .subscribe ({response->
                    if (response.isSuccessful){
                        companies = companies.filter { it.id != id }
                        companyResponse.value = Event(companies)
                    }else{
                        Log.e("Error","ERROR")
                    }
                },{ t:Throwable?->
                    Log.e("Error","ERROR")
                })
        )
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
                            companies.first { it.company.id == id }.company.favoriteId = null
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
                            companies.first { it.company.id == id }.company.favoriteId = response.body()?.id?.toString()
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
    fun loadHistory(offset:Int){
        mCompositeDisposable.add(
            apiManager.loadHistory(offset = offset,keyword = search)
                .doOnSubscribe { isLoading.value = 1 }
                .doOnComplete { isLoading.value = 0 }
                .doOnError { isLoading.value = 0 }
                .subscribe ({response->
                    isLoading.value = 0
                    if (response.isSuccessful){
                        if (response.body()?.success == true){
                            hasMoreRows = response.body()?.has_more_rows ?:false
                            companies = if (offset == 0){
                                response.body()?.histories ?: arrayListOf()
                            }else{
                                val temp = companies.toMutableList()
                                temp.addAll(response.body()?.histories ?: arrayListOf())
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
