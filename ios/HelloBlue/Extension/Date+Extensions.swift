//
//  Date+Extensions.swift
//  HelloBlue
//
//  Created by Mac on 11/11/21.
//

import Foundation

extension Date {
    
    func currentTimeMillis() -> Int64 {
        return Int64(self.timeIntervalSince1970 * 1000)
    }
    
}
