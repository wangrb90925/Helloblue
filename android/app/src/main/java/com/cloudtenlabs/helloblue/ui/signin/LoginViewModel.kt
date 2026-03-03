package com.cloudtenlabs.helloblue.ui.signin

import androidx.databinding.Bindable
import androidx.lifecycle.MutableLiveData
import com.cloudtenlabs.helloblue.ui.base.BaseViewModel
import com.cloudtenlabs.helloblue.common.CommonUtils
import com.cloudtenlabs.helloblue.BR
import com.cloudtenlabs.helloblue.model.response.LoginResponse
import com.google.gson.Gson

class LoginViewModel: BaseViewModel() {

    @Bindable
    var email = ""
    @Bindable
    var password = ""
    @Bindable
    var mask = true

    var response = MutableLiveData<String>()

    fun updatePasswordMask(){
        mask = !mask
        notifyPropertyChanged(BR.mask)
    }

    fun login(){
        if (email.isEmpty()){
            initializeApiError("Please enter your email address.")
            return
        }
        if (!CommonUtils.isEmailValid(email)){
            initializeApiError("Please enter a valid email address.")
            return
        }
        if (password.isEmpty()){
            initializeApiError("Please enter your password.")
            return
        }

        mCompositeDisposable.add(
            apiManager.login(email, password)
                .doOnSubscribe { isLoading.value = 1 }
                .doOnComplete { isLoading.value = 0 }
                .doOnError { isLoading.value = 0 }
                .subscribe ({response->
                    isLoading.value = 0
                    val errorBody = response.errorBody()
                    val errorString  = errorBody?.string()
                    if (response.isSuccessful){
                        if (response.body()?.success == true){
                            CommonUtils.saveEmailandPassword(email, password)
                            CommonUtils.saveUser(response.body()!!.user)
                            this.response.value = "success"
                        }
                        else{
                            initializeApiError(response.body()?.message ?:"Some problems occurred, please try again.")
                        }
                    }else {
                        if (!errorString.isNullOrBlank()) {
                            initializeApiError(errorString)
                        } else {
                            Gson().fromJson(response.errorBody()?.string(),LoginResponse::class.java)?.let {
                                initializeApiError(it.message)
                            }?:initializeApiError("Some problems occurred, please try again.")
                        }
                    }
                },{ t:Throwable?->
                    initializeApiError("Some problems occurred, please try again.")
                    isLoading.value = 0
                })
        )
    }
}