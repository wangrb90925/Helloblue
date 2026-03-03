package com.cloudtenlabs.helloblue.ui.signin

import androidx.lifecycle.MutableLiveData
import com.cloudtenlabs.helloblue.ui.base.BaseViewModel
import com.cloudtenlabs.helloblue.common.CommonUtils

class AuthViewModel: BaseViewModel() {

    var isAnimationCompleted = false
    var navigation = MutableLiveData<String>()

    fun checkLoginStatus(){
        if (CommonUtils.getSavedEmail().isNotEmpty() && CommonUtils.getSavedPassword().isNotEmpty()){
            mCompositeDisposable.add(
                apiManager.login(CommonUtils.getSavedEmail(), CommonUtils.getSavedPassword())
                    .doOnSubscribe { /*isLoading.value = 1*/ }
                    .doOnComplete { /*isLoading.value = 0*/ }
                    .doOnError { /*isLoading.value = 0*/ }
                    .subscribe ({response->
                        if (response.isSuccessful){
                            if (response.body()?.success == true){
                                CommonUtils.saveUser(response.body()!!.user)
                                navigation.value = "main"
                            }
                            else{
                                initializeApiError(response.body()?.message ?:"Some problems occurred, please try again.")
                            }
                        }else{
                            initializeApiError("Some problems occurred, please try again.")
                        }
                    },{ t:Throwable?->
                        initializeApiError("Some problems occurred, please try again.")
                    })
            )
        }else{
            navigation.value = "onboard"
        }
    }

}