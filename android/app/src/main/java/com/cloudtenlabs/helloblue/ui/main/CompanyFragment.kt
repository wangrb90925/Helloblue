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
import com.cloudtenlabs.helloblue.databinding.FragmentCompanyBinding
import com.cloudtenlabs.helloblue.databinding.ItemCompanyBinding
import com.cloudtenlabs.helloblue.databinding.ItemLoadingBinding
import com.cloudtenlabs.helloblue.libraries.spotlight.Spotlight
import com.cloudtenlabs.helloblue.libraries.spotlight.Target
import com.cloudtenlabs.helloblue.libraries.spotlight.shape.Circle
import com.cloudtenlabs.helloblue.libraries.spotlight.shape.RoundedRectangle
import com.cloudtenlabs.helloblue.model.Company
import com.cloudtenlabs.helloblue.ui.base.BaseFragment
import com.google.android.material.snackbar.Snackbar

enum class Type {
    BODY,
    LOADING
}

class CompanyFragment : BaseFragment<FragmentCompanyBinding,CompanyViewModel>() {

    override val bindingVariable: Int
        get() = BR.viewModel
    override val layoutId: Int
        get() = R.layout.fragment_company
    override val viewModel: CompanyViewModel
        get() = ViewModelProvider(this).get(CompanyViewModel::class.java)
    private lateinit var binding: FragmentCompanyBinding

    private var fromHome = false
    private var adapter = Adapter(arrayListOf())
    private var loading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        fromHome = true
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentCompanyBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.setVariable(BR.viewModel,viewModel)
        initUI()
        observeEvent()
        if(fromHome) {
            Handler(Looper.getMainLooper()).postDelayed({
                (requireActivity() as MainActivity).closeMenu()
            }, 100)
        }
    }

    private fun initUI(){
        binding.back.setOnClickListener { findNavController().popBackStack() }
        binding.swipeContainer.setOnRefreshListener {
            viewModel.reload()
        }
        binding.addNew.setOnClickListener {
            findNavController().navigate(R.id.add_new)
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
                    viewModel.loadCompanies(adapter.dataList.size)
                }
            }
        })
        viewModel.reload()
    }

    inner class Adapter(var dataList: List<Company>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        inner class ItemLoadingViewHolder(val binding: ItemLoadingBinding) : RecyclerView.ViewHolder(binding.root)
        inner class ItemCompanyViewHolder(val binding: ItemCompanyBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return if (viewType == Type.LOADING.ordinal){
                val binding = ItemLoadingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                ItemLoadingViewHolder(binding)
            } else {
                val binding = ItemCompanyBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                ItemCompanyViewHolder(binding)
            }
        }

        override fun onBindViewHolder(cell: RecyclerView.ViewHolder, position: Int) {
            val viewType = getItemViewType(position)
            if (viewType == Type.LOADING.ordinal){
                cell as? ItemLoadingViewHolder
            } else {
                val holder = cell as? ItemCompanyViewHolder
                if (!(viewModel.hasMoreRows && position == dataList.size)){
                    val company = dataList[position]

                    holder?.also{itemView ->
                        Glide.with(requireActivity()).load(Constant.BASE_URL + "uploads/${company.photo}").placeholder(R.drawable.img_business).into(itemView.binding.image)

                        itemView.binding.name.text = company.name
                        itemView.binding.email.text = company.email ?:"N/A"
                        itemView.binding.link.text = company.url ?:"N/A"
                        itemView.binding.phone.text = company.phone ?:"N/A"
                        itemView.binding.like.setImageResource(if (company.favoriteId == null) R.drawable.icon_heart_normal else R.drawable.icon_heart_selected)
                        itemView.binding.like.setOnClickListener {
                            if (company.favoriteId == null) viewModel.favoriteCompany(company.id)
                            else viewModel.unfavoriteCompany(company.id,company.favoriteId!!)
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
                            binding.like1.post {
                                if (!CommonUtils.getBoolean("COMPANY_TUTORIAL")){
                                    val target = Target.Builder()
                                        .setAnchor(binding.like1)
                                        .setShape(Circle(radius = CommonUtils.dpToPx(15).toFloat(),text = "Add to favorites"))
                                        .build()
                                    val target1 = Target.Builder()
                                        .setAnchor(binding.phone1)
                                        .setShape(RoundedRectangle(width = binding.phone1.width.toFloat(),height = binding.phone1.height.toFloat(),radius = 0f,text = "Call Phone"))
                                        .build()
                                    val target2 = Target.Builder()
                                        .setAnchor(binding.email1)
                                        .setShape(RoundedRectangle(width = binding.email1.width.toFloat(),height = binding.email1.height.toFloat(),radius = 0f,text = "Send email"))
                                        .build()
                                    val target3 = Target.Builder()
                                        .setAnchor(binding.link1)
                                        .setShape(RoundedRectangle(width = binding.link1.width.toFloat(),height = binding.link1.height.toFloat(),radius = 0f,text = "Visit website"))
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

        override fun getItemViewType(position: Int): Int {
            return if (viewModel.hasMoreRows && position == dataList.size) Type.LOADING.ordinal
            else Type.BODY.ordinal
        }

        override fun getItemCount(): Int {
            return if (viewModel.hasMoreRows) dataList.size + 1 else dataList.size
        }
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
}