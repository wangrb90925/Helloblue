package com.cloudtenlabs.helloblue.common

import android.annotation.SuppressLint
import android.content.Context
import android.text.TextUtils
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import io.github.rupinderjeet.kprogresshud.KProgressHUD


class DialogUtils private constructor() {

    init {
        throw AssertionError()
    }

    companion object {

        fun showLoading(context: Context): KProgressHUD {
            return showLoading(context, null, false)
        }

        fun showLoading(context: Context, isCancelable: Boolean): KProgressHUD {
            return showLoading(context, null, isCancelable)
        }

        fun showLoading(context: Context, message: String): KProgressHUD {
            return showLoading(context, message, false)
        }

        fun showLoading(context: Context, @StringRes message: Int): KProgressHUD {
            return showLoading(context, context.getString(message), false)
        }

        fun showLoading(
                context: Context,
                @StringRes message: Int,
                isCancelable: Boolean
        ): KProgressHUD {
            return showLoading(context, context.getString(message), isCancelable)
        }

        @SuppressLint("InflateParams")
        private fun showLoading(
                context: Context,
                message: String?,
                isCancelable: Boolean
        ): KProgressHUD {
            val progressDialog = KProgressHUD(context)
            progressDialog.setCancellable(isCancelable)
            if (message != null)
                progressDialog.setLabel(message)
            progressDialog.show()
            return progressDialog
        }

        fun getAlertDialog(
                context: Context,
                message: String
        ): AlertDialog.Builder {
            return getAlertDialog(context, "", message, false)
        }

        fun getAlertDialog(
                context: Context,
                @StringRes message: Int
        ): AlertDialog.Builder {
            return getAlertDialog(context, "", context.getString(message), false)
        }

        fun getAlertDialog(
                context: Context,
                message: String,
                isCancelable: Boolean
        ): AlertDialog.Builder {
            return getAlertDialog(context, "", message, isCancelable)
        }

        fun getAlertDialog(
                context: Context,
                @StringRes message: Int,
                isCancelable: Boolean
        ): AlertDialog.Builder {
            return getAlertDialog(context, "", context.getString(message), isCancelable)
        }

        fun getAlertDialog(
                context: Context,
                @StringRes title: Int,
                @StringRes message: Int,
                isCancelable: Boolean
        ): AlertDialog.Builder {
            return getAlertDialog(
                    context,
                    context.getString(title),
                    context.getString(message),
                    isCancelable
            )
        }

        private fun getAlertDialog(
                context: Context,
                title: String,
                message: String,
                isCancelable: Boolean
        ): AlertDialog.Builder {
            val builder = AlertDialog.Builder(context)
            if (!TextUtils.isEmpty(title)) {
                builder.setTitle(title)
            }
            builder.setMessage(message)
            builder.setCancelable(isCancelable)
            builder.setPositiveButton("OK"
            ) { dialog, _ -> dialog.dismiss() }
            return builder
        }


    }

}