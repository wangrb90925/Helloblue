package com.cloudtenlabs.helloblue.common

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.SharedPreferences
import android.content.res.Resources
import android.graphics.*
import android.location.LocationManager
import android.net.ConnectivityManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.gson.Gson
import com.cloudtenlabs.helloblue.R
import okhttp3.MediaType
import okhttp3.RequestBody
import com.cloudtenlabs.helloblue.model.User
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.*


object CommonUtils {

    private fun getSharedPref(mContext: Context): SharedPreferences {
        return mContext.getSharedPreferences(
            Constant.PREFS_NAME,
            Context.MODE_PRIVATE
        )
    }

    /**
     * Checking whether net connection is available or not.
     *
     * @param context
     * @return true if net connection is available otherwise false
     */
    fun isNetworkAvailable(context: Context): Boolean {
        val mConnectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        var mobileNetwork = false
        var wifiNetwork = false
        var mobileNetworkConnected = false
        var wifiNetworkConnected = false

        val mobileInfo = mConnectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE)
        val wifiInfo = mConnectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI)

        if (mobileInfo != null)
            mobileNetwork = mobileInfo.isAvailable
        if (wifiInfo != null)
            wifiNetwork = wifiInfo.isAvailable
        if (wifiNetwork || mobileNetwork) {
            if (mobileInfo != null)
                mobileNetworkConnected = mobileInfo
                    .isConnected
            wifiNetworkConnected = wifiInfo!!.isConnected
        }
        return mobileNetworkConnected || wifiNetworkConnected
    }

    fun isPasswordValid(password: String):Boolean{
        //val passwordRegEx = "^(?=.*[A-Za-z])(?=.*[!@#\$%^&*])(?=.*[0-9]).{8,128}\$".toRegex()
        val passwordRegEx = "^(?=.*[a-z])(?=.*[!@#\$%^&*])(?=.*[0-9]).{8,128}\$".toRegex()
        return passwordRegEx.matches(password)
    }

    fun usernameValid(username:String):Boolean{
        val regEx = "^[A-Za-z][a-zA-Z0-9_\\-]+".toRegex()
        return regEx.matches(username)
    }

    fun isEmailValid(email: String):Boolean{
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isZipcode(code: String):Boolean{
        val zipRegEx = "^[0-9]{5}(?:-[0-9]{4})?\$".toRegex()
        return zipRegEx.matches(code)
    }

    fun getSavedEmail():String{
        return getSharedPref(Application.getAppInstance()).getString("email", "")!!
    }

    fun getSavedPassword():String{
        return getSharedPref(Application.getAppInstance()).getString("password", "")!!
    }

    fun saveStringValue(key: String, value: String){
        val edit = getSharedPref(Application.getAppInstance()).edit()
        edit.putString(key, value)
        edit.apply()
    }

    fun saveBooleanValue(key: String, value: Boolean){
        val edit = getSharedPref(Application.getAppInstance()).edit()
        edit.putBoolean(key, value)
        edit.apply()
    }

    fun saveIntValue(key: String, value: Int){
        val edit = getSharedPref(Application.getAppInstance()).edit()
        edit.putInt(key, value)
        edit.apply()
    }

    fun getInt(key: String):Int{
        return getSharedPref(Application.instance).getInt(key, 0)
    }

    fun getBoolean(key: String):Boolean{
        return getSharedPref(Application.instance).getBoolean(key, false)
    }

    fun getSavedString(key: String):String{
        return getSharedPref(Application.getAppInstance()).getString(key, "")!!
    }

    fun saveEmailandPassword(email: String, password: String){
        val edit = getSharedPref(Application.getAppInstance()).edit()
        edit.putString("email", email)
        edit.putString("password", password)
        edit.apply()
    }

    fun saveToken(token:String){
        val edit = getSharedPref(Application.getAppInstance()).edit()
        edit.putString("token", token)
        edit.apply()
    }

    fun getToken():String{
        return getSharedPref(Application.getAppInstance()).getString("token", "")?:""
    }

    fun saveUser(user: User){
        val edit = getSharedPref(Application.getAppInstance()).edit()
        edit.putString(Constant.USER, Gson().toJson(user))
        edit.apply()
    }

    fun getUser():User{
        val gson = Gson()
        return gson.fromJson(
            getSharedPref(Application.getAppInstance()).getString(
                Constant.USER,
                ""
            ), User::class.java
        ) ?: User()
    }

    fun clearAllPref()
    {
        val edit = getSharedPref(Application.getAppInstance()).edit()
        edit.clear()
        edit.apply()
    }

    fun isLocationTurnedOn(): Boolean {
        val lm = Application.getAppInstance().getSystemService(Context.LOCATION_SERVICE) as LocationManager

        val isGpsEnabled = try {
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
        } catch (e: Exception) {
            false
        }

        val isNetworkEnabled = try {
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        } catch (e: Exception) {
            false
        }

        return isGpsEnabled || isNetworkEnabled
    }

    fun dpToPx(dp: Int): Int {
        return (dp * Resources.getSystem().displayMetrics.density).toInt()
    }

    fun StringtoRequestBody(string: String): RequestBody {
        return string.toRequestBody("text/plain".toMediaTypeOrNull())
    }

    @SuppressLint("ServiceCast")
    fun createNotification(title:String,body: String): Notification {
        val notificationChannelId = "PAConnect"

        // depending on the Android API that we're dealing with we will have
        // to use a specific method to create the notification
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = Application.instance.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                notificationChannelId,
                "PAConnect",
                NotificationManager.IMPORTANCE_HIGH
            ).let {
                it.description = "PAConnect"
                it.enableLights(true)
                it.lightColor = Color.RED
                it
            }
            notificationManager.createNotificationChannel(channel)
        }

        val builder: NotificationCompat.Builder = /*if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) NotificationCompat.Builder(
            Application.instance,
            notificationChannelId
        ) else */NotificationCompat.Builder(Application.instance, notificationChannelId)


        return builder
            .setContentTitle(title)
            .setContentText(body)
            .setSmallIcon(R.mipmap.ic_launcher)
            //.setContentIntent(notifyPendingIntent)
            .setAutoCancel(true)
            .build()
    }

}
