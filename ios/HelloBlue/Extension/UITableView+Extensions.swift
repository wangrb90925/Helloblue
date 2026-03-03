//
//  UITableView+Extensions.swift
//  HelloBlue
//
//  Created by Mac on 11/11/21.
//

import Foundation
import UIKit

extension UITableView {

    public func setEmptyMessage(_ message: String) {
        let messageLabel = UILabel(frame: CGRect(x: 0, y: 0, width: self.bounds.size.width, height: self.bounds.size.height))
        messageLabel.text = message
        messageLabel.textColor = .gray
        messageLabel.numberOfLines = 0
        messageLabel.textAlignment = .center
        messageLabel.font = UIFont(name: "Inter", size: 15)
        messageLabel.sizeToFit()

        self.backgroundView = messageLabel
        self.separatorStyle = .none
    }

    public func restore() {
        self.backgroundView = nil
        self.separatorStyle = .singleLine
    }
    
}
