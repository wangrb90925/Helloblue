package com.cloudtenlabs.helloblue.ui.signin

import androidx.databinding.Bindable
import androidx.lifecycle.MutableLiveData
import com.cloudtenlabs.helloblue.ui.base.BaseViewModel
import com.cloudtenlabs.helloblue.common.CommonUtils
import com.cloudtenlabs.helloblue.BR
import com.cloudtenlabs.helloblue.model.response.LoginResponse
import com.google.gson.Gson

class ForgotViewModel: BaseViewModel() {

    @Bindable
    var email = ""

    var response = MutableLiveData<String>()

    fun forgot(){
        if (email.isEmpty()){
            initializeApiError("Please enter your email address.")
            return
        }
        if (!CommonUtils.isEmailValid(email)){
            initializeApiError("Please enter a valid email address.")
            return
        }

        mCompositeDisposable.add(
            apiManager.forgot(email)
                .doOnSubscribe { isLoading.value = 1 }
                .doOnComplete { isLoading.value = 0 }
                .doOnError { isLoading.value = 0 }
                .subscribe ({response->
                    isLoading.value = 0
                    if (response.isSuccessful){
                        if (response.body()?.success == true){
                            this.response.value = "success"
                        }
                        else{
                            initializeApiError(response.body()?.message ?:"Some problems occurred, please try again.")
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