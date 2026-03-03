package com.cloudtenlabs.helloblue.ui.main

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.DisplayMetrics
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import com.bumptech.glide.Glide
import com.cloudtenlabs.helloblue.R
import com.cloudtenlabs.helloblue.common.CommonUtils
import com.cloudtenlabs.helloblue.common.Constant
import com.cloudtenlabs.helloblue.databinding.ActivityMainBinding
import com.cloudtenlabs.helloblue.databinding.MenuBinding
import com.cloudtenlabs.helloblue.ui.signin.LoginActivity
import slidingrootnav.SlideGravity
import slidingrootnav.SlidingRootNav
import slidingrootnav.SlidingRootNavBuilder

@Suppress("DEPRECATION")
class MainActivity : AppCompatActivity() {

    private var slidingRootNav: SlidingRootNav? = null
    private lateinit var binding: ActivityMainBinding
    private lateinit var menuBinding: MenuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        menuBinding = MenuBinding.inflate(layoutInflater)

        setContentView(binding.root)

        initUI()
    }

    @SuppressLint("SetTextI18n")
    private fun initUI(){

        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)

        slidingRootNav = SlidingRootNavBuilder(this)
            .withDragDistancePx(displayMetrics.widthPixels)
            .withRootViewScale(1.0f)
            .withGravity(SlideGravity.RIGHT)
            .withRootViewElevation(10)
            .withMenuOpened(false)
            .withContentClickableWhenMenuOpened(false)
            .withMenuView(menuBinding.root)
            .inject()

        menuBinding.closeMenu.setOnClickListener {
            slidingRootNav?.closeMenu(true)
        }
        menuBinding.name.text = CommonUtils.getUser().firstName + " " + CommonUtils.getUser().lastName
        Glide.with(this).load(Constant.BASE_URL + "uploads/${CommonUtils.getUser().photo}").placeholder(R.drawable.img_photo_placeholder).into(menuBinding.avatar)

        menuBinding.llEdit.setOnClickListener{
            binding.navHostFragment.findNavController().navigate(R.id.edit)
        }
        menuBinding.llChange.setOnClickListener{
            binding.navHostFragment.findNavController().navigate(R.id.change_password)
        }
        menuBinding.llCompany.setOnClickListener {
            binding.navHostFragment.findNavController().navigate(R.id.company)
        }
        menuBinding.llFav.setOnClickListener {
            binding.navHostFragment.findNavController().navigate(R.id.favorite)
        }
        menuBinding.llHistory.setOnClickListener {
            binding.navHostFragment.findNavController().navigate(R.id.history)
        }
        menuBinding.llPrivacy.setOnClickListener {
            binding.navHostFragment.findNavController().navigate(R.id.privacy)
        }
        menuBinding.llLogout.setOnClickListener {
            CommonUtils.saveEmailandPassword("","")
            startActivity(Intent(this,LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            })
            overridePendingTransition(R.anim.fade_in,R.anim.fade_out)
        }
    }

    @SuppressLint("SetTextI18n")
    fun updateProfile(){
        menuBinding.name.text = CommonUtils.getUser().firstName + " " + CommonUtils.getUser().lastName
        Glide.with(this).load(Constant.BASE_URL + "uploads/${CommonUtils.getUser().photo}").placeholder(R.drawable.img_photo_placeholder).into(menuBinding.avatar)
    }

    fun openMenu(){
        slidingRootNav?.openMenu(true)
    }

    fun closeMenu(){
        slidingRootNav?.closeMenu(true)
    }

    @SuppressLint("MissingSuperCall")
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
    }
}