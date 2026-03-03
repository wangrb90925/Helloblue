package com.cloudtenlabs.helloblue.ui.main

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.cloudtenlabs.helloblue.model.Company
import com.cloudtenlabs.helloblue.model.response.LoginResponse
import com.cloudtenlabs.helloblue.ui.base.BaseViewModel
import com.cloudtenlabs.helloblue.ui.base.Event
import com.google.gson.Gson

class HomeViewModel : BaseViewModel() {

    var searchKey = ""
    var companies = MutableLiveData<Event<List<Company>>>()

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

    fun recognizeKeyword(keyword:String){
        var key = keyword.lowercase()
        if (key.endsWith("inc.")) key = key.removeSuffix("inc.")
        key = key.replace(" x ","x")
        if (key.startsWith("call ")){
            key = key.removePrefix("call ")
        }

        searchKey = key

        mCompositeDisposable.add(
            apiManager.loadCompaniesByName(key)
                .doOnSubscribe { isLoading.value = 1 }
                .doOnComplete { isLoading.value = 0 }
                .doOnError { isLoading.value = 0 }
                .subscribe ({response->
                     isLoading.value = 0
                     if (response.isSuccessful){
                         if (response.body()?.success == true){
                             companies.value = Event(response.body()?.companies ?: arrayListOf())
                         }
                         else{
                             initializeApiError("Some problems occurred, please try again.")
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
