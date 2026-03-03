//
//  AppDelegate.swift
//  HelloBlue
//
//  Created by Mac on 11/3/21.
//

import UIKit

@main
class AppDelegate: UIResponder, UIApplicationDelegate, SSASideMenuDelegate {

    var window: UIWindow?
    var preference: ToolTipPreferences?

    func shared() -> AppDelegate {
        return UIApplication.shared.delegate as! AppDelegate
    }
    
    func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]?) -> Bool {
//        checkLoginStatus()
        
//        let gradientColor = UIColor(red: 0.886, green: 0.922, blue: 0.941, alpha: 1.000)
//        let gradientColor2 = UIColor(red: 0.812, green: 0.851, blue: 0.875, alpha: 1.000)
        let gradientColor = UIColor.init(named: "PrimaryColor")!
        let gradientColor2 = UIColor.init(named: "PrimaryColor")!
        preference = ToolTipPreferences()
        preference!.drawing.bubble.gradientColors = [gradientColor, gradientColor2]
        preference!.drawing.arrow.tipCornerRadius = 0
        preference!.drawing.message.color = .black
        
        return true
    }
    
    func checkLoginStatus() {
        let userDefaults = UserDefaults.standard
        if let email = userDefaults.string(forKey: "email"), let password = userDefaults.string(forKey: "password") {
            Apis.shared.login(email: email, password: password) { (success, user, error) in
                if success {
                    Constants.shared.loggedInUser = user!
                    self.login(animated: false)
                } else {
//                    self.logout(animated: false)
                }
            }
        } else {
//            self.logout(animated: false)
        }
    }

    func application(_ app: UIApplication, open url: URL, options: [UIApplication.OpenURLOptionsKey : Any] = [:]) -> Bool {
        return true
    }
    
    func application(_ application: UIApplication, continue userActivity: NSUserActivity, restorationHandler: @escaping ([UIUserActivityRestoring]?) -> Void) -> Bool {
        return true
    }
    
    func applicationWillResignActive(_ application: UIApplication) {
        // Sent when the application is about to move from active to inactive state. This can occur for certain types of temporary interruptions (such as an incoming phone call or SMS message) or when the user quits the application and it begins the transition to the background state.
        // Use this method to pause ongoing tasks, disable timers, and invalidate graphics rendering callbacks. Games should use this method to pause the game.
    }

    func applicationDidEnterBackground(_ application: UIApplication) {
        // Use this method to release shared resources, save user data, invalidate timers, and store enough application state information to restore your application to its current state in case it is terminated later.
        // If your application supports background execution, this method is called instead of applicationWillTerminate: when the user quits.
    }

    func applicationWillEnterForeground(_ application: UIApplication) {
        // Called as part of the transition from the background to the active state; here you can undo many of the changes made on entering the background.
    }

    func applicationDidBecomeActive(_ application: UIApplication) {
        // Restart any tasks that were paused (or not yet started) while the application was inactive. If the application was previously in the background, optionally refresh the user interface.
    }

    func applicationWillTerminate(_ application: UIApplication) {
        // Called when the application is about to terminate. Save data if appropriate. See also applicationDidEnterBackground:.
//        if let indexPath = indexPathForVisibleRow {
//            UserDefaults.standard.setValue(indexPath.row, forKey: "last_visible_row")
//            UserDefaults.standard.synchronize()
//        }
    }

    func application(_ application: UIApplication, didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data) {
        print("Device Token: \(deviceToken)")
    }
    
    func application(_ application: UIApplication, didFailToRegisterForRemoteNotificationsWithError error: Error) {
        print("Failed to register: \(error)")
    }
    
    func login(animated: Bool) {
        let storyboard = UIStoryboard.init(name: "Home", bundle: nil)
        let viewController = storyboard.instantiateViewController(identifier: "HomeViewController") as! HomeViewController
        let navigationController = UINavigationController(rootViewController: viewController)
        navigationController.setNavigationBarHidden(true, animated: false)
        
        let rightMenuViewController = storyboard.instantiateViewController(withIdentifier: "RightMenuViewController") as! RightMenuViewController
        let sideMenu = SSASideMenu(contentViewController: navigationController, rightMenuViewController: rightMenuViewController)
        
        sideMenu.configure(SSASideMenu.MenuViewEffect(fade: true, scale: true, scaleBackground: false))
        sideMenu.configure(SSASideMenu.ContentViewEffect(alpha: 1.0, scale: 1.0))
        sideMenu.configure(SSASideMenu.ContentViewShadow.init(enabled: true, color: UIColor.black, offset: CGSize.init(width: -1, height: 0), opacity: 0.6, radius: 4.0))
        sideMenu.delegate = self
        
        if animated {
            UIView.transition(with: self.window!, duration: 0.5, options: .transitionFlipFromRight, animations: {
                self.window?.rootViewController = sideMenu
                self.window?.makeKeyAndVisible()
            }, completion: nil)
        } else {
            self.window?.rootViewController = sideMenu
            self.window?.makeKeyAndVisible()
        }
    }
        
    func logout(animated: Bool) {
        let storyboard = UIStoryboard.init(name: "Main", bundle: nil)
        let viewController = storyboard.instantiateViewController(withIdentifier: "LogInViewController") as! LogInViewController
        let navigationController = UINavigationController.init(rootViewController: viewController)
        navigationController.setNavigationBarHidden(true, animated: false)

        if animated {
            UIView.transition(with: self.window!, duration: 0.5, options: .transitionFlipFromRight, animations: {
                self.window?.rootViewController = navigationController
                self.window?.makeKeyAndVisible()
            }, completion: nil)
        } else {
            DispatchQueue.main.async {
                self.window?.rootViewController = navigationController
                self.window?.makeKeyAndVisible()
            }
        }
    }
    
    func onboard() {
        let storyboard = UIStoryboard.init(name: "Main", bundle: nil)
        let viewController = storyboard.instantiateViewController(withIdentifier: "OnboardViewController") as! OnboardViewController
        let navigationController = UINavigationController.init(rootViewController: viewController)
        navigationController.setNavigationBarHidden(true, animated: false)

        self.window?.rootViewController = navigationController
        self.window?.makeKeyAndVisible()
    }

}

