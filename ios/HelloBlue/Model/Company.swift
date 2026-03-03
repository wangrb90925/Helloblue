//
//  Company.swift
//  HelloBlue
//
//  Created by Mac on 11/11/21.
//

import Foundation

struct Company {
    
    var id: Int!
    var name: String?
    var phone: String?
    var email: String?
    var photo: String?
    var url: String?
    var favoriteId: String?
    
    init?(object: [String : Any]?) {
        guard let id = Int(object?["id"] as? String ?? "") else {
            return nil
        }
        guard let name = object?["name"] as? String else {
            return nil
        }
        guard let phone = object?["phone"] as? String else {
            return nil
        }
        
        self.id = id
        self.name = name
        self.phone = phone
        self.email = object?["email"] as? String
        self.photo = object?["photo"] as? String
        self.phone = object?["phone"] as? String
        self.url = object?["url"] as? String
        self.favoriteId = object?["favoriteId"] as? String
    }
    
}
