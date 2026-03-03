//
//  ChangePasswordViewController.swift
//  HelloBlue
//
//  Created by Mac on 11/4/21.
//

import UIKit

class ChangePasswordViewController: UIViewController {

    @IBOutlet weak var currentTextField: UITextField!
    @IBOutlet weak var newTextField: UITextField!
    @IBOutlet weak var confirmTextField: UITextField!
    @IBOutlet weak var contentScrollView: UIScrollView!
    
    override func viewDidLoad() {
        super.viewDidLoad()

        let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(dismissKeyboard))
        self.view.addGestureRecognizer(tapGestureRecognizer)
        
        NotificationCenter.default.addObserver(self, selector: #selector(keyboardWillShow), name: UIResponder.keyboardWillShowNotification, object: nil)
        NotificationCenter.default.addObserver(self, selector: #selector(keyboardWillHide), name: UIResponder.keyboardWillHideNotification, object: nil)
    }
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        
        contentScrollView.contentSize = CGSize(width: contentScrollView.bounds.width, height: contentScrollView.bounds.height)
    }
    
    deinit {
        NotificationCenter.default.removeObserver(self)
    }
    
    @objc func keyboardWillShow(notification: NSNotification) {
        guard let keyboardSize = (notification.userInfo?[UIResponder.keyboardFrameEndUserInfoKey] as? NSValue)?.cgRectValue
        else { return }

        let contentInsets = UIEdgeInsets(top: 0.0, left: 0.0, bottom: keyboardSize.height , right: 0.0)
        contentScrollView.contentInset = contentInsets
        contentScrollView.scrollIndicatorInsets = contentInsets
    }

    @objc func keyboardWillHide(notification: NSNotification) {
        let contentInsets = UIEdgeInsets(top: 0.0, left: 0.0, bottom: 0.0, right: 0.0)

        contentScrollView.contentInset = contentInsets
        contentScrollView.scrollIndicatorInsets = contentInsets
    }
    
    @objc func dismissKeyboard() {
        self.view.endEditing(true)
    }
    
    @IBAction func onSaveClicked(_ sender: Any) {
        self.view.endEditing(true)
        
        guard let current = currentTextField.text, !current.isEmpty else {
            Functions.shared.showToast(message: "Please enter your current password.")
            return
        }
        guard let new = newTextField.text, !new.isEmpty else {
            Functions.shared.showToast(message: "Please enter your new password.")
            return
        }
        guard let confirm = confirmTextField.text, confirm == new else {
            Functions.shared.showToast(message: "Password and confirm password does not match.")
            return
        }
        
        Functions.shared.showActivity(message: "")
        Apis.shared.changePassword(userId: Constants.shared.loggedInUser!.id, currentPassword: current, newPassword: new) { (success, error) in
            Functions.shared.hideActivity()
            if success {
                self.currentTextField.text = ""
                self.newTextField.text = ""
                self.confirmTextField.text = ""
                
                Functions.shared.showToast(message: "You have successfully changed your password!")
            } else {
                Functions.shared.showToast(message: error!)
            }
        }
    }
    
    @IBAction func onBackClicked(_ sender: Any) {
        let storyboard = UIStoryboard(name: "Home", bundle: nil)
        let viewController = storyboard.instantiateViewController(withIdentifier: "HomeViewController") as! HomeViewController
        
        let navigationController = UINavigationController.init(rootViewController: viewController)
        navigationController.setNavigationBarHidden(true, animated: false)

        self.sideMenuViewController?.contentViewController = navigationController
        self.sideMenuViewController?.hideMenuViewController()
    }
    
    @IBAction func onCurrentEyeClicked(_ sender: Any) {
        currentTextField.isSecureTextEntry = !currentTextField.isSecureTextEntry
    }
    
    @IBAction func onNewEyeClicked(_ sender: Any) {
        newTextField.isSecureTextEntry = !newTextField.isSecureTextEntry
    }
    
    @IBAction func onConfirmClicked(_ sender: Any) {
        confirmTextField.isSecureTextEntry = !confirmTextField.isSecureTextEntry
    }
    
}

extension ChangePasswordViewController: UITextFieldDelegate {
    
    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        if textField == currentTextField {
            newTextField.becomeFirstResponder()
        } else if textField == newTextField {
            confirmTextField.becomeFirstResponder()
        } else if textField == confirmTextField {
            confirmTextField.resignFirstResponder()
        }
        return true
    }
    
}
