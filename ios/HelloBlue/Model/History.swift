//
//  History.swift
//  HelloBlue
//
//  Created by Mac on 11/12/21.
//

import Foundation

struct History {
    
    var id: Int!
    var createdAt: Date?
    var company: Company?
    
    init?(object: [String : Any]?) {
        guard let id = Int(object?["id"] as? String ?? "") else {
            return nil
        }
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
        guard let createdAtStr = object?["createdAt"] as? String, let createdAt = dateFormatter.date(from: createdAtStr) else {
            return nil
        }
        guard let company = Company(object: object?["company"] as? [String : Any]) else {
            return nil
        }
        self.id = id
        self.createdAt = createdAt
        self.company = company
    }
    
}
