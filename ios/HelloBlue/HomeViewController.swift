//
//  HomeViewController.swift
//  HelloBlue
//
//  Created by Mac on 11/3/21.
//

import UIKit
import Speech
import AVFoundation
import QuartzCore

let kMaxRadius: CGFloat = 200
let kMaxDuration: TimeInterval = 10

class HomeViewController: UIViewController, SFSpeechRecognizerDelegate {
    
    @IBOutlet weak var pulseView: UIView!
    @IBOutlet weak var recordButton: UILabel!
    @IBOutlet weak var recordLabel: UILabel!
    @IBOutlet weak var menuButton: UIButton!
    
    @IBOutlet weak var micStartConstraint: NSLayoutConstraint!
    
    private let pulsator = Pulsator()
    private var audioFiles = ["ANGIE’S LIST", "1636694621338-voicemaker.in-speech", "1636694467598-voicemaker.in-speech", "1636694030118-voicemaker.in-speech", "1636694042270-voicemaker.in-speech", "ttsMP3.com_VoiceText_2021-11-12_12_33_24", "ttsMP3.com_VoiceText_2021-11-12_12_30_12", "ttsMP3.com_VoiceText_2021-11-12_2_35_11", "ttsMP3.com_VoiceText_2021-11-12_2_35_16", "ttsMP3.com_VoiceText_2021-11-12_2_35_20", "ttsMP3.com_VoiceText_2021-11-12_2_35_27", "ttsMP3.com_VoiceText_2021-11-12_2_35_35"]
    
    private var audioEngine: AVAudioEngine?
    private var inputNode: AVAudioInputNode?
    private var audioSession: AVAudioSession?
    private var recognitionRequest: SFSpeechAudioBufferRecognitionRequest?
    private var recognitionTask: SFSpeechRecognitionTask?
    private let synthesizer = AVSpeechSynthesizer()
    
