//
//  Apis.swift
//  HelloBlue
//
//  Created by Mac on 11/5/21.
//

import Foundation

import Alamofire

class Apis {

    class var shared: Apis {
        struct Static {
            static let instance: Apis = Apis()
        }
        return Static.instance
    }
    
    func register(firstName: String, lastName: String, phone: String, photo: String?, email: String, password: String, completion: @escaping (_ success: Bool, _ user: LoggedInUser?, _ error: String?) -> Void) {
        let url = "\(SERVER_URL)/index.php/api/apis/registration/"

        var parameters: Parameters = [
            "firstName": firstName,
            "lastName": lastName,
            "phone": phone,
            "email": email,
            "password": password,
        ]
        if photo != nil {
            parameters["photo"] = photo!
        }

        let headers: HTTPHeaders = [
            "Accept": "application/json",
            "Content-Type": "multipart/form-data",
            "X-API-KEY": "CLOUDTENLABS_WANG",
            "Authorization": "Basic bW9iaWxlX3VzZXI6Y2hvcmVvYm9vaw=="
        ]

        AF.upload(multipartFormData: { (multipartFormData) in
            for (key, value) in parameters {
                multipartFormData.append("\(value)".data(using: String.Encoding.utf8)!, withName: key as String)
            }
        }, to: url, method: .post, headers: headers).responseJSON { (response) in
            switch response.result {
            case .success(let value):
                if let json : [String : Any] = value as? [String : Any] {
                    if let success = json["success"] as? Bool, success == true {
                        if let loggedInUser = LoggedInUser(object: json["user"] as? [String : Any]) {
                            completion(true, loggedInUser, nil)
                        } else {
                            completion(false, nil, "Some problems occurred, please try again.")
                        }
                    } else {
                        if let message = json["message"] as? String {
                            completion(false, nil, message)
                        } else {
                            completion(false, nil, "Some problems occurred, please try again.")
                        }
                    }
                } else {
                    completion(false, nil, value as? String ?? "Some problems occurred, please try again.")
                }
            case .failure( _):
                completion(false, nil, "Some problems occurred, please try again.")
            }
        }
    }

    func login(email: String, password: String, completion: @escaping (_ success: Bool, _ user: LoggedInUser?, _ error: String?) -> Void) {
        let url = "\(SERVER_URL)/index.php/api/apis/login/"

        let parameters: Parameters = [
            "email": email,
            "password": password
        ]

        let headers: HTTPHeaders = [
            "Accept": "application/json",
            "Content-Type": "multipart/form-data",
            "X-API-KEY": "CLOUDTENLABS_WANG",
            "Authorization": "Basic bW9iaWxlX3VzZXI6Y2hvcmVvYm9vaw=="
        ]
        
        AF.upload(multipartFormData: { (multipartFormData) in
            for (key, value) in parameters {
                multipartFormData.append("\(value)".data(using: String.Encoding.utf8)!, withName: key as String)
            }
        }, to: url, method: .post, headers: headers).responseJSON { (response) in
            switch response.result {
            case .success(let value):
                if let json : [String : Any] = value as? [String : Any] {
                    if let success = json["success"] as? Bool, success == true {
                        if let loggedInUser = LoggedInUser(object: json["user"] as? [String : Any]) {
                            completion(true, loggedInUser, nil)
                        } else {
                            completion(false, nil, "Some problems occurred, please try again.")
                        }
                    } else {
                        if let message = json["message"] as? String {
                            completion(false, nil, message)
                        } else {
                            completion(false, nil, "Some problems occurred, please try again.")
                        }
                    }
                } else {
                    completion(false, nil, value as? String ?? "Some problems occurred, please try again.")
                }
            case .failure(let error):
                print(error.localizedDescription)
                completion(false, nil, "Some problems occurred, please try again.")
            }
        }
    }
    
