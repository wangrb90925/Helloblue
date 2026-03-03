//
//  NSLayoutConstraint.swift
//  HelloBlue
//
//  Created by Mac on 11/13/21.
//

import Foundation
import UIKit

extension NSLayoutConstraint {
    
    func constraintWithMultipler(_ multiplier: CGFloat) -> NSLayoutConstraint {
        return NSLayoutConstraint(item: self.firstItem!, attribute: self.firstAttribute, relatedBy: self.relation, toItem: self.secondItem, attribute: self.secondAttribute, multiplier: multiplier, constant: self.constant)
    }
    
}
