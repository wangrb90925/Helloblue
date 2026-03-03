package com.cloudtenlabs.helloblue.ui.main

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.cloudtenlabs.helloblue.BR
import com.cloudtenlabs.helloblue.R
import com.cloudtenlabs.helloblue.databinding.FragmentChangePasswordBinding
import com.cloudtenlabs.helloblue.ui.base.BaseFragment
import com.google.android.material.snackbar.Snackbar

class ChangePasswordFragment : BaseFragment<FragmentChangePasswordBinding,ChangePasswordViewModel>() {

    override val bindingVariable: Int
        get() = BR.viewModel
    override val layoutId: Int
        get() = R.layout.fragment_change_password
    override val viewModel: ChangePasswordViewModel
        get() = ViewModelProvider(this).get(ChangePasswordViewModel::class.java)
    private lateinit var binding: FragmentChangePasswordBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentChangePasswordBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.setVariable(BR.viewModel,viewModel)
        initUI()
        observeEvent()
        Handler(Looper.getMainLooper()).postDelayed({
            (requireActivity() as MainActivity).closeMenu()
        },100)
    }

    private fun initUI(){
        binding.back.setOnClickListener { findNavController().popBackStack() }
        binding.eye1.setOnClickListener { viewModel.updatePasswordMask1() }
        binding.eye2.setOnClickListener { viewModel.updatePasswordMask2() }
        binding.eye3.setOnClickListener { viewModel.updatePasswordMask3() }
        binding.save.setOnClickListener {
            viewModel.save()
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
                    "You have successfully changed your password!",
                    Snackbar.LENGTH_LONG
                ).show()
                viewModel.clear()
            }
        }
    }

}