    func deleteAccount(id: Int, completion: @escaping (_ success: Bool, _ error: String?) -> Void) {
        let url = "\(SERVER_URL)/index.php/api/apis/delete_account/"

        let parameters: Parameters = [
            "id": id,
        ]

        let headers: HTTPHeaders = [
            "Accept": "application/json",
            "Content-Type": "multipart/form-data",
            "X-API-KEY": "CLOUDTENLABS_WANG",
            "Authorization": "Basic bW9iaWxlX3VzZXI6Y2hvcmVvYm9vaw=="
        ]
        
        AF.upload(multipartFormData: { (multipartFormData) in
            for (key, value) in parameters {
                multipartFormData.append("\(value)".data(using: String.Encoding.utf8)!, withName: key as String)
            }
        }, to: url, method: .post, headers: headers).responseJSON { (response) in
            switch response.result {
            case .success(let value):
                if let json : [String : Any] = value as? [String : Any] {
                    if let success = json["success"] as? Bool, success == true {
                        completion(true, "Some problems occurred, please try again.")
                    } else {
                        if let message = json["message"] as? String {
                            completion(false, message)
                        } else {
                            completion(false, "Some problems occurred, please try again.")
                        }
                    }
                } else {
                    completion(false, value as? String ?? "Some problems occurred, please try again.")
                }
            case .failure(let error):
                print(error.localizedDescription)
                completion(false, "Some problems occurred, please try again.")
            }
        }
    }

    func forgotPassword(email: String, completion: @escaping (_ success: Bool, _ error: String?) -> Void) {
        let url = "\(SERVER_URL)/index.php/api/apis/forgot_password/"

        let parameters: Parameters = [
            "email": email,
        ]

        let headers: HTTPHeaders = [
            "Accept": "application/json",
            "Content-Type": "multipart/form-data",
            "X-API-KEY": "CLOUDTENLABS_WANG",
            "Authorization": "Basic bW9iaWxlX3VzZXI6Y2hvcmVvYm9vaw=="
        ]

        AF.upload(multipartFormData: { (multipartFormData) in
            for (key, value) in parameters {
                multipartFormData.append("\(value)".data(using: String.Encoding.utf8)!, withName: key as String)
            }
        }, to: url, method: .post, headers: headers).responseJSON { (response) in
            switch response.result {
            case .success(let value):
                if let json : [String : Any] = value as? [String : Any] {
                    if let success = json["success"] as? Bool, success == true {
                        completion(true, nil)
                    } else {
                        if let message = json["message"] as? String {
                            completion(false, message)
                        } else {
                            completion(false, "Some problems occurred, please try again.")
                        }
                    }
                } else {
                    completion(false, value as? String ?? "Some problems occurred, please try again.")
                }
            case .failure( _):
                completion(false, "Some problems occurred, please try again.")
            }
        }
    }
   
    func updateUser(userId: Int, firstName: String, lastName: String, phone: String, email: String, photo: String?, completion: @escaping (_ success: Bool, _ error: String?) -> Void) {
        let url = "\(SERVER_URL)/index.php/api/apis/update_user/\(userId)"
        
        var parameters: Parameters = [
            "firstName" : firstName,
            "lastName" : lastName,
            "phone" : phone,
            "email" : email,
        ]
        parameters["photo"] = photo

        let headers: HTTPHeaders = [
            "Accept": "application/json",
            "Content-Type" :"application/x-www-form-urlencoded",
            "X-API-KEY": "CLOUDTENLABS_WANG",
            "Authorization": "Basic bW9iaWxlX3VzZXI6Y2hvcmVvYm9vaw=="
        ]
        
        AF.request(url, method: .put, parameters: parameters, encoding: URLEncoding.default, headers: headers).responseJSON { (response) in
            switch response.result {
            case .success(let value):
                if let json : [String : Any] = value as? [String : Any] {
                    if let success = json["success"] as? Bool, success == true {
                        completion(true, nil)
                    } else {
                        if let message = json["message"] as? String {
                            completion(false, message)
                        } else {
                            completion(false, "Some problems occurred, please try again.")
                        }
                    }
                } else {
                    completion(false, value as? String ?? "Some problems occurred, please try again.")
                }
            case .failure( _):
                completion(false, "Some problems occurred, please try again.")
            }
        }
    }
    
