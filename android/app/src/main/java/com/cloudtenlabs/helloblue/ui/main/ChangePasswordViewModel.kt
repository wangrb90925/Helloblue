package com.cloudtenlabs.helloblue.ui.main

import androidx.databinding.Bindable
import androidx.lifecycle.MutableLiveData
import com.cloudtenlabs.helloblue.BR
import com.cloudtenlabs.helloblue.common.CommonUtils
import com.cloudtenlabs.helloblue.model.response.LoginResponse
import com.cloudtenlabs.helloblue.ui.base.BaseViewModel
import com.google.gson.Gson

class ChangePasswordViewModel : BaseViewModel() {
    @Bindable
    var current = ""
    @Bindable
    var newpwd = ""
    @Bindable
    var confirm = ""
    @Bindable
    var mask1 = true
    @Bindable
    var mask2 = true
    @Bindable
    var mask3 = true

    var response = MutableLiveData<String>()

    fun clear(){
        current = ""
        notifyPropertyChanged(BR.current)
        newpwd = ""
        notifyPropertyChanged(BR.newpwd)
        confirm = ""
        notifyPropertyChanged(BR.confirm)
    }

    fun updatePasswordMask1(){
        mask1 = !mask1
        notifyPropertyChanged(BR.mask1)
    }

    fun updatePasswordMask2(){
        mask2 = !mask2
        notifyPropertyChanged(BR.mask2)
    }

    fun updatePasswordMask3(){
        mask3 = !mask3
        notifyPropertyChanged(BR.mask3)
    }

    fun save(){
        if (current.isEmpty()){
            initializeApiError("Please enter your current password.")
            return
        }
        if (newpwd.isEmpty()){
            initializeApiError("Please enter your new password.")
            return
        }
        if (confirm != newpwd){
            initializeApiError("Password and confirm password does not match.")
            return
        }

        mCompositeDisposable.add(
            apiManager.changePassword(current, newpwd)
                .doOnSubscribe { isLoading.value = 1 }
                .doOnComplete { isLoading.value = 0 }
                .doOnError { isLoading.value = 0 }
                .subscribe ({response->
                    isLoading.value = 0
                    if (response.isSuccessful){
                        if (response.body()?.success == true){
                            CommonUtils.saveEmailandPassword(CommonUtils.getSavedEmail(), newpwd)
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
