package com.cloudtenlabs.helloblue.ui.signin

import androidx.databinding.Bindable
import androidx.lifecycle.MutableLiveData
import com.cloudtenlabs.helloblue.ui.base.BaseViewModel
import com.cloudtenlabs.helloblue.common.CommonUtils
import com.cloudtenlabs.helloblue.BR
import com.cloudtenlabs.helloblue.model.response.LoginResponse
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class SignupViewModel: BaseViewModel() {

    @Bindable
    var firstname = ""
    @Bindable
    var lastname = ""
    @Bindable
    var phone = ""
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

    fun signup(file:File?){
        if (firstname.isEmpty()){
            initializeApiError("Please enter your first name.")
            return
        }
        if (lastname.isEmpty()){
            initializeApiError("Please enter your last name.")
            return
        }
        if (phone.isEmpty()){
            initializeApiError("Please enter your phone number.")
            return
        }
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

        if (file == null){
            register()
        }else{
            mCompositeDisposable.add(
                apiManager.upload(hashMapOf("file" + "\"; filename=\"image.jpeg\"" to file.asRequestBody("image/png".toMediaTypeOrNull())))
                    .doOnSubscribe { isLoading.value = 1 }
                    .doOnComplete { /*isLoading.value = 0*/ }
                    .doOnError { /*isLoading.value = 0*/ }
                    .subscribe ({response->
                        if (response.isSuccessful){
                            if (response.body()?.success == true){
                                register(response.body()?.file)
                            }
                            else{
                                isLoading.value = 0
                                initializeApiError(response.body()?.message ?:"Some problems occurred, please try again.")
                            }
                        }else{
                            isLoading.value = 0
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

    private fun register(photo:String? = null){
        mCompositeDisposable.add(
            apiManager.register(firstname, lastname, phone, photo, email, password)
                .doOnSubscribe { if (photo == null) isLoading.value = 1 }
                .doOnComplete { isLoading.value = 0 }
                .doOnError { isLoading.value = 0 }
                .subscribe ({response->
                    isLoading.value = 0
                    if (response.isSuccessful){
                        if (response.body()?.success == true){
                            CommonUtils.saveEmailandPassword(email, password)
                            CommonUtils.saveUser(response.body()!!.user)
                            this.response.value = "success"
                        }
                        else{
                            initializeApiError(response.body()?.message ?:"Some problems occurred, please try again.")
                        }
                    }else{
                        Gson().fromJson(response.errorBody()?.string(),LoginResponse::class.java)?.let {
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