    func changePassword(userId: Int, currentPassword: String, newPassword: String, completion: @escaping (_ success: Bool, _ error: String?) -> Void) {
        let url = "\(SERVER_URL)/index.php/api/apis/change_password/\(userId)"
        
        let parameters: Parameters = [
            "currentPassword": currentPassword,
            "newPassword": newPassword,
        ]

        let headers: HTTPHeaders = [
            "Accept": "application/json",
            "Content-Type" :"application/x-www-form-urlencoded",
            "X-API-KEY": "CLOUDTENLABS_WANG",
            "Authorization": "Basic bW9iaWxlX3VzZXI6Y2hvcmVvYm9vaw=="
        ]
        
        AF.request(url, method: .put, parameters: parameters, encoding: URLEncoding.default, headers: headers).responseJSON { (response) in
            switch response.result {
            case .success(let value):
                if let json : [String : Any] = value as? [String : Any] {
                    if let success = json["success"] as? Bool, success == true {
                        completion(true, nil)
                    } else {
                        if let message = json["message"] as? String {
                            completion(false, message)
                        } else {
                            completion(false, "Some problems occurred, please try again.")
                        }
                    }
                } else {
                    completion(false, value as? String ?? "Some problems occurred, please try again.")
                }
            case .failure( _):
                completion(false, "Some problems occurred, please try again.")
            }
        }
    }
    
    func uploadFile(data: Data, mime: String, name: String, completion: @escaping (_ success: Bool, _ file: String?, _ error: String?) -> Void) {
        let url = "\(SERVER_URL)/index.php/api/upload/do_upload/"
        
        let parameters: Parameters = [:]
        let headers: HTTPHeaders = [
            "Accept": "application/json",
            "Content-Type": "multipart/form-data",
            "X-API-KEY": "CLOUDTENLABS_WANG",
            "Authorization": "Basic bW9iaWxlX3VzZXI6Y2hvcmVvYm9vaw=="
        ]
        
        AF.upload(multipartFormData: { (multipartFormData) in
            for (key, value) in parameters {
                multipartFormData.append("\(value)".data(using: String.Encoding.utf8)!, withName: key as String)
            }
            multipartFormData.append(data, withName: "file", fileName: name, mimeType: mime)
        }, to: url, method: .post, headers: headers).responseJSON { (response) in
            switch response.result {
            case .success(let value):
                if let json : [String : Any] = value as? [String : Any] {
                    if let success = json["success"] as? Bool, success == true, let file = json["file"] as? String {
                        completion(true, file, nil)
                    } else {
                        if let message = json["message"] as? String {
                            completion(false, nil, message)
                        } else {
                            completion(false, nil, "Some problems occurred, please try again.")
                        }
                    }
                } else {
                    completion(false, nil, value as? String ?? "Some problems occurred, please try again.")
                }
            case .failure(let error):
                print(error)
                completion(false, nil, "Some problems occurred, please try again.")
            }
        }
    }
    
    func loadCompanies(pageLimit: Int, offset: Int, keyword: String, completion: @escaping (_ success: Bool, _ companies: [Company]?, _ hasMoreRows: Bool?, _ error: String?) -> Void) {
        let url = "\(SERVER_URL)/index.php/api/apis/load_companies"
        
        let headers: HTTPHeaders = [
            "Accept": "application/json",
            "Content-Type" :"application/x-www-form-urlencoded",
            "X-API-KEY": "CLOUDTENLABS_WANG",
            "Authorization": "Basic bW9iaWxlX3VzZXI6Y2hvcmVvYm9vaw=="
        ]
        
        let parameters: Parameters = [
            "userId": Constants.shared.loggedInUser!.id!,
            "pageLimit": pageLimit,
            "offset": offset,
            "keyword": keyword
        ]
        
        AF.request(url, method: .get, parameters: parameters, encoding: URLEncoding.queryString, headers: headers).responseJSON { (response) in
            switch response.result {
            case .success(let value):
                if let json : [String : Any] = value as? [String : Any] {
                    if let success = json["success"] as? Bool, success == true, let hasMoreRows = json["has_more_rows"] as? Bool, let companyObjs = json["companies"] as? [[String : Any]] {
                        var companies = [Company]()
                        for companyObj in companyObjs {
                            if let company = Company(object: companyObj) {
                                companies.append(company)
                            }
                        }
                        completion(true, companies, hasMoreRows, nil)
                    } else {
                        completion(false, nil, nil, "Some problems occurred, please try again.")
                    }
                } else {
                    completion(false, nil, nil, value as? String ?? "Some problems occurred, please try again.")
                }
            case .failure(let error):
                print(error)
                completion(false, nil, nil, "Some problems occurred, please try again.")
            }
        }
    }
    
