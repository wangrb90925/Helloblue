package com.cloudtenlabs.helloblue.ui.signin

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.lifecycle.ViewModelProvider
import com.cloudtenlabs.helloblue.BR
import com.cloudtenlabs.helloblue.R
import com.cloudtenlabs.helloblue.common.CommonUtils
import com.cloudtenlabs.helloblue.databinding.ActivityAuthBinding
import com.cloudtenlabs.helloblue.ui.base.BaseActivity
import com.cloudtenlabs.helloblue.ui.main.MainActivity
import com.google.android.material.snackbar.Snackbar

class AuthActivity : BaseActivity<ActivityAuthBinding,AuthViewModel>() {

    override val bindingVariable: Int
        get() = BR.viewModel
    override val layoutId: Int
        get() = R.layout.activity_auth
    override val viewModel: AuthViewModel
        get() = ViewModelProvider(this).get(AuthViewModel::class.java)

    private lateinit var binding: ActivityAuthBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        observeEvent()
        viewModel.checkLoginStatus()
    }

    override fun onResume() {
        super.onResume()

        animateLogo()
    }

    private fun animateLogo(){
        val animation = AnimatorSet()
        val translateY = ObjectAnimator.ofFloat(binding.cl,"translationY",-CommonUtils.dpToPx(50).toFloat())
        translateY.duration = 1000
        val alphaAnimation = ObjectAnimator.ofFloat(binding.cl, "alpha", 0f,1f)
        alphaAnimation.duration = 1000
        animation.playTogether(translateY,alphaAnimation)
        animation.addListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(animation: Animator) {
            }

            override fun onAnimationEnd(animation: Animator) {
                viewModel.isAnimationCompleted = true
            }

            override fun onAnimationCancel(animation: Animator) {
            }

            override fun onAnimationRepeat(animation: Animator) {
            }

        })
        animation.start()
    }

    private fun goOnboard(){
        Handler(mainLooper).postDelayed({
            startActivity(Intent(this,OnboardActivity::class.java))
        },1500)
        //startActivity(Intent(this,OnboardActivity::class.java))
    }

    private fun goMain(){
        startActivity(Intent(this,MainActivity::class.java))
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

        viewModel.navigation.observe(this){
            if (it == "onboard"){
                goOnboard()
            }else if (it == "main"){
                goMain()
            }
        }
    }

    @Deprecated("Deprecated in Java")
    @SuppressLint("MissingSuperCall")
    override fun onBackPressed() {
    }
}