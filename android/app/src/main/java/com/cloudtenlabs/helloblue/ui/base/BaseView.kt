package com.cloudtenlabs.helloblue.ui.base

interface BaseView {

    val isNetworkConnected: Boolean
    fun showLoading(message: String)

    fun showLoading()

    fun hideLoading()

    fun onUnknownError(error: String)

    fun onTimeout()

    fun onNetworkError()

    fun onConnectionError()
}