    func loadCompaniesByName(name: String, completion: @escaping (_ success: Bool, _ companies: [Company]?, _ error: String?) -> Void) {
        let url = "\(SERVER_URL)/index.php/api/apis/load_companies_by_name"
        
        let headers: HTTPHeaders = [
            "Accept": "application/json",
            "Content-Type" :"application/x-www-form-urlencoded",
            "X-API-KEY": "CLOUDTENLABS_WANG",
            "Authorization": "Basic bW9iaWxlX3VzZXI6Y2hvcmVvYm9vaw=="
        ]
        
        let parameters: Parameters = [
            "userId": Constants.shared.loggedInUser!.id!,
            "name": name
        ]
        
        AF.request(url, method: .get, parameters: parameters, encoding: URLEncoding.queryString, headers: headers).responseJSON { (response) in
            switch response.result {
            case .success(let value):
                if let json : [String : Any] = value as? [String : Any] {
                    if let success = json["success"] as? Bool, success == true, let companyObjs = json["companies"] as? [[String : Any]] {
                        var companies = [Company]()
                        for companyObj in companyObjs {
                            if let company = Company(object: companyObj) {
                                companies.append(company)
                            }
                        }
                        completion(true, companies, nil)
                    } else {
                        completion(false, nil, "Some problems occurred, please try again.")
                    }
                } else {
                    completion(false, nil, value as? String ?? "Some problems occurred, please try again.")
                }
            case .failure(let error):
                print(error)
                completion(false, nil, "Some problems occurred, please try again.")
            }
        }
    }
    
    func loadFavoriteCompanies(pageLimit: Int, offset: Int, keyword: String, completion: @escaping (_ success: Bool, _ companies: [Company]?, _ hasMoreRows: Bool?, _ error: String?) -> Void) {
        let url = "\(SERVER_URL)/index.php/api/apis/load_favorite_companies"
        
        let headers: HTTPHeaders = [
            "Accept": "application/json",
            "Content-Type" :"application/x-www-form-urlencoded",
            "X-API-KEY": "CLOUDTENLABS_WANG",
            "Authorization": "Basic bW9iaWxlX3VzZXI6Y2hvcmVvYm9vaw=="
        ]
        
        let parameters: Parameters = [
            "userId": Constants.shared.loggedInUser!.id!,
            "pageLimit": pageLimit,
            "offset": offset,
            "keyword": keyword
        ]
        
        AF.request(url, method: .get, parameters: parameters, encoding: URLEncoding.queryString, headers: headers).responseJSON { (response) in
            switch response.result {
            case .success(let value):
                if let json : [String : Any] = value as? [String : Any] {
                    if let success = json["success"] as? Bool, success == true, let hasMoreRows = json["has_more_rows"] as? Bool, let companyObjs = json["companies"] as? [[String : Any]] {
                        var companies = [Company]()
                        for companyObj in companyObjs {
                            if let company = Company(object: companyObj) {
                                companies.append(company)
                            }
                        }
                        completion(true, companies, hasMoreRows, nil)
                    } else {
                        completion(false, nil, nil, "Some problems occurred, please try again.")
                    }
                } else {
                    completion(false, nil, nil, value as? String ?? "Some problems occurred, please try again.")
                }
            case .failure(let error):
                print(error)
                completion(false, nil, nil, "Some problems occurred, please try again.")
            }
        }
    }
    
