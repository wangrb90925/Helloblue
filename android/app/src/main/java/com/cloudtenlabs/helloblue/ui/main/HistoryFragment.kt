package com.cloudtenlabs.helloblue.ui.main

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cloudtenlabs.helloblue.BR
import com.cloudtenlabs.helloblue.R
import com.cloudtenlabs.helloblue.common.CommonUtils
import com.cloudtenlabs.helloblue.common.Constant
import com.cloudtenlabs.helloblue.databinding.FragmentHistoryBinding
import com.cloudtenlabs.helloblue.databinding.ItemHistoryBinding
import com.cloudtenlabs.helloblue.databinding.ItemLoadingBinding
import com.cloudtenlabs.helloblue.libraries.spotlight.Spotlight
import com.cloudtenlabs.helloblue.libraries.spotlight.Target
import com.cloudtenlabs.helloblue.libraries.spotlight.shape.Circle
import com.cloudtenlabs.helloblue.libraries.spotlight.shape.RoundedRectangle
import com.cloudtenlabs.helloblue.model.History
import com.cloudtenlabs.helloblue.ui.base.BaseFragment
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat

class HistoryFragment : BaseFragment<FragmentHistoryBinding,HistoryViewModel>() {

    override val bindingVariable: Int
        get() = BR.viewModel
    override val layoutId: Int
        get() = R.layout.fragment_history
    override val viewModel: HistoryViewModel
        get() = ViewModelProvider(this).get(HistoryViewModel::class.java)
    private lateinit var binding: FragmentHistoryBinding

