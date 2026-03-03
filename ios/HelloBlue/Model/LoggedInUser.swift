//
//  LoggedInUser.swift
//  HelloBlue
//
//  Created by Mac on 11/5/21.
//

import Foundation

struct LoggedInUser {
    
    var id: Int!
    var firstName: String?
    var lastName: String?
    var email: String?
    var photo: String?
    var phone: String?
    
    init?(object: [String : Any]?) {
        guard let id = Int(object?["id"] as? String ?? "") else {
            return nil
        }
        guard let email = object?["email"] as? String else {
            return nil
        }
        guard let firstName = object?["firstName"] as? String else {
            return nil
        }
        guard let lastName = object?["lastName"] as? String else {
            return nil
        }
        guard let phone = object?["phone"] as? String else {
            return nil
        }
        
        self.id = id
        self.firstName = firstName
        self.lastName = lastName
        self.email = email
        self.photo = object?["photo"] as? String
        self.phone = phone
    }
    
}