    func loadHistories(pageLimit: Int, offset: Int, keyword: String, completion: @escaping (_ success: Bool, _ histories: [History]?, _ hasMoreRows: Bool?, _ error: String?) -> Void) {
        let url = "\(SERVER_URL)/index.php/api/apis/load_histories"
        
        let headers: HTTPHeaders = [
            "Accept": "application/json",
            "Content-Type" :"application/x-www-form-urlencoded",
            "X-API-KEY": "CLOUDTENLABS_WANG",
            "Authorization": "Basic bW9iaWxlX3VzZXI6Y2hvcmVvYm9vaw=="
        ]
        
        let parameters: Parameters = [
            "userId": Constants.shared.loggedInUser!.id!,
            "pageLimit": pageLimit,
            "offset": offset,
            "keyword": keyword
        ]
        
        AF.request(url, method: .get, parameters: parameters, encoding: URLEncoding.queryString, headers: headers).responseJSON { (response) in
            switch response.result {
            case .success(let value):
                if let json : [String : Any] = value as? [String : Any] {
                    if let success = json["success"] as? Bool, success == true, let hasMoreRows = json["has_more_rows"] as? Bool, let historyObjs = json["histories"] as? [[String : Any]] {
                        var histories = [History]()
                        for historyObj in historyObjs {
                            if let history = History(object: historyObj) {
                                histories.append(history)
                            }
                        }
                        completion(true, histories, hasMoreRows, nil)
                    } else {
                        completion(false, nil, nil, "Some problems occurred, please try again.")
                    }
                } else {
                    completion(false, nil, nil, value as? String ?? "Some problems occurred, please try again.")
                }
            case .failure(let error):
                print(error)
                completion(false, nil, nil, "Some problems occurred, please try again.")
            }
        }
    }
    
    func deleteHistory(historyId: Int, completion: @escaping (_ success: Bool, _ error: String?) -> Void) {
        let url = "\(SERVER_URL)/index.php/api/apis/delete_history/\(historyId)"
        
        let parameters: Parameters = [ : ]

        let headers: HTTPHeaders = [
            "Accept": "application/json",
            "Content-Type" :"application/x-www-form-urlencoded",
            "X-API-KEY": "CLOUDTENLABS_WANG",
            "Authorization": "Basic bW9iaWxlX3VzZXI6Y2hvcmVvYm9vaw=="
        ]
        
        AF.request(url, method: .delete, parameters: parameters, encoding: URLEncoding.default, headers: headers, interceptor: nil, requestModifier: nil).responseJSON { (response) in
            switch response.result {
            case .success(let value):
                if let json : [String : Any] = value as? [String : Any] {
                    if let success = json["success"] as? Bool, success == true {
                        completion(true, nil)
                    } else {
                        if let message = json["message"] as? String {
                            completion(false, message)
                        } else {
                            completion(false, "Some problems occurred, please try again.")
                        }
                    }
                } else {
                    completion(false, value as? String ?? "Some problems occurred, please try again.")
                }
            case .failure( _):
                completion(false, "Some problems occurred, please try again.")
            }
        }
    }
    
    func favoriteCompany(userId: Int, companyId: Int, completion: @escaping (_ success: Bool, _ favoriteId: String?, _ error: String?) -> Void) {
        let url = "\(SERVER_URL)/index.php/api/apis/favorite_company"
        
        let parameters: Parameters = [
            "userId": userId,
            "companyId": companyId,
        ]

        let headers: HTTPHeaders = [
            "Accept": "application/json",
            "Content-Type" :"application/x-www-form-urlencoded",
            "X-API-KEY": "CLOUDTENLABS_WANG",
            "Authorization": "Basic bW9iaWxlX3VzZXI6Y2hvcmVvYm9vaw=="
        ]
        
        AF.request(url, method: .post, parameters: parameters, encoding: URLEncoding.default, headers: headers).responseJSON { (response) in
            switch response.result {
            case .success(let value):
                if let json : [String : Any] = value as? [String : Any] {
                    if let success = json["success"] as? Bool, let id = json["id"] as? Int, success == true {
                        completion(true, "\(id)", nil)
                    } else {
                        if let message = json["message"] as? String {
                            completion(false, nil, message)
                        } else {
                            completion(false, nil, "Some problems occurred, please try again.")
                        }
                    }
                } else {
                    completion(false, nil, value as? String ?? "Some problems occurred, please try again.")
                }
            case .failure( _):
                completion(false, nil, "Some problems occurred, please try again.")
            }
        }
    }
    
