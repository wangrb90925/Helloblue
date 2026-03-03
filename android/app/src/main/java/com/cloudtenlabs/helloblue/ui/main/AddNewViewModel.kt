package com.cloudtenlabs.helloblue.ui.main

import androidx.databinding.Bindable
import androidx.lifecycle.MutableLiveData
import com.cloudtenlabs.helloblue.BR
import com.cloudtenlabs.helloblue.common.CommonUtils
import com.cloudtenlabs.helloblue.model.response.LoginResponse
import com.cloudtenlabs.helloblue.ui.base.BaseViewModel
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.util.*

class AddNewViewModel : BaseViewModel() {
    @Bindable
    var name = ""
    @Bindable
    var phone = ""
    @Bindable
    var url = ""
    @Bindable
    var email = ""

    var response = MutableLiveData<String>()

    private fun clear(){
        name = ""
        notifyPropertyChanged(BR.name)
        phone = ""
        notifyPropertyChanged(BR.phone)
        url = ""
        notifyPropertyChanged(BR.url)
        email = ""
        notifyPropertyChanged(BR.email)
    }

    fun save(file:File?){
        if (name.isEmpty()){
            initializeApiError("Please enter the company name.")
            return
        }
        if (phone.isEmpty()){
            initializeApiError("Please enter a phone number.")
            return
        }
        if (file != null){
            mCompositeDisposable.add(
                apiManager.upload(hashMapOf("file" + "\"; filename=\"${Date().time}.jpeg\"" to file.asRequestBody("image/png".toMediaTypeOrNull())))
                    .doOnSubscribe { isLoading.value = 1 }
                    .doOnComplete { /*isLoading.value = 0*/ }
                    .doOnError { /*isLoading.value = 0*/ }
                    .subscribe ({response->
                        if (response.isSuccessful){
                            if (response.body()?.success == true){
                                addCompany(response.body()?.file)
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
        }else{
            addCompany()
        }
    }

    private fun addCompany(file:String? = null){
        mCompositeDisposable.add(
            apiManager.addCompany(name,phone,email,url,file?:"")
                .doOnSubscribe { isLoading.value = 1 }
                .doOnComplete { /*isLoading.value = 0*/ }
                .doOnError { /*isLoading.value = 0*/ }
                .subscribe ({response->
                    if (response.isSuccessful){
                        isLoading.value = 0
                        if (response.body()?.success == true){
                            clear()
                            this.response.value = "success"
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
