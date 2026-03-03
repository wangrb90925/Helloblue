//
//  OnboardViewController.swift
//  HelloBlue
//
//  Created by Mac on 11/3/21.
//

import UIKit

class OnboardViewController: UIViewController {

    @IBOutlet weak var contentScrollView: UIScrollView!
    
    @IBOutlet weak var onboardFirstView: UIView!
    @IBOutlet weak var onboardSecondView: UIView!
    @IBOutlet weak var onboardThirdView: UIView!
    
    @IBOutlet weak var caretView: UIView!
    
    override func viewDidLoad() {
        super.viewDidLoad()

        // Do any additional setup after loading the view.
    }

    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        
        contentScrollView.contentSize = CGSize(width: contentScrollView.bounds.width * 3, height: contentScrollView.bounds.height)
        onboardFirstView.frame.origin.x = 0
        onboardSecondView.frame.origin.x = contentScrollView.bounds.width
        onboardThirdView.frame.origin.x = contentScrollView.bounds.width * 2
    }
    
    func setCaretPosition(_ index: Int) {
        UIView.animate(withDuration: 0.1) {
            self.caretView.frame.origin.x = CGFloat(index * 50)
        } completion: { (completed) in
            
        }
    }
    
    @IBAction func onContinueClicked(_ sender: Any) {
        let viewController = self.storyboard?.instantiateViewController(identifier: "LogInViewController") as! LogInViewController
        self.navigationController?.pushViewController(viewController, animated: true)
    }
    
}

extension OnboardViewController: UIScrollViewDelegate {
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let pageIndex = round(scrollView.contentOffset.x / contentScrollView.bounds.width)
        setCaretPosition(Int(pageIndex))
    }
    
}
