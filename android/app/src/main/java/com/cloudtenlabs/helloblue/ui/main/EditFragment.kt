package com.cloudtenlabs.helloblue.ui.main

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.cloudtenlabs.helloblue.BR
import com.cloudtenlabs.helloblue.R
import com.cloudtenlabs.helloblue.common.CommonUtils
import com.cloudtenlabs.helloblue.common.Constant
import com.cloudtenlabs.helloblue.common.ImageCaptureUtils
import com.cloudtenlabs.helloblue.databinding.FragmentEditBinding
import com.cloudtenlabs.helloblue.ui.base.BaseFragment
import com.google.android.material.snackbar.Snackbar
import rxpermissions2.RxPermissions
import java.io.File

@Suppress("DEPRECATION")
class EditFragment : BaseFragment<FragmentEditBinding,EditViewModel>() {

    override val bindingVariable: Int
        get() = BR.viewModel
    override val layoutId: Int
        get() = R.layout.fragment_edit
    override val viewModel: EditViewModel
        get() = ViewModelProvider(this)[EditViewModel::class.java]
    private lateinit var binding: FragmentEditBinding

    private var capturedImage: File? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentEditBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.setVariable(BR.viewModel,viewModel)
        initUI()
        observeEvent()
        viewModel.bindValue()
        Handler(Looper.getMainLooper()).postDelayed({
            (requireActivity() as MainActivity).closeMenu()
        },100)
    }

    @SuppressLint("CheckResult")
    private fun initUI(){
        binding.back.setOnClickListener { findNavController().popBackStack() }
        Glide.with(requireContext()).load(Constant.BASE_URL + "uploads/${CommonUtils.getUser().photo}").placeholder(R.drawable.img_photo_placeholder).into(binding.avatar)
        binding.edit.setOnClickListener {
            val builder = AlertDialog.Builder(requireActivity())
            builder.setTitle(null)
            val animals = arrayOf("Take Picture", "From Library")
            builder.setItems(animals) { _, which ->
                when (which) {
                    0->{
                        RxPermissions(this)
                            .request(android.Manifest.permission.CAMERA)
                            .subscribe({ granted ->
                                if (granted) {
                                    capturedImage = ImageCaptureUtils.sendTakePictureIntent(this,requireActivity(),ImageCaptureUtils.TAKE_PICTURE_REQUEST_CODE
                                    )
                                } else {
                                    Snackbar.make(requireActivity().findViewById(android.R.id.content),"Permission is required", Snackbar.LENGTH_LONG).show()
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
                                    Snackbar.make(requireActivity().findViewById(android.R.id.content),"Permission is required", Snackbar.LENGTH_LONG).show()
                                }
                            }, {

                            })
                    }
                }
            }
            val dialog = builder.create()
            dialog.show()
        }
        binding.save.setOnClickListener {
            viewModel.save(capturedImage)
        }
    }

    private fun observeEvent() {
        viewModel.isLoading.observe(viewLifecycleOwner) {
            when (it) {
                0 -> hideLoading()
                1 -> showLoading()
            }
        }

        viewModel.apiErrorResponse.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                Snackbar.make(
                    requireActivity().findViewById(android.R.id.content),
                    "${it.message} ${it.error}",
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }

        viewModel.response.observe(viewLifecycleOwner){
            if (it == "success"){
                Snackbar.make(
                    requireActivity().findViewById(android.R.id.content),
                    "You have successfully changed your profile!",
                    Snackbar.LENGTH_LONG
                ).show()
                (requireActivity() as MainActivity).updateProfile()
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ImageCaptureUtils.TAKE_PICTURE_REQUEST_CODE && resultCode == Activity.RESULT_OK){
            Glide.with(this)
                .load(capturedImage)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .skipMemoryCache(true)
                .into(binding.avatar)
        }
        if (requestCode == ImageCaptureUtils.REQUEST_IMAGE_CAPTURE && resultCode == Activity.RESULT_OK){
            data?.data?.let { uri ->
                capturedImage = ImageCaptureUtils.getFileFromContentUri(requireContext(), uri)
                Glide.with(this)
                    .load(capturedImage)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .skipMemoryCache(true)
                    .into(binding.avatar)
            }
        }
    }
}