//
//  UIView+Extention.swift
//  HelloBlue
//
//  Created by Mac on 11/3/21.
//

import Foundation
import UIKit

//@IBDesignable
class DesignableView: UIView {
}

//@IBDesignable
class DesignableButton: UIButton {
}

//@IBDesignable
class DesignableLabel: UILabel {
}

extension UIView {

    @IBInspectable
    var _cornerRadius: CGFloat {
        get {
            return layer.cornerRadius
        }
        set {
            layer.cornerRadius = newValue
        }
    }

    @IBInspectable
    var borderWidth: CGFloat {
        get {
            return layer.borderWidth
        }
        set {
            layer.borderWidth = newValue
        }
    }

    @IBInspectable
    var borderColor: UIColor? {
        get {
            if let color = layer.borderColor {
                return UIColor(cgColor: color)
            }
            return nil
        }
        set {
            if let color = newValue {
                layer.borderColor = color.cgColor
            } else {
                layer.borderColor = nil
            }
        }
    }

    @IBInspectable
    var shadowRadius: CGFloat {
        get {
            return layer.shadowRadius
        }
        set {
            layer.shadowRadius = newValue
        }
    }

    @IBInspectable
    var shadowOpacity: Float {
        get {
            return layer.shadowOpacity
        }
        set {
            layer.shadowOpacity = newValue
        }
    }

    @IBInspectable
    var shadowOffset: CGSize {
        get {
            return layer.shadowOffset
        }
        set {
            layer.shadowOffset = newValue
        }
    }

    @IBInspectable
    var shadowColor: UIColor? {
        get {
            if let color = layer.shadowColor {
                return UIColor(cgColor: color)
            }
            return nil
        }
        set {
            if let color = newValue {
                layer.shadowColor = color.cgColor
            } else {
                layer.shadowColor = nil
            }
        }
    }
//                UIView.animate(withDuration: 0.05, animations: {
//                    self.transform = CGAffineTransform(scaleX: 0.8, y: 0.8) }, completion: { (finish: Bool) in
//                        UIView.animate(withDuration: 0.1, animations: {
//                            self.transform = CGAffineTransform.identity
//                            completion(finish)
//                        })
//                })
//        }
    
    func scaleDown(completion:@escaping ((Bool) -> Void)) {
//        UIView.animate(withDuration: 0.1, delay: 0.0, options: [.allowUserInteraction, .curveEaseIn]) {
//            self.transform = CGAffineTransform(scaleX: 0.9, y: 0.9)
//        } completion: { (completed) in
//            completion(true)
//        }
        
        
        UIView.animate(withDuration: 0.1, delay: 0.0, options: [.allowUserInteraction, .curveEaseOut], animations: {
            self.transform = CGAffineTransform(scaleX: 0.9, y: 0.9)
        }, completion: { (completed) in
            completion(true)
        })
    }

    func scaleUp(completion:@escaping ((Bool) -> Void)) {
        UIView.animate(withDuration: 0.1, delay: 0.0, options: [.repeat, .allowUserInteraction, .curveEaseOut], animations: {
            self.transform = CGAffineTransform.identity
        }, completion: { (completed) in
            completion(true)
        })
    }

}

extension UITextField {
    
    func datePicker<T>(target: T,
                       doneAction: Selector,
                       cancelAction: Selector,
                       closeAction: Selector,
                       datePickerMode: UIDatePicker.Mode = .date) {
        let screenWidth = UIScreen.main.bounds.width
        
        func buttonItem(withSystemItemStyle style: UIBarButtonItem.SystemItem) -> UIBarButtonItem {
            let buttonTarget = style == .flexibleSpace ? nil : target
            let action: Selector? = {
                switch style {
                case .cancel:
                    return cancelAction
                case .trash:
                    return closeAction
                case .done:
                    return doneAction
                default:
                    return nil
                }
            }()
            
            let barButtonItem = UIBarButtonItem(barButtonSystemItem: style, target: buttonTarget, action: action)
            if style == .cancel {
                barButtonItem.tintColor = UIColor.lightGray
            } else if style == .done {
                barButtonItem.tintColor = UIColor(named: "Primary")
            }
            return barButtonItem
        }
        
        let datePicker = UIDatePicker(frame: CGRect(x: 0,
                                                    y: 0,
                                                    width: screenWidth,
                                                    height: 216))
        datePicker.preferredDatePickerStyle = .wheels
        datePicker.datePickerMode = datePickerMode
        self.inputView = datePicker
        
        let toolBar = UIToolbar(frame: CGRect(x: 0,
                                              y: 0,
                                              width: screenWidth,
                                              height: 44))
        toolBar.setItems([
                            buttonItem(withSystemItemStyle: .trash),
                            buttonItem(withSystemItemStyle: .flexibleSpace),
                            buttonItem(withSystemItemStyle: .cancel),
                            buttonItem(withSystemItemStyle: .fixedSpace),
                            buttonItem(withSystemItemStyle: .done)
                        ], animated: true)
        self.inputAccessoryView = toolBar
    }
    
}
