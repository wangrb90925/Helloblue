//
//  Functions.swift
//  Worthy
//
//  Created by Mac on 7/27/21.
//

import Foundation
import UIKit
import NVActivityIndicatorViewExtended

class Functions {
    
    class var shared: Functions {
        struct Static {
            static let instance: Functions = Functions()
        }
        return Static.instance
    }

    func heightOfLabel(text: String, width: CGFloat, font: UIFont) -> CGFloat {
//        let size = CGSize(width: width, height: CGFloat.greatestFiniteMagnitude)
//        let options = NSStringDrawingOptions.usesFontLeading.union(.usesLineFragmentOrigin)
//        let attributes = [NSAttributedString.Key.font: font]
//        let rectangleHeight = String(text).boundingRect(with: size, options: options, attributes: attributes, context: nil).height

        
        let label = UILabel(frame: CGRect(x: 0, y: 0, width: width, height: CGFloat.greatestFiniteMagnitude))
        label.numberOfLines = 0
        label.lineBreakMode = NSLineBreakMode.byWordWrapping
        label.font = font
        label.text = text
        label.sizeToFit()
        return label.frame.height
        
//        return rectangleHeight + 5
    }
    
    func saveLoginCredential(provider: String, identifier: String, username: String, password: String) {
        let userDefault = UserDefaults.standard
        userDefault.setValue(provider, forKey: "provider")
        userDefault.setValue(identifier, forKey: "identifier")
        userDefault.setValue(username, forKey: "username")
        userDefault.setValue(password, forKey: "password")
        userDefault.synchronize()
    }
    
    func loadLoginCredential() -> [String : String]? {
        let userDefault = UserDefaults.standard
        if let provider = userDefault.string(forKey: "provider"), let identifier = userDefault.string(forKey: "identifier"), let username = userDefault.string(forKey: "username"), let password = userDefault.string(forKey: "password") {
            return [
                "provider": provider,
                "identifier": identifier,
                "username": username,
                "password": password
            ]
        } else {
            return nil
        }
    }
    
    func savePreference(key: String, value: String) {
        let userDefault = UserDefaults.standard
        userDefault.setValue(value, forKey: key)
        userDefault.synchronize()
    }
    
    func loadPreference(key: String) -> String? {
        let userDefault = UserDefaults.standard
        return userDefault.string(forKey: key)
    }
    
    func removePreference(key: String) {
        let userDefault = UserDefaults.standard
        userDefault.removeObject(forKey: key)
        userDefault.synchronize()
    }
    
    func showToast(message: String) {
        SKToast.show(withMessage: message)
    }
    
    func isValidEmail(_ email: String) -> Bool {
        let emailRegEx = "[A-Z0-9a-z._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,64}"
        let emailPred = NSPredicate(format:"SELF MATCHES %@", emailRegEx)
        return emailPred.evaluate(with: email)
    }
    
    func showActivity(message: String) {
        let activityData = ActivityData()
        NVActivityIndicatorPresenter.sharedInstance.startAnimating(activityData, nil)
        NVActivityIndicatorPresenter.sharedInstance.setMessage(message)
    }
    
    func hideActivity() {
        NVActivityIndicatorPresenter.sharedInstance.stopAnimating(nil)
    }
    
}
