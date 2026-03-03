package com.cloudtenlabs.helloblue.ui.signin

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.updateLayoutParams
import androidx.viewpager.widget.PagerAdapter
import androidx.viewpager.widget.ViewPager
import com.cloudtenlabs.helloblue.R
import com.cloudtenlabs.helloblue.common.CommonUtils
import com.cloudtenlabs.helloblue.databinding.ActivityOnboardBinding

class OnboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOnboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initUI()
    }

    private fun initUI(){
        binding.btnContinue.setOnClickListener {
            startActivity(Intent(this,LoginActivity::class.java))
        }
        binding.viewPager.adapter = LandingAdapter()
        binding.viewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                when (position){
                    0-> {
                        binding.indicator.updateLayoutParams<ConstraintLayout.LayoutParams> {
                            leftMargin = 0
                        }
                    }
                    1-> {
                        binding.indicator.updateLayoutParams<ConstraintLayout.LayoutParams> {
                            leftMargin = CommonUtils.dpToPx(50)
                        }
                    }
                    else-> {
                        binding.indicator.updateLayoutParams<ConstraintLayout.LayoutParams> {
                            leftMargin = CommonUtils.dpToPx(100)
                        }
                    }
                }
            }

            override fun onPageScrollStateChanged(state: Int) {
            }

        })
    }

    inner class LandingAdapter internal constructor() :
        PagerAdapter() {
        @SuppressLint("SetTextI18n")
        override fun instantiateItem(collection: ViewGroup, position: Int): Any {
            val inflater = LayoutInflater.from(this@OnboardActivity)
            val layout: View = inflater.inflate(R.layout.item_landing, collection, false)
            val title = layout.findViewById<TextView>(R.id.title)
            val img = layout.findViewById<ImageView>(R.id.img)
            val desc = layout.findViewById<TextView>(R.id.desc)
            when(position){
                0->{
                    title.text = "Start"
                    desc.text = "Let's say you are in a hurry and you need to be connected to certain customer service. Start the app and tap the blue mic button"
                    img.setImageResource(R.drawable.img_tutorial_one)
                }
                1->{
                    title.text = "Search"
                    desc.text = "Say the company's name you wish to reach. And within seconds, it matches a record in helloblue's database of thousands of businesses"
                    img.setImageResource(R.drawable.img_tutorial_two)
                }
                else->{
                    title.text = "Connected"
                    desc.text = "You'll then be routed to the named business, via phone. If the company has no phone support, It'll be routed via email or URL"
                    img.setImageResource(R.drawable.img_tutorial_three)
                }
            }
            collection.addView(layout)
            return layout
        }

        override fun getCount(): Int {
            return 3
        }

        override fun isViewFromObject(view: View, o: Any): Boolean {
            return view === o
        }

        override fun destroyItem(collection: ViewGroup, position: Int, view: Any) {
            collection.removeView(view as View)
        }
    }

    @Deprecated("Deprecated in Java")
    @SuppressLint("MissingSuperCall")
    override fun onBackPressed() {
    }
}