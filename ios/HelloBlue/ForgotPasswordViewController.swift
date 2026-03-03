//
//  ForgotPasswordViewController.swift
//  HelloBlue
//
//  Created by Mac on 11/3/21.
//

import UIKit

class ForgotPasswordViewController: UIViewController {

    @IBOutlet weak var imageTop: NSLayoutConstraint!
    @IBOutlet weak var imageAspect: NSLayoutConstraint!
    @IBOutlet weak var imageForgot: UIImageView!
    @IBOutlet weak var emailTextField: UITextField!
    
    override func viewDidLoad() {
        super.viewDidLoad()

        let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(dismissKeyboard))
        self.view.addGestureRecognizer(tapGestureRecognizer)
        
        NotificationCenter.default.addObserver(self, selector: #selector(self.keyboardNotification(notification:)), name: UIResponder.keyboardWillChangeFrameNotification, object: nil)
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
            imageTop.constant = 50
            imageAspect.constant = 1
            imageForgot.isHidden = false
        } else {
            imageTop.constant = endFrame?.size.height != nil ? -(UIScreen.main.bounds.width - 140) : 50
            imageAspect.constant = endFrame?.size.height != nil ? 0 : 1
            imageForgot.isHidden = endFrame?.size.height != nil ? true : false
        }

        UIView.animate(withDuration: duration, delay: TimeInterval(0), options: animationCurve, animations: { self.view.layoutIfNeeded() }, completion: nil)
    }
    
    @objc func dismissKeyboard() {
        self.view.endEditing(true)
    }

    @IBAction func onBackClicked(_ sender: Any) {
        self.navigationController?.popViewController(animated: true)
    }
    @IBAction func onResendClicked(_ sender: Any) {
        onSendClicked(sender)
    }
    
    @IBAction func onSendClicked(_ sender: Any) {
        self.view.endEditing(true)
        
        guard let email = emailTextField.text, !email.isEmpty else {
            Functions.shared.showToast(message: "Please enter your email address.")
            return
        }
        guard Functions.shared.isValidEmail(email) else {
            Functions.shared.showToast(message: "Please enter a valid email address.")
            return
        }
        
        Functions.shared.showActivity(message: "")
        Apis.shared.forgotPassword(email: email) { (success, error) in
            Functions.shared.hideActivity()
            if success {
                Functions.shared.showToast(message: "We've sent you an email with instructions to reset your password.")
            } else {
                Functions.shared.showToast(message: error!)
            }
        }
    }
    
}

extension ForgotPasswordViewController: UITextFieldDelegate {
    
    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        if textField == emailTextField {
            emailTextField.resignFirstResponder()
        }
        return true
    }
    
}
