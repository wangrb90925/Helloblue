package com.cloudtenlabs.helloblue.ui.signin

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.cloudtenlabs.helloblue.BR
import com.cloudtenlabs.helloblue.R
import com.cloudtenlabs.helloblue.databinding.ActivityLoginBinding
import com.cloudtenlabs.helloblue.ui.base.BaseActivity
import com.cloudtenlabs.helloblue.ui.main.MainActivity
import com.google.android.material.snackbar.Snackbar

class LoginActivity : BaseActivity<ActivityLoginBinding,LoginViewModel>() {

    override val bindingVariable: Int
        get() = BR.viewModel
    override val layoutId: Int
        get() = R.layout.activity_login
    override val viewModel: LoginViewModel
        get() = ViewModelProvider(this).get(LoginViewModel::class.java)

    private lateinit var binding:ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        binding.setVariable(BR.viewModel,viewModel)
        setContentView(binding.root)

        initUI()
        observeEvent()
    }

    private fun initUI(){
        binding.eye.setOnClickListener {
            viewModel.updatePasswordMask()
        }
        binding.forgot.setOnClickListener {
            startActivity(Intent(this,ForgotActivity::class.java))
        }
        binding.signup.setOnClickListener {
            startActivity(Intent(this,SignupActivity::class.java))
        }
        binding.login.setOnClickListener {
            viewModel.login()
        }
    }

    private fun observeEvent(){
        viewModel.isLoading.observe(
            this,
        ) {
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
                startActivity(Intent(this, MainActivity::class.java))
                overridePendingTransition(R.anim.fade_in,R.anim.fade_out)
            }
        }
    }

//    override fun onBackPressed() {
//    }
}