    private var adapter = Adapter(arrayListOf())
    private var loading = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentHistoryBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.setVariable(BR.viewModel,viewModel)
        initUI()
        observeEvent()
        Handler(Looper.getMainLooper()).postDelayed({
            (requireActivity() as MainActivity).closeMenu()
        }, 100)
    }

    private fun initUI(){
        binding.back.setOnClickListener { findNavController().popBackStack() }
        binding.swipeContainer.setOnRefreshListener {
            viewModel.reload()
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val pastVisiblesItems = layoutManager.findFirstVisibleItemPosition()
                if ((visibleItemCount + pastVisiblesItems) >= totalItemCount && viewModel.hasMoreRows && !loading) {
                    viewModel.loadHistory(adapter.dataList.size)
                }
            }
        })
        viewModel.reload()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun observeEvent() {
        viewModel.isLoading.observe(viewLifecycleOwner) {
            when (it) {
                0 -> loading = false
                1 -> loading = true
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

        viewModel.companyResponse.observe(viewLifecycleOwner){event->
            event.getContentIfNotHandled()?.let {
                if (it.isNotEmpty()) binding.empty.visibility = View.GONE
                else binding.empty.visibility = View.VISIBLE
                binding.swipeContainer.isRefreshing = false

                adapter.dataList = it
                adapter.notifyDataSetChanged()
            }
        }

        viewModel.isProgressing.observe(viewLifecycleOwner){event->
            event.getContentIfNotHandled()?.let {
                when (it) {
                    0 -> hideLoading()
                    1 -> showLoading()
                }
            }
        }
    }

    inner class Adapter(var dataList: List<History>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        inner class ItemLoadingViewHolder(val binding: ItemLoadingBinding) : RecyclerView.ViewHolder(binding.root)
        inner class ItemHistoryViewHolder(val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root)

        @SuppressLint("SimpleDateFormat")
        val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        @SuppressLint("SimpleDateFormat")
        val displayFormat = SimpleDateFormat("E, d MMM yyyy HH:mm a")

        override fun onBindViewHolder(cell: RecyclerView.ViewHolder, position: Int) {
            val viewType = getItemViewType(position)
            if (viewType == Type.LOADING.ordinal){
                cell as? CompanyFragment.Adapter.ItemLoadingViewHolder
            } else {
                val holder = cell as? ItemHistoryViewHolder

                holder?.also{itemView ->
                    if (!(viewModel.hasMoreRows && position == dataList.size)){
                        val company = dataList[position].company
                        Glide.with(requireActivity()).load(Constant.BASE_URL + "uploads/${company.phone}").placeholder(R.drawable.img_business).into(itemView.binding.image)
                        itemView.binding.name.text = company.name
                        itemView.binding.email.text = company.email ?:"N/A"
                        itemView.binding.link.text = company.url ?:"N/A"
                        itemView.binding.phone.text = company.phone ?:"N/A"
                        itemView.binding.like.setImageResource(if (company.favoriteId == null) R.drawable.icon_heart_normal else R.drawable.icon_heart_selected)
                        itemView.binding.time.text =
                            timeFormat.parse(dataList[position].createdAt)
                                ?.let { displayFormat.format(it) }
                        itemView.binding.like.setOnClickListener {
                            if (company.favoriteId == null) viewModel.favoriteCompany(company.id)
                            else viewModel.unfavoriteCompany(company.id,company.favoriteId!!)
                        }
                        itemView.binding.delete.setOnClickListener {
                            viewModel.delete(dataList[position].id)
                        }
                        itemView.binding.email.setOnClickListener {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_EMAIL, arrayOf(company.email ?:"")) // recipients
                            }
                            try {
                                startActivity(intent)
                            }catch (e: ActivityNotFoundException){
                                Snackbar.make(
                                    requireActivity().findViewById(android.R.id.content),
                                    "The email address is not valid.",
                                    Snackbar.LENGTH_LONG
                                ).show()
                            }
                        }
                        itemView.binding.link.setOnClickListener {
                            Uri.parse(company.url ?:"")?.let { webpage ->
                                val intent = Intent(Intent.ACTION_VIEW, webpage)
                                try {
                                    startActivity(intent)
                                }catch (e: ActivityNotFoundException){
                                    Snackbar.make(
                                        requireActivity().findViewById(android.R.id.content),
                                        "The website url is not valid.",
                                        Snackbar.LENGTH_LONG
                                    ).show()
                                }
                            }?:Snackbar.make(
                                requireActivity().findViewById(android.R.id.content),
                                "The website url is not valid.",
                                Snackbar.LENGTH_LONG
                            ).show()
                        }
                        itemView.binding.phone.setOnClickListener {
                            Uri.parse("tel:${company.phone}")?.let { uri ->
                                val callIntent = Intent(Intent.ACTION_VIEW,uri)
                                try {
                                    startActivity(callIntent)
                                    viewModel.addHistory(company.id)
                                }catch (e: ActivityNotFoundException){
                                    Snackbar.make(
                                        requireActivity().findViewById(android.R.id.content),
                                        "The phone number is not valid.",
                                        Snackbar.LENGTH_LONG
                                    ).show()
                                }
                            }?:Snackbar.make(
                                requireActivity().findViewById(android.R.id.content),
                                "The phone number is not valid.",
                                Snackbar.LENGTH_LONG
                            ).show()

                        }

                        if (position == 0){
                            itemView.binding.like.post {
                                if (!CommonUtils.getBoolean("COMPANY_TUTORIAL")){
                                    val target = Target.Builder()
                                        .setAnchor(itemView.binding.like)
                                        .setShape(Circle(radius = CommonUtils.dpToPx(15).toFloat(),text = "Add to favorites"))
                                        .build()
                                    val target1 = Target.Builder()
                                        .setAnchor(itemView.binding.phone)
                                        .setShape(RoundedRectangle(width = itemView.binding.phone.width.toFloat(),height = itemView.binding.phone.height.toFloat(),radius = 0f,text = "Call Phone"))
                                        .build()
                                    val target2 = Target.Builder()
                                        .setAnchor(itemView.binding.email)
                                        .setShape(RoundedRectangle(width = itemView.binding.email.width.toFloat(),height = itemView.binding.email.height.toFloat(),radius = 0f,text = "Send email"))
                                        .build()
                                    val target3 = Target.Builder()
                                        .setAnchor(itemView.binding.link)
                                        .setShape(RoundedRectangle(width = itemView.binding.link.width.toFloat(),height = itemView.binding.link.height.toFloat(),radius = 0f,text = "Visit website"))
                                        .build()
                                    val spotlight = Spotlight.Builder(requireActivity())
                                        .setTargets(target,target1,target2,target3)
                                        .setBackgroundColor(Color.argb(200, 0, 0, 0))
                                        .setDuration(1000L)
                                        .setDisplayAll(true)
                                        .setAnimation(DecelerateInterpolator(2f))
                                        .build()
                                    spotlight.start()
                                    CommonUtils.saveBooleanValue("COMPANY_TUTORIAL",true)
                                }
                            }
                        }
                    }
                }
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return if (viewType == Type.LOADING.ordinal){
                val binding = ItemLoadingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                ItemLoadingViewHolder(binding)
            } else {
                val binding = ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                ItemHistoryViewHolder(binding)
            }
        }

        override fun getItemViewType(position: Int): Int {
            return if (viewModel.hasMoreRows && position == dataList.size) Type.LOADING.ordinal
            else Type.BODY.ordinal
        }

        override fun getItemCount(): Int {
            return if (viewModel.hasMoreRows) dataList.size + 1 else dataList.size
        }

    }
}