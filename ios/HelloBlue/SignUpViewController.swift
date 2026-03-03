//
//  SignUpViewController.swift
//  HelloBlue
//
//  Created by Mac on 11/3/21.
//

import UIKit

class SignUpViewController: UIViewController, UINavigationControllerDelegate {

    @IBOutlet weak var contentScrollView: UIScrollView!
    
    @IBOutlet weak var titleTop: NSLayoutConstraint!
    @IBOutlet weak var titleHeight: NSLayoutConstraint!
    
    @IBOutlet weak var photoImageView: UIImageView!
    @IBOutlet weak var descriptionHeight: NSLayoutConstraint!
    @IBOutlet weak var firstNameTextField: UITextField!
    @IBOutlet weak var lastNameTextField: UITextField!
    @IBOutlet weak var phoneTextField: UITextField!
    @IBOutlet weak var emailTextField: UITextField!
    @IBOutlet weak var privacyLabel: UILabel!
    @IBOutlet weak var passwordTextField: UITextField!
    
    var imagePicked: UIImage? = nil
    
    override func viewDidLoad() {
        super.viewDidLoad()

        let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(dismissKeyboard))
        self.view.addGestureRecognizer(tapGestureRecognizer)
        
        NotificationCenter.default.addObserver(self, selector: #selector(self.keyboardNotification(notification:)), name: UIResponder.keyboardWillChangeFrameNotification, object: nil)
        
        let tapPrivacyGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(onPrivacyClicked))
        privacyLabel.addGestureRecognizer(tapPrivacyGestureRecognizer)
    }
    
    deinit {
        NotificationCenter.default.removeObserver(self)
    }

    @objc func keyboardNotification(notification: NSNotification) {
        guard let userInfo = notification.userInfo else { return }

        let endFrame = (userInfo[UIResponder.keyboardFrameEndUserInfoKey] as? NSValue)?.cgRectValue
        let endFrameY = endFrame?.origin.y ?? 0
        let duration:TimeInterval = (userInfo[UIResponder.keyboardAnimationDurationUserInfoKey] as? NSNumber)?.doubleValue ?? 0
        let animationCurveRawNSN = userInfo[UIResponder.keyboardAnimationCurveUserInfoKey] as? NSNumber
        let animationCurveRaw = animationCurveRawNSN?.uintValue ?? UIView.AnimationOptions.curveEaseInOut.rawValue
        let animationCurve:UIView.AnimationOptions = UIView.AnimationOptions(rawValue: animationCurveRaw)

        if endFrameY >= UIScreen.main.bounds.size.height {
            titleTop.constant = 50
            titleHeight.constant = 35
            descriptionHeight.constant = 85
        } else {
            titleTop.constant = endFrame?.size.height != nil ? 0 : 50
            titleHeight.constant = endFrame?.size.height != nil ? 0 : 35
            descriptionHeight.constant = endFrame?.size.height != nil ? 0 : 85
        }

        UIView.animate(withDuration: duration, delay: TimeInterval(0), options: animationCurve, animations: { self.view.layoutIfNeeded() }, completion: nil)
    }
    
    @objc func onPrivacyClicked() {
        guard let url = URL(string: "https://www.helloblue.ai/privacy-policy") else { return }
        UIApplication.shared.open(url)

//        let storyboard = UIStoryboard.init(name: "Home", bundle: nil)
//        let viewController = storyboard.instantiateViewController(withIdentifier: "PrivacyViewController") as! PrivacyViewController
//        self.navigationController?.pushViewController(viewController, animated: true)
    }
    
    @objc func dismissKeyboard() {
        self.view.endEditing(true)
    }
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        
        contentScrollView.contentSize = CGSize(width: contentScrollView.frame.size.width, height: 886)
    }
    
    @IBAction func onBackClicked(_ sender: Any) {
        self.navigationController?.popViewController(animated: true)
    }
    
    @IBAction func onUploadClicked(_ sender: Any) {
        let alert = UIAlertController(title: nil, message: nil, preferredStyle: .actionSheet)
        
        alert.addAction(UIAlertAction(title: "Take Picture", style: .default , handler:{ (UIAlertAction)in
            let pickerController = UIImagePickerController()
            pickerController.delegate = self
            pickerController.allowsEditing = true
            pickerController.mediaTypes = ["public.image"]
            pickerController.sourceType = .camera
            self.present(pickerController, animated: true, completion: nil)
        }))
        alert.addAction(UIAlertAction(title: "From Library", style: .default , handler:{ (UIAlertAction)in
            let pickerController = UIImagePickerController()
            pickerController.delegate = self
            pickerController.allowsEditing = true
            pickerController.mediaTypes = ["public.image"]
            pickerController.sourceType = .photoLibrary
            self.present(pickerController, animated: true, completion: nil)
        }))
        alert.addAction(UIAlertAction(title: "Cancel", style: .cancel , handler: nil))

        self.present(alert, animated: true)
    }
    @IBAction func onPasswordEyeClicked(_ sender: Any) {
        passwordTextField.isSecureTextEntry = !passwordTextField.isSecureTextEntry
    }
    @IBAction func onSignUpClicked(_ sender: Any) {
        self.view.endEditing(true)
        
        guard let firstName = firstNameTextField.text, !firstName.isEmpty else {
            Functions.shared.showToast(message: "Please enter your first name.")
            return
        }
        guard let lastName = lastNameTextField.text, !lastName.isEmpty else {
            Functions.shared.showToast(message: "Please enter your last name.")
            return
        }
        guard let phone = phoneTextField.text, !phone.isEmpty else {
            Functions.shared.showToast(message: "Please enter your phone number.")
            return
        }
        guard let email = emailTextField.text, !email.isEmpty else {
            Functions.shared.showToast(message: "Please enter your email address.")
            return
        }
        guard Functions.shared.isValidEmail(email) else {
            Functions.shared.showToast(message: "Please enter a valid email address.")
            return
        }
        guard let password = passwordTextField.text, !password.isEmpty else {
            Functions.shared.showToast(message: "Please enter your password.")
            return
        }
        
        if imagePicked != nil {
            let timestamp = Date().currentTimeMillis()

            Functions.shared.showActivity(message: "")
            Apis.shared.uploadFile(data: imagePicked!.jpegData(compressionQuality: 0.5)! , mime: "image/jpeg", name: "\(timestamp).jpeg") { (success, file, error) in
                if success {
                    self.onRegisterProfile(firstName: firstName, lastName: lastName, phone: phone, photo: file!, email: email, password: password)
                } else {
                    Functions.shared.hideActivity()
                    Functions.shared.showToast(message: error!)
                }
            }
        } else {
            onRegisterProfile(firstName: firstName, lastName: lastName, phone: phone, photo: nil, email: email, password: password)
        }
    }
    
    func onRegisterProfile(firstName: String, lastName: String, phone: String, photo: String?, email: String, password: String) {
        Apis.shared.register(firstName: firstName, lastName: lastName, phone: phone, photo: photo, email: email, password: password, completion: { (success, loggedInUser, error) in
            Functions.shared.hideActivity()
            if success {
                let userDefaults = UserDefaults.standard
                userDefaults.set(email, forKey: "email")
                userDefaults.set(password, forKey: "password")
                userDefaults.synchronize()
                
                Constants.shared.loggedInUser = loggedInUser
                AppDelegate().shared().login(animated: true)
            } else {
                Functions.shared.showToast(message: error!)
            }
        })
    }
    
    @IBAction func onLogInClicked(_ sender: Any) {
        self.navigationController?.popViewController(animated: true)
    }
    
}

extension SignUpViewController: UIImagePickerControllerDelegate {

    public func imagePickerController(_ picker: UIImagePickerController, didFinishPickingMediaWithInfo info: [UIImagePickerController.InfoKey: Any]) {
        guard let image = info[.editedImage] as? UIImage else {
            return
        }
        photoImageView.image = image
        imagePicked = image
        picker.dismiss(animated: true, completion: nil)
    }
    
}

extension SignUpViewController: UITextFieldDelegate {
    
    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        if textField == firstNameTextField {
            lastNameTextField.becomeFirstResponder()
        } else if textField == lastNameTextField {
            phoneTextField.becomeFirstResponder()
        } else if textField == phoneTextField {
            emailTextField.becomeFirstResponder()
        } else if textField == emailTextField {
            passwordTextField.becomeFirstResponder()
        } else if textField == passwordTextField {
            passwordTextField.resignFirstResponder()
        }
        return true
    }
    
}