    func unfavoriteCompany(favoriteId: String, completion: @escaping (_ success: Bool, _ error: String?) -> Void) {
        let url = "\(SERVER_URL)/index.php/api/apis/unfavorite_company/\(favoriteId)"
        
        let parameters: Parameters = [ : ]

        let headers: HTTPHeaders = [
            "Accept": "application/json",
            "Content-Type" :"application/x-www-form-urlencoded",
            "X-API-KEY": "CLOUDTENLABS_WANG",
            "Authorization": "Basic bW9iaWxlX3VzZXI6Y2hvcmVvYm9vaw=="
        ]
        
        AF.request(url, method: .delete, parameters: parameters, encoding: URLEncoding.default, headers: headers, interceptor: nil, requestModifier: nil).responseJSON { (response) in
            switch response.result {
            case .success(let value):
                if let json : [String : Any] = value as? [String : Any] {
                    if let success = json["success"] as? Bool, success == true {
                        completion(true, nil)
                    } else {
                        if let message = json["message"] as? String {
                            completion(false, message)
                        } else {
                            completion(false, "Some problems occurred, please try again.")
                        }
                    }
                } else {
                    completion(false, value as? String ?? "Some problems occurred, please try again.")
                }
            case .failure( _):
                completion(false, "Some problems occurred, please try again.")
            }
        }
    }
    
    func addHistory(userId: Int, companyId: Int, completion: @escaping (_ success: Bool, _ error: String?) -> Void) {
        let url = "\(SERVER_URL)/index.php/api/apis/add_history_company"
        
        let parameters: Parameters = [
            "userId": userId,
            "companyId": companyId,
        ]

        let headers: HTTPHeaders = [
            "Accept": "application/json",
            "Content-Type" :"application/x-www-form-urlencoded",
            "X-API-KEY": "CLOUDTENLABS_WANG",
            "Authorization": "Basic bW9iaWxlX3VzZXI6Y2hvcmVvYm9vaw=="
        ]
        
        AF.request(url, method: .post, parameters: parameters, encoding: URLEncoding.default, headers: headers).responseJSON { (response) in
            switch response.result {
            case .success(let value):
                if let json : [String : Any] = value as? [String : Any] {
                    if let success = json["success"] as? Bool, success == true {
                        completion(true, nil)
                    } else {
                        if let message = json["message"] as? String {
                            completion(false, message)
                        } else {
                            completion(false, "Some problems occurred, please try again.")
                        }
                    }
                } else {
                    completion(false, value as? String ?? "Some problems occurred, please try again.")
                }
            case .failure( _):
                completion(false, "Some problems occurred, please try again.")
            }
        }
    }
    
    func addCompany(userId: Int, name: String, phone: String, email: String?, website: String?, photo: String?, completion: @escaping (_ success: Bool, _ error: String?) -> Void) {
        let url = "\(SERVER_URL)/index.php/api/apis/add_company"
        
        var parameters: Parameters = [
            "userId": userId,
            "name": name,
            "phone": phone,
        ]
        if email != nil {
            parameters["email"] = email
        }
        if website != nil {
            parameters["url"] = website
        }
        if photo != nil {
            parameters["photo"] = photo
        }

        let headers: HTTPHeaders = [
            "Accept": "application/json",
            "Content-Type" :"application/x-www-form-urlencoded",
            "X-API-KEY": "CLOUDTENLABS_WANG",
            "Authorization": "Basic bW9iaWxlX3VzZXI6Y2hvcmVvYm9vaw=="
        ]
        
        AF.request(url, method: .post, parameters: parameters, encoding: URLEncoding.default, headers: headers).responseJSON { (response) in
            switch response.result {
            case .success(let value):
                if let json : [String : Any] = value as? [String : Any] {
                    if let success = json["success"] as? Bool, success == true {
                        completion(true, nil)
                    } else {
                        if let message = json["message"] as? String {
                            completion(false, message)
                        } else {
                            completion(false, "Some problems occurred, please try again.")
                        }
                    }
                } else {
                    completion(false, value as? String ?? "Some problems occurred, please try again.")
                }
            case .failure( _):
                completion(false, "Some problems occurred, please try again.")
            }
        }
    }
    
}