    private var speechRecognitionTimeout: Timer?
    private var speechTimeoutInterval: TimeInterval = 2 {
        didSet {
            restartSpeechTimeout()
        }
    }
    private var isSpeechRecognitionPermissionGranted = false
    private var pulsatingButton: PulsatingButton!
    private var detectedString = ""
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        recordButton.text = "hello\n\(Constants.shared.loggedInUser!.firstName!)"
    }
    
    override public func viewDidAppear(_ animated: Bool) {
        setupPulsatorView()
        checkPermissions()
        setAnimation("NORMAL")
        showTutorials()
    }
    
    private func showTutorials() {
        let userDefaults = UserDefaults.standard
        if !userDefaults.bool(forKey: "HOME_TUTORIAL_SHOWN") {
            let labelDescriptor = LabelDescriptor(for: "Menu")
            labelDescriptor.position  = .left

            let holeViewDescriptor = HoleViewDescriptor(view: menuButton, type: .circle)
            holeViewDescriptor.labelDescriptor  = labelDescriptor

            let task = PassthroughTask(with: [holeViewDescriptor])
            PassthroughManager.shared.display(tasks: [task])
            
            userDefaults.setValue(true, forKey: "HOME_TUTORIAL_SHOWN")
        }
    }
    
    private func restartSpeechTimeout () {
        speechRecognitionTimeout?.invalidate()
        speechRecognitionTimeout = Timer.scheduledTimer(timeInterval:speechTimeoutInterval, target: self, selector: #selector(timedOut), userInfo: nil, repeats: false)
    }
    
    @objc private func timedOut() {
        stopRecording()
    }
    
    private func setAnimation(_ status: String) {
        if status == "NORMAL" {
            recordLabel.text = "Tap to speak..."
            pulsatingButton.stopPluse()
            micStartConstraint.constant = (UIScreen.main.bounds.width - 125 - 10 - 16) / 2
        } else if status == "LISTEN" {
            recordButton.layer.removeAllAnimations()
            recordButton.transform = CGAffineTransform.identity
            recordButton.layoutIfNeeded()
            recordLabel.text = "Listening..."
            pulsatingButton.startPulse()
            micStartConstraint.constant = (UIScreen.main.bounds.width - 95 - 10 - 16) / 2
        }
    }
    
    private func checkPermissions() {
        AVAudioSession.sharedInstance().requestRecordPermission { granted in
            if granted {
                if SFSpeechRecognizer.authorizationStatus() == .notDetermined {
                    SFSpeechRecognizer.requestAuthorization { status in
                        if status == .authorized {
                            print("Audio recording permission and SpeechRecognizer authorization granted.")
                        } else {
                            self.handlePermissionFailed(permission: "Speech")
                        }
                    }
                } else if SFSpeechRecognizer.authorizationStatus() == .authorized {
                    print("Audio recording permission already granted, and SpeechRecognizer authorized.")
                } else {
                    self.handlePermissionFailed(permission: "Speech")
                }
            } else {
                self.handlePermissionFailed(permission: "Audio")
            }
        }
    }
    
    private func handlePermissionFailed(permission: String) {
        let ac = UIAlertController(title: "HelloBlue requires access to your microphone and speech recognition capabilities to function properly", message: "Please grant the necessary permissions in your phone settings.", preferredStyle: .alert)
        ac.addAction(UIAlertAction(title: "Open settings", style: .default) { _ in
            let url = URL(string: UIApplication.openSettingsURLString)!
            UIApplication.shared.open(url)
        })
        ac.addAction(UIAlertAction(title: "Close", style: .cancel))
        present(ac, animated: true)

        recordButton.isEnabled = false
    }

    private func onSpeakText(speechText: String) {
        let speech = AVSpeechUtterance(string: speechText)
        synthesizer.speak(speech)
    }
    
    private func onStopSpeakText() {
        synthesizer.stopSpeaking(at: AVSpeechBoundary.immediate)
    }
    
    private func onRecognizeKeyword(text: String) {
        var keyword = text.lowercased()
        if String(keyword.suffix(4)) == "inc." {
            keyword = String(keyword.prefix(keyword.count - 1))
        }
        keyword = keyword.replacingOccurrences(of: " x ", with: "x")
        if String(keyword.prefix(5)).lowercased() == "call " {
            keyword = String(keyword.suffix(keyword.count - 5)).lowercased()
            DispatchQueue.main.async {
                self.loadCompanyByName(companyName: keyword)
            }
        } else {
            DispatchQueue.main.async {
                self.loadCompanyByName(companyName: keyword)
            }
//            DispatchQueue.main.async {
//                Functions.shared.showToast(message: "Invalid command. please try again.")
//            }
        }
    }
    
    private func onRecognizeFromFile() {
        guard let recognizer = SFSpeechRecognizer(), recognizer.isAvailable else {
            print("Speech recognizer not available.")
            return
        }
        self.setAnimation("LISTEN")
        
        let randomInt = Int.random(in: 1..<audioFiles.count)
        let fileUrl = Bundle.main.url(forResource: audioFiles[randomInt], withExtension: "mp3")!
        let request = SFSpeechURLRecognitionRequest(url: fileUrl)
        recognizer.supportsOnDeviceRecognition = true
        recognizer.recognitionTask(
            with: request,
            resultHandler: { (result, error) in
                if let error = error {
                    print(error)
                    self.setAnimation("NORMAL")
                } else if let result = result {
                    if result.isFinal {
                        print(result.bestTranscription.formattedString)
                        self.setAnimation("NORMAL")
                        self.onRecognizeKeyword(text: result.bestTranscription.formattedString)
                    }
                }
        })
    }
    
    private func startRecording() {
        guard let recognizer = SFSpeechRecognizer(), recognizer.isAvailable else {
            Functions.shared.showToast(message: "Speech recognition not available.")
            return
        }
        self.setAnimation("LISTEN")
        
        recognitionRequest = SFSpeechAudioBufferRecognitionRequest()
        guard let recognitionRequest = recognitionRequest else { fatalError("Unable to created a SFSpeechAudioBufferRecognitionRequest object") }

        recognitionRequest.shouldReportPartialResults = true
        recognitionRequest.requiresOnDeviceRecognition = true

        detectedString = ""
        recognitionTask = recognizer.recognitionTask(with: recognitionRequest) { (result, error) in
            var isFinal = false
            if let result = result {
                if !result.bestTranscription.formattedString.isEmpty{
                    self.detectedString = result.bestTranscription.formattedString
                }
                isFinal = result.isFinal
            }
            if isFinal {
                let formattedString = result!.bestTranscription.formattedString
                self.onRecognizeKeyword(text: formattedString.isEmpty ? self.detectedString:formattedString)
                self.stopRecording()
            } 
            else {
                if error == nil {
                    self.restartSpeechTimeout()
                } else {
                    self.setAnimation("NORMAL")
                }
            }
            if error != nil || isFinal {
                self.audioEngine?.stop()
                self.inputNode?.removeTap(onBus: 0)
                
                self.recognitionRequest = nil
                self.recognitionTask = nil
            }
        }

        audioEngine = AVAudioEngine()
        do {
//            if let audioUnit = audioEngine?.inputNode.audioUnit{
//                AudioOutputUnitStop(audioUnit)
//                AudioUnitUninitialize(audioUnit)
//            }
            audioSession = AVAudioSession.sharedInstance()
            try audioSession?.setCategory(.record, mode: .measurement, options: .duckOthers)
            try audioSession?.setActive(true, options: .notifyOthersOnDeactivation)
            
            inputNode = audioEngine?.inputNode
            let recordingFormat = /*AVAudioFormat(standardFormatWithSampleRate: AVAudioSession.sharedInstance().sampleRate, channels: AVAudioChannelCount(AVAudioSession.sharedInstance().outputNumberOfChannels))*/inputNode?.outputFormat(forBus: 0)
            if recordingFormat?.sampleRate == 0 || recordingFormat?.channelCount == 0{
                print("Error")
                setAnimation("NORMAL")
                return
            }
            inputNode?.installTap(onBus: 0, bufferSize: 1024, format: recordingFormat) { (buffer: AVAudioPCMBuffer, when: AVAudioTime) in
                self.recognitionRequest?.append(buffer)
            }

            audioEngine?.prepare()
            try audioEngine?.start()
        } catch {
            print(error.localizedDescription)
            setAnimation("NORMAL")
        }
    }
    
    private func stopRecording() {
        recognitionRequest?.endAudio()
        recognitionRequest = nil

        audioEngine?.stop()
        inputNode?.removeTap(onBus: 0)

        try? audioSession?.setActive(false)
        audioSession = nil
    }
    
    private func loadCompanyByName(companyName: String) {
        Functions.shared.showActivity(message: "Finding '\(companyName)'")
        Apis.shared.loadCompaniesByName(name: companyName) { (success, companies, error) in
            Functions.shared.hideActivity()
            if success {
                DispatchQueue.main.async {
                    self.setAnimation("NORMAL")
                }
//                if companies!.count == 1 {
//                    self.onCallCompany(company: companies![0])
//                } else 
                if companies!.count >= 1 {
                    let alert = UIAlertController(title: nil, message: "Phone Number", preferredStyle: .actionSheet)
                    alert.addAction(UIAlertAction(title: "Cancel", style: .cancel, handler: nil))
                    for company in companies! {
                        alert.addAction(UIAlertAction(title: "\(company.name ?? ""): \(company.phone!)", style: .default, handler:{ (UIAlertAction) in
                            self.onCallCompany(company: company)
                        }))
                    }
                    self.present(alert, animated: true)
                } else {
                    Functions.shared.showToast(message: "Failed to search the company you are looking for '\(companyName)'.")
                }
            } else {
                DispatchQueue.main.async {
                    self.setAnimation("NORMAL")
                }
                Functions.shared.showToast(message: error!)
            }
        }
    }
    
    private func onCallCompany(company: Company) {
        guard let url = URL(string: "tel://" + company.phone!), UIApplication.shared.canOpenURL(url) else {
            Functions.shared.showToast(message: "The phone number is not valid.")
            return
        }
        UIApplication.shared.open(url)
        Apis.shared.addHistory(userId: Constants.shared.loggedInUser!.id, companyId: company.id) { (success, error) in
            if success {
                print("Success to add to history")
            } else {
                print(error!)
            }
        }
    }
    
    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
    }
    
    @IBAction private func recordButtonDidTouchDown(_ sender: AnyObject) {
    }

    @IBAction private func recordButtonDidTouchUpInside(_ sender: AnyObject) {
        self.loadCompanyByName(companyName: "Alienware")
//        startRecording()
//        onRecognizeFromFile()
    }
    
    func setupPulsatorView() {
        recordButton.layer.cornerRadius = recordButton.frame.size.width / 2.0
        recordButton.clipsToBounds = true
        
        pulsatingButton = PulsatingButton(frame: CGRect(x: 0, y: 0, width: pulseView.bounds.width, height: pulseView.bounds.height))
        pulseView.insertSubview(pulsatingButton, at: 0)
        
        pulseView.layer.cornerRadius = pulseView.frame.size.width / 2.0
        pulseView.backgroundColor = UIColor(named: "PrimaryColor")
    }
    
    func speechRecognizer(_ speechRecognizer: SFSpeechRecognizer, availabilityDidChange available: Bool) {
        if available {
            recordButton.isEnabled = true
        } else {
            recordButton.isEnabled = false
        }
    }
    
}
