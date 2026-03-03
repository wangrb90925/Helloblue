//
//  LoginViewController.swift
//  HelloBlue
//
//  Created by Mac on 11/3/21.
//

import UIKit

class LogInViewController: UIViewController {

    @IBOutlet weak var emailTextField: UITextField!
    @IBOutlet weak var passwordTextField: UITextField!
    
    override func viewDidLoad() {
        super.viewDidLoad()

        let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(dismissKeyboard))
        self.view.addGestureRecognizer(tapGestureRecognizer)
    }
    
    deinit {
        NotificationCenter.default.removeObserver(self)
    }
    
    @objc func dismissKeyboard() {
        self.view.endEditing(true)
    }

    @IBAction func onLogInClicked(_ sender: Any) {
        self.view.endEditing(true)
        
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
        
        Functions.shared.showActivity(message: "")
        Apis.shared.login(email: email, password: password) { (success, user, error) in
            Functions.shared.hideActivity()
            if success {
                let userDefaults = UserDefaults.standard
                userDefaults.set(email, forKey: "email")
                userDefaults.set(password, forKey: "password")
                userDefaults.synchronize()
                
                Constants.shared.loggedInUser = user
                AppDelegate().shared().login(animated: true)
            } else {
                Functions.shared.showToast(message: error!)
            }
        }
    }
    
    @IBAction func onSignUpClicked(_ sender: Any) {
        let storyboard = UIStoryboard(name: "Main", bundle: nil)
        let viewController = storyboard.instantiateViewController(identifier: "SignUpViewController") as! SignUpViewController
        self.navigationController?.pushViewController(viewController, animated: true)
    }
    
    @IBAction func onForgotPasswordClicked(_ sender: Any) {
        let storyboard = UIStoryboard(name: "Main", bundle: nil)
        let viewController = storyboard.instantiateViewController(identifier: "ForgotPasswordViewController") as! ForgotPasswordViewController
        self.navigationController?.pushViewController(viewController, animated: true)
    }
    
    @IBAction func onPasswordEyeClicked(_ sender: Any) {
        passwordTextField.isSecureTextEntry = !passwordTextField.isSecureTextEntry
    }
    
}

extension LogInViewController: UITextFieldDelegate {
    
    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        if textField == emailTextField {
            passwordTextField.becomeFirstResponder()
        } else if textField == passwordTextField {
            passwordTextField.resignFirstResponder()
        }
        return true
    }
    
}
