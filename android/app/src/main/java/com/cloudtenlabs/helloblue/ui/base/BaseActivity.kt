package com.cloudtenlabs.helloblue.ui.base

import android.annotation.TargetApi
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import androidx.annotation.LayoutRes
import androidx.annotation.NonNull
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.cloudtenlabs.helloblue.R
import com.cloudtenlabs.helloblue.common.CommonUtils
import com.cloudtenlabs.helloblue.common.DialogUtils
import com.google.android.material.snackbar.Snackbar
import io.github.rupinderjeet.kprogresshud.KProgressHUD

abstract class BaseActivity<T : ViewDataBinding, V : BaseViewModel> : AppCompatActivity(),
        BaseView {

    // TODO
    // this can probably depend on isLoading variable of BaseViewModel,
    // since its going to be common for all the activities
    private var mProgressDialog: KProgressHUD? = null
    var viewDataBinding: T? = null
        private set

    /**
     * Override for set binding variable
     *
     * @return variable id
     */
    abstract val bindingVariable: Int

    /**
     * @return layout resource id
     */
    @get:LayoutRes
    abstract val layoutId: Int

    /**
     * Override for set view model
     *
     * @return view model instance
     */
    abstract val viewModel: V

    override val isNetworkConnected: Boolean
        get() = true//CommonUtils.isNetworkAvailable(applicationContext)

    var onStartCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        performDataBinding()
    }

    @TargetApi(Build.VERSION_CODES.M)
    fun hasPermission(permission: String): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.M || this.checkSelfPermission(permission) === PackageManager.PERMISSION_GRANTED
    }

    fun hideKeyboard() {
        val view = this.currentFocus
        if (view != null) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    override fun hideLoading() {
        if (mProgressDialog != null && mProgressDialog!!.isShowing) {
            mProgressDialog!!.dismiss()
        }
    }

    @TargetApi(Build.VERSION_CODES.M)
    fun requestPermissionsSafely(permissions: Array<String>, requestCode: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(permissions, requestCode)
        }
    }

    override fun showLoading(message: String) {
        mProgressDialog = DialogUtils.showLoading(this, message)
    }

    override fun showLoading() {
        hideLoading()
        mProgressDialog = DialogUtils.showLoading(this)
    }

    override fun onUnknownError(@NonNull error: String) {
        hideLoading()
        val snackbar = Snackbar.make(findViewById(android.R.id.content),error,Snackbar.LENGTH_LONG)
        snackbar.show()
        //Todo: show error view
    }

    override fun onNetworkError() {
        hideLoading()
        //Todo: show network error view
        val snackbar = Snackbar.make(findViewById(android.R.id.content),"Network Error",Snackbar.LENGTH_LONG)
        snackbar.show()
    }

    override fun onConnectionError() {
        //TODO: show connection error
        val snackbar = Snackbar.make(findViewById(android.R.id.content),"Connection Error",Snackbar.LENGTH_LONG)
        snackbar.show()
    }

    override fun onTimeout() {
        hideLoading()
        val snackbar = Snackbar.make(findViewById(android.R.id.content),"Connection Error",Snackbar.LENGTH_LONG)
        snackbar.show()
    }

    fun showSnackbar(message:String){
        Snackbar.make(findViewById(android.R.id.content),message, Snackbar.LENGTH_LONG).show()
    }

    private fun performDataBinding() {
        viewDataBinding = DataBindingUtil.setContentView(this, layoutId)
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.destroy()
        hideLoading()
    }

}

