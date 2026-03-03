package com.cloudtenlabs.helloblue.ui.main

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color.argb
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import com.cloudtenlabs.helloblue.BR
import com.cloudtenlabs.helloblue.R
import com.cloudtenlabs.helloblue.common.CommonUtils
import com.cloudtenlabs.helloblue.databinding.FragmentHomeBinding
import com.cloudtenlabs.helloblue.libraries.spotlight.Spotlight
import com.cloudtenlabs.helloblue.libraries.spotlight.Target
import com.cloudtenlabs.helloblue.libraries.spotlight.shape.Circle
import com.cloudtenlabs.helloblue.model.Company
import com.cloudtenlabs.helloblue.ui.base.BaseFragment
import com.google.android.material.snackbar.Snackbar
import rxpermissions2.RxPermissions

class HomeFragment : BaseFragment<FragmentHomeBinding,HomeViewModel>() {

    override val bindingVariable: Int
        get() = BR.viewModel
    override val layoutId: Int
        get() = R.layout.fragment_home
    override val viewModel: HomeViewModel
        get() = ViewModelProvider(this).get(HomeViewModel::class.java)
    private lateinit var binding: FragmentHomeBinding

    private lateinit var speech: SpeechRecognizer
    private lateinit var recognizerIntent: Intent

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentHomeBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initUI()
        observeEvent()
    }

    @SuppressLint("SetTextI18n")
    private fun initUI(){
        binding.menu.setOnClickListener {
            (requireActivity() as MainActivity).openMenu()
        }
        binding.hello.text = "hello\n${CommonUtils.getUser().firstName}"
        binding.hello1.text = "hello\n${CommonUtils.getUser().firstName}"
        binding.hello.setOnClickListener {
            listen()
        }
        binding.pulsator.start()
    }

    override fun onResume() {
        super.onResume()

        binding.menu.post {
            if (!CommonUtils.getBoolean("HOME_TUTORIAL")){
                val target = Target.Builder()
                    .setAnchor(binding.menu)
                    .setShape(Circle(radius = CommonUtils.dpToPx(25).toFloat(),text = "Menu"))
                    .build()
                val spotlight = Spotlight.Builder(requireActivity())
                    .setTargets(target)
                    .setBackgroundColor(argb(200, 0, 0, 0))
                    .setDuration(1000L)
                    .setAnimation(DecelerateInterpolator(2f))
                    .build()
                spotlight.start()
                CommonUtils.saveBooleanValue("HOME_TUTORIAL",true)
            }
        }

    }

    @SuppressLint("SetTextI18n", "CheckResult")
    private fun listen(){

        RxPermissions(this)
            .request(android.Manifest.permission.RECORD_AUDIO)
            .subscribe({ granted ->
                if (granted) {
//                    viewModel.recognizeKeyword("ALIENWARE")

                    initRecognizer()
                } else {
                    Snackbar.make(requireActivity().findViewById(android.R.id.content),"Permission is required", Snackbar.LENGTH_LONG).show()
                }
            }, {

            })

    }

    @SuppressLint("SetTextI18n")
    private fun initRecognizer(){

        if (!SpeechRecognizer.isRecognitionAvailable(requireActivity())){
            Snackbar.make(requireActivity().findViewById(android.R.id.content),"Speech recognition not available.", Snackbar.LENGTH_LONG).show()
            return
        }

//        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
//        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
//        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
//        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Hi speak something")
//        startActivityForResult(intent, 1000)
//        return

        //animation
        binding.pulsator.stop()
        binding.pulsator.visibility = View.INVISIBLE
        binding.pulsator1.start()
        binding.pulsator1.visibility = View.VISIBLE
        binding.recordLabel.text = "Listening..."

        speech = SpeechRecognizer.createSpeechRecognizer(requireContext())
        speech.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                Log.e("SPEECH",params?.toString() ?:"READY")
            }

            override fun onBeginningOfSpeech() {
                Log.e("SPEECH","BEGIN")
            }

            override fun onRmsChanged(rmsdB: Float) {
                Log.e("SPEECH","RMS CHANGED to $rmsdB")
            }

            override fun onBufferReceived(buffer: ByteArray?) {
                Log.e("SPEECH","Buffer Received")
            }

            override fun onEndOfSpeech() {
                stop()
                Log.e("SPEECH","END")
            }

            override fun onError(error: Int) {
                stop()
                Snackbar.make(requireActivity().findViewById(android.R.id.content),getErrorText(error), Snackbar.LENGTH_LONG).show()
            }

            override fun onResults(results: Bundle?) {
                stop()
                val matches = results!!.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (matches != null) {
                    viewModel.recognizeKeyword(matches.first())
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                Log.e("SPEECH","Partial Results = ${partialResults?.toString()}")
            }

            override fun onEvent(eventType: Int, params: Bundle?) {
                Log.e("SPEECH","Event event Type = $eventType, params = ${params?.toString()}")
            }

        })
        recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "en-US")
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US"/*Locale.getDefault()*/)
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)

        speech.startListening(recognizerIntent)
    }

    @SuppressLint("SetTextI18n")
    private fun stop(){
        binding.pulsator1.stop()
        binding.pulsator1.visibility = View.INVISIBLE
        binding.pulsator.start()
        binding.pulsator.visibility = View.VISIBLE
        binding.recordLabel.text = "Tap to speak..."
    }

    private fun getErrorText(error: Int): String {
        return when (error) {
            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
            SpeechRecognizer.ERROR_CLIENT -> "Client side error"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
            SpeechRecognizer.ERROR_NETWORK -> "Network error"
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
            SpeechRecognizer.ERROR_NO_MATCH -> "No match"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "RecognitionService busy"
            SpeechRecognizer.ERROR_SERVER -> "error from server"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input"
            else -> "Didn't understand, please try again."
        }
    }

    private fun observeEvent() {
        viewModel.isLoading.observe(viewLifecycleOwner) {
            when (it) {
                0 -> hideLoading()
                1 -> showLoading("Finding ${viewModel.searchKey}")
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

        viewModel.companies.observe(viewLifecycleOwner){event->
            event.getContentIfNotHandled()?.let {
                when {
                    it.isEmpty() -> {
                        Snackbar.make(
                            requireActivity().findViewById(android.R.id.content),
                            "Failed to search the company you are looking for.",
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                    it.count() == 1 -> {
//                        callCompany(it.first())
                        val builder = AlertDialog.Builder(requireActivity())
                        builder.setTitle("Choose a Phone Number")
//                        val animals = it.map { company -> company.phone ?:"" }.toTypedArray()
                        val animals = it.map { company ->
                            company.phone?.let { phone ->
                                "${company.name}: $phone"
                            }
                        }.toTypedArray()
                        builder.setItems(animals) { _, which ->
                            callCompany(it[which])
                        }
                        val dialog = builder.create()
                        dialog.show()
                    }
                    else -> {
                        val builder = AlertDialog.Builder(requireActivity())
                        builder.setTitle("Choose a Phone Number")
//                        val animals = it.map { company -> company.phone ?:"" }.toTypedArray()
                        val animals = it.map { company ->
                            company.phone?.let { phone ->
                                "${company.name}: $phone"
                            }
                        }.toTypedArray()
                        builder.setItems(animals) { _, which ->
                            callCompany(it[which])
                        }
                        val dialog = builder.create()
                        dialog.show()
                    }
                }
            }
        }
    }

    private fun callCompany(company:Company){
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

    override fun onDestroy() {
        super.onDestroy()

        speech.destroy()
    }

}