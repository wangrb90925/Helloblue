//
//  PrivacyViewController.swift
//  HelloBlue
//
//  Created by Mac on 11/4/21.
//

import UIKit
import WebKit

class PrivacyViewController: UIViewController {

    @IBOutlet weak var privacyWebView: WKWebView!
    
    override func viewDidLoad() {
        super.viewDidLoad()

        // Do any additional setup after loading the view.
        privacyWebView.load(NSURLRequest(url: NSURL(string: "https://www.helloblue.ai/privacy-policy")! as URL) as URLRequest)
        
    }
    
    @IBAction func onBackClicked(_ sender: Any) {
        let storyboard = UIStoryboard(name: "Home", bundle: nil)
        let viewController = storyboard.instantiateViewController(withIdentifier: "HomeViewController") as! HomeViewController
        
        let navigationController = UINavigationController.init(rootViewController: viewController)
        navigationController.setNavigationBarHidden(true, animated: false)

        self.sideMenuViewController?.contentViewController = navigationController
        self.sideMenuViewController?.hideMenuViewController()
    }
    
}
