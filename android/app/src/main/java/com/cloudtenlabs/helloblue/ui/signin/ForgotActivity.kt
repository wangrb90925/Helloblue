package com.cloudtenlabs.helloblue.ui.signin

import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.cloudtenlabs.helloblue.BR
import com.cloudtenlabs.helloblue.R
import com.cloudtenlabs.helloblue.databinding.ActivityForgotBinding
import com.cloudtenlabs.helloblue.ui.base.BaseActivity
import com.google.android.material.snackbar.Snackbar

class ForgotActivity : BaseActivity<ActivityForgotBinding,ForgotViewModel>() {

    override val bindingVariable: Int
        get() = BR.viewModel
    override val layoutId: Int
        get() = R.layout.activity_forgot
    override val viewModel: ForgotViewModel
        get() = ViewModelProvider(this).get(ForgotViewModel::class.java)

    private lateinit var binding: ActivityForgotBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotBinding.inflate(layoutInflater)
        binding.setVariable(BR.viewModel, viewModel)
        setContentView(binding.root)
//        viewDataBinding?.setVariable(BR.viewModel,viewModel)

        initUI()
        observeEvent()
    }

    private fun initUI(){
        binding.back.setOnClickListener { finish() }
        binding.send.setOnClickListener { viewModel.forgot() }
        binding.resend.setOnClickListener { viewModel.forgot() }
    }

    private fun observeEvent() {
        viewModel.isLoading.observe(this) {
            when (it) {
                0 -> hideLoading()
                1 -> showLoading()
            }
        }

        viewModel.apiErrorResponse.observe(this) { event ->
            event.getContentIfNotHandled()?.let {
                Snackbar.make(
                    findViewById(android.R.id.content),
                    "${it.message} ${it.error}",
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }

        viewModel.response.observe(this){
            if (it == "success"){
                Snackbar.make(
                    findViewById(android.R.id.content),
                    "We've sent you an email with instructions to reset your password.",
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }
}