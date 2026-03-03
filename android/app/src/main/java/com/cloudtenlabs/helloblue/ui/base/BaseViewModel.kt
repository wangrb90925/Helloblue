package com.cloudtenlabs.helloblue.ui.base

import android.util.Log
import androidx.databinding.Observable
import androidx.databinding.PropertyChangeRegistry
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.cloudtenlabs.helloblue.common.APIError
import com.cloudtenlabs.helloblue.network.ApiManager
import com.google.gson.Gson
import io.reactivex.disposables.CompositeDisposable
import retrofit2.Response

abstract class BaseViewModel : ViewModel(), Observable {

    private var transientCallbacks: PropertyChangeRegistry? = null
    val apiManager = ApiManager()
    var isLoading = MutableLiveData<Int>()
    var mCompositeDisposable: CompositeDisposable = CompositeDisposable()
    var apiErrorResponse = MutableLiveData<Event<APIError>>()

    init {
        isLoading.value=-1
    }

    fun destroy() {
        mCompositeDisposable.dispose()
    }

    override fun addOnPropertyChangedCallback(callback: Observable.OnPropertyChangedCallback) {
        synchronized(this) {
            if (transientCallbacks == null) {
                transientCallbacks = PropertyChangeRegistry()
            }
        }
        transientCallbacks!!.add(callback)
    }

    override fun removeOnPropertyChangedCallback(callback: Observable.OnPropertyChangedCallback) {
        synchronized(this) {
            if (transientCallbacks == null) {
                return
            }
        }
        transientCallbacks!!.remove(callback)
    }

    fun notifyChange() {
        synchronized(this) {
            if (transientCallbacks == null) {
                return
            }
        }
        transientCallbacks!!.notifyCallbacks(this, 0, null)
    }

    fun notifyPropertyChanged(fieldId: Int) {
        synchronized(this) {
            if (transientCallbacks == null) {
                return
            }
        }
        transientCallbacks!!.notifyCallbacks(this, fieldId, null)
    }

    fun initializeApiError(message: Any, errorCode: Int = 0) {
        val apiError = APIError()
        if (message is Int) apiError.messageResource = message
        else if (message is String) apiError.message = message
        apiError.errorCode = errorCode
        apiErrorResponse.value = Event(apiError)
    }

    fun initError(response: Response<out Any>){
        response.errorBody()?.let {
            val rs = it.string()
            Log.d("RESPONSE",rs)
            if (rs.isNullOrEmpty()) {
                initializeApiError("${response.code()} code error")
            }
            else {
                apiErrorResponse.value = Event(Gson().fromJson(rs, APIError::class.java))
            }
        } ?:initializeApiError("${response.code()} code error")
    }
}

open class Event<out T>(private val content: T) {

    var hasBeenHandled = false
        private set // Allow external read but not write

    /**
     * Returns the content and prevents its use again.
     */
    fun getContentIfNotHandled(): T? {
        return if (hasBeenHandled) {
            null
        } else {
            hasBeenHandled = true
            content
        }
    }

    /**
     * Returns the content, even if it's already been handled.
     */
    fun peekContent(): T = content
}