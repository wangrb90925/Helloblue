//
//  LeftMenuViewController.swift
//  SSASideMenuExample
//
//  Created by Sebastian Andersen on 20/10/14.
//  Copyright (c) 2015 Sebastian Andersen. All rights reserved.
//

import Foundation
import UIKit
import SDWebImage

class RightMenuViewController: UIViewController {
    
    @IBOutlet weak var menuTableView: UITableView!
    @IBOutlet weak var photoImageView: UIImageView!
    @IBOutlet weak var nameLabel: UILabel!
    
    var cellIdentifiers = ["EditCell", "ChangePasswordCell", "CompaniesCell", "FavoritesCell", "HistoryCell", "PrivacyCell", "EmptyCell", "LogOutCell", "DeleteAccountCell"]
    var selectedIndex = 0
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        menuTableView.reloadData()        
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        menuTableView.tableFooterView = UIView()
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        menuTableView.reloadData()
        loadProfile()
    }
    
    override func didReceiveMemoryWarning() {
        super.didReceiveMemoryWarning()
        // Dispose of any resources that can be recreated.
    }
    
    func loadProfile() {
        nameLabel.text = Constants.shared.loggedInUser!.firstName! + " " + Constants.shared.loggedInUser!.lastName!
        photoImageView.sd_setImage(with: URL(string: "\(SERVER_URL)/uploads/\(Constants.shared.loggedInUser!.photo ?? "")"), placeholderImage: UIImage(named: "img_photo_placeholder"), options: [], completed: nil)
    }
    
    @IBAction func closeButtonClicked(_ sender: Any) {
        hideRightMenuViewController()
    }
    
    func deleteButtonClicked() {
        let alert = UIAlertController(title: "Delete Account", message: "Are you sure you want to delete your account?", preferredStyle: .actionSheet)
            
        alert.addAction(UIAlertAction(title: "Delete", style: .destructive , handler:{ (UIAlertAction) in
            Functions.shared.showActivity(message: "")
            Apis.shared.deleteAccount(id: Constants.shared.loggedInUser!.id) { success, error in
                Functions.shared.hideActivity()
                if success {
                    Functions.shared.saveLoginCredential(provider: "", identifier: "", username: "", password: "")
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                        AppDelegate().shared().logout(animated: true)
                    }
                } else {
                    Functions.shared.showToast(message: error!)
                }
            }
        }))
        
        alert.addAction(UIAlertAction(title: "No", style: .default , handler:{ (UIAlertAction)in
            print("User click Edit button")
        }))

        alert.addAction(UIAlertAction(title: "Cancel", style: .cancel, handler:{ (UIAlertAction)in
            print("User click Dismiss button")
        }))

        self.present(alert, animated: true, completion: {
            print("completion block")
        })
    }
    
}

// MARK : TableViewDataSource & Delegate Methods
extension RightMenuViewController: UITableViewDelegate, UITableViewDataSource {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return cellIdentifiers.count
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if cellIdentifiers[indexPath.row] == "EmptyCell" {
            return 39
        } else {
            return 78
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withIdentifier: cellIdentifiers[indexPath.row], for: indexPath)
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: true)
        
        let storyboard = UIStoryboard.init(name: "Home", bundle: nil)
        var viewController: UIViewController?
        
        if cellIdentifiers[indexPath.row] == "EditCell" {
            selectedIndex = 0
            tableView.reloadData()
            
            viewController = storyboard.instantiateViewController(withIdentifier: "EditProfileViewController") as! EditProfileViewController
        } else if cellIdentifiers[indexPath.row] == "CompaniesCell" {
            selectedIndex = 1
            tableView.reloadData()
            
            viewController = storyboard.instantiateViewController(withIdentifier: "CompaniesViewController") as! CompaniesViewController
        } else if cellIdentifiers[indexPath.row] == "ChangePasswordCell" {
            selectedIndex = 2
            tableView.reloadData()
            
            viewController = storyboard.instantiateViewController(withIdentifier: "ChangePasswordViewController") as! ChangePasswordViewController
        }  else if cellIdentifiers[indexPath.row] == "FavoritesCell" {
            selectedIndex = 2
            tableView.reloadData()
            
            viewController = storyboard.instantiateViewController(withIdentifier: "FavoritesViewController") as! FavoritesViewController
        } else if cellIdentifiers[indexPath.row] == "PrivacyCell" {
//            selectedIndex = 2
//            tableView.reloadData()
//
//            viewController = storyboard.instantiateViewController(withIdentifier: "PrivacyViewController") as! PrivacyViewController
            guard let url = URL(string: "https://www.helloblue.ai/privacy-policy") else { return }
            UIApplication.shared.open(url)
            return
        } else if cellIdentifiers[indexPath.row] == "HistoryCell" {
            selectedIndex = 2
            tableView.reloadData()
            
            viewController = storyboard.instantiateViewController(withIdentifier: "HistoryViewController") as! HistoryViewController
        } else if cellIdentifiers[indexPath.row] == "LogOutCell" {
            Functions.shared.saveLoginCredential(provider: "", identifier: "", username: "", password: "")
            
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                AppDelegate().shared().logout(animated: true)
            }
        } else if cellIdentifiers[indexPath.row] == "DeleteAccountCell" {
            deleteButtonClicked()
        }
        
        guard let vc = viewController else { return }
        
        let navigationController = UINavigationController.init(rootViewController: vc)
        navigationController.setNavigationBarHidden(true, animated: false)

        self.sideMenuViewController?.contentViewController = navigationController
        self.sideMenuViewController?.hideMenuViewController()
    }
    
}
