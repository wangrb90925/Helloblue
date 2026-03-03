//
//  AuthViewController.swift
//  HelloBlue
//
//  Created by Mac on 11/13/21.
//

import UIKit

class AuthViewController: UIViewController {

    @IBOutlet weak var logoCenterY: NSLayoutConstraint!    
    @IBOutlet weak var logoImageView: UIImageView!
    @IBOutlet weak var textLabel: UIImageView!
    
    var isAnimationCompleted = false
    
    override func viewDidLoad() {
        super.viewDidLoad()
        checkLoginStatus()
    }
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        onAnimateLogo()
    }
    
    func checkLoginStatus() {
        let userDefaults = UserDefaults.standard
        if let email = userDefaults.string(forKey: "email"), let password = userDefaults.string(forKey: "password") {
            Apis.shared.login(email: email, password: password) { (success, user, error) in
                if success {
                    Constants.shared.loggedInUser = user!
                    if self.isAnimationCompleted {
                        AppDelegate().shared().login(animated: false)
                    }
                } else {
                    if self.isAnimationCompleted {
                        AppDelegate().shared().onboard()
                    }
                }
            }
        } else {
            if self.isAnimationCompleted {
                AppDelegate().shared().onboard()
            }
        }
    }
    
    private func onAnimateLogo() {
        self.textLabel.alpha = 0
        UIView.animate(withDuration: 0.75, delay: 1, options: [.curveEaseOut]) {
            self.logoCenterY.constant += -50
            self.textLabel.alpha = 1
            self.view.layoutIfNeeded()
        } completion: { (completed) in
            self.isAnimationCompleted = true
            if Constants.shared.loggedInUser != nil {
                AppDelegate().shared().login(animated: false)
            } else {
                AppDelegate().shared().onboard()
            }
        }
    }

}
