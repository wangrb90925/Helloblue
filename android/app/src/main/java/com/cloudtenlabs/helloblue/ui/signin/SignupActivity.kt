package com.cloudtenlabs.helloblue.ui.signin

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.cloudtenlabs.helloblue.BR
import com.cloudtenlabs.helloblue.R
import com.cloudtenlabs.helloblue.common.ImageCaptureUtils
import com.cloudtenlabs.helloblue.common.ImageCaptureUtils.TAKE_PICTURE_REQUEST_CODE
import com.cloudtenlabs.helloblue.databinding.ActivitySignupBinding
import com.cloudtenlabs.helloblue.ui.base.BaseActivity
import com.cloudtenlabs.helloblue.ui.main.MainActivity
import com.google.android.material.snackbar.Snackbar
import rxpermissions2.RxPermissions
import java.io.File

@Suppress("DEPRECATION")
class SignupActivity : BaseActivity<ActivitySignupBinding,SignupViewModel>() {

    override val bindingVariable: Int
        get() = BR.viewModel
    override val layoutId: Int
        get() = R.layout.activity_signup
    override val viewModel: SignupViewModel
        get() = ViewModelProvider(this).get(SignupViewModel::class.java)

    private var capturedImage: File? = null

    private lateinit var binding:ActivitySignupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        binding.setVariable(BR.viewModel,viewModel)
        setContentView(binding.root)
//        viewDataBinding?.setVariable(BR.viewModel,viewModel)
        initUI()
        observeEvent()
    }

    @SuppressLint("CheckResult")
    private fun initUI(){
        binding.back.setOnClickListener { finish() }
        binding.edit.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle(null)
            val animals = arrayOf("Take Picture", "From Library")
            builder.setItems(animals) { _, which ->
                when (which) {
                    0->{
                        RxPermissions(this)
                            .request(android.Manifest.permission.CAMERA)
                            .subscribe({ granted ->
                                if (granted) {
                                    capturedImage = ImageCaptureUtils.sendTakePictureIntent(this,TAKE_PICTURE_REQUEST_CODE)
                                } else {
                                    Snackbar.make(findViewById(android.R.id.content),"Permission is required", Snackbar.LENGTH_LONG).show()
                                }
                            }, {

                            })
                    }
                    1 -> {
                        RxPermissions(this)
                            .request(android.Manifest.permission.READ_EXTERNAL_STORAGE)
                            .subscribe({ granted ->
                                if (granted) {
                                    ImageCaptureUtils.startGallerySelection(this)
                                } else {
                                    Snackbar.make(findViewById(android.R.id.content),"Permission is required", Snackbar.LENGTH_LONG).show()
                                }
                            }, {

                            })
                    }
                }
            }
            val dialog = builder.create()
            dialog.show()
        }
        binding.eye.setOnClickListener { viewModel.updatePasswordMask() }
        binding.signup.setOnClickListener {
            viewModel.signup(capturedImage)
        }
        binding.login.setOnClickListener { finish() }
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
                startActivity(Intent(this,MainActivity::class.java))
                overridePendingTransition(R.anim.fade_in,R.anim.fade_out)
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == TAKE_PICTURE_REQUEST_CODE && resultCode == Activity.RESULT_OK){
            Glide.with(this)
                .load(capturedImage)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .skipMemoryCache(true)
                .into(binding.avatar)
        }
        if (requestCode == ImageCaptureUtils.REQUEST_IMAGE_CAPTURE && resultCode == Activity.RESULT_OK){
            data?.data?.let { uri ->
                capturedImage = ImageCaptureUtils.getFileFromContentUri(this, uri)
                Glide.with(this)
                    .load(capturedImage)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .skipMemoryCache(true)
                    .into(binding.avatar)
            }
        }
    }
}