//
//  Constants.swift
//  HelloBlue
//
//  Created by Mac on 11/5/21.
//

import Foundation

//var SERVER_URL = "http://localhost/helloblue"
var SERVER_URL = "http://18.189.144.14/helloblue"

class Constants {
   
    var loggedInUser: LoggedInUser? = nil
    
    class var shared: Constants {
        struct Static {
            static let instance: Constants = Constants()
        }
        return Static.instance
    }
    
}
