package com.cloudtenlabs.helloblue.ui.base

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import androidx.annotation.LayoutRes
import androidx.annotation.NonNull
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import com.cloudtenlabs.helloblue.common.CommonUtils
import com.cloudtenlabs.helloblue.common.DialogUtils
import io.github.rupinderjeet.kprogresshud.KProgressHUD


abstract class BaseFragment<T : ViewDataBinding, V : BaseViewModel> : Fragment(), BaseView {
    private var mProgressDialog: KProgressHUD? = null
    lateinit var mContext: Context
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mContext = activity as Context
        (mContext as Activity)
            .window
            .setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
            )
    }


    override fun hideLoading() {
        mProgressDialog?.dismiss()
        if (mProgressDialog != null && mProgressDialog!!.isShowing) {
            mProgressDialog!!.dismiss()
        }
    }

    override fun showLoading(message: String) {
        mProgressDialog = DialogUtils.showLoading(mContext, message)
    }

    override fun showLoading() {
        hideLoading()
        mProgressDialog = DialogUtils.showLoading(mContext)
    }

    override fun onUnknownError(@NonNull error: String) {
        hideLoading()
        //Todo: show error view
    }

    override fun onNetworkError() {
        hideLoading()
        //Todo: show network error view
    }


    fun hideKeyboard(view: View?) {
        val imm = mContext.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view?.windowToken, 0)

    }

    override fun onConnectionError() {
        //TODO: show connection error
    }


    override fun onTimeout() {
        hideLoading()
    }


    override val isNetworkConnected: Boolean
        get() = true//CommonUtils.isNetworkAvailable(requireContext())


    override fun onDetach() {
        super.onDetach()
        viewModel.destroy()
    }

    override fun onStop() {
        super.onStop()
        hideLoading()
    }
}
