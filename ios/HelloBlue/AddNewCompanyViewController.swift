//
//  AddNewCompanyViewController.swift
//  HelloBlue
//
//  Created by Mac on 11/4/21.
//

import UIKit

class AddNewCompanyViewController: UIViewController, UINavigationControllerDelegate {

    @IBOutlet weak var photoImageView: UIImageView!
    @IBOutlet weak var companyTextField: UITextField!
    @IBOutlet weak var phoneTextField: UITextField!
    @IBOutlet weak var urlTextField: UITextField!
    @IBOutlet weak var contentScrollView: UIScrollView!
    @IBOutlet weak var emailTextField: UITextField!
    
    var imagePicked: UIImage? = nil
    
    override func viewDidLoad() {
        super.viewDidLoad()

        let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(dismissKeyboard))
        self.view.addGestureRecognizer(tapGestureRecognizer)
        
        NotificationCenter.default.addObserver(self, selector: #selector(keyboardWillShow), name: UIResponder.keyboardWillShowNotification, object: nil)
        NotificationCenter.default.addObserver(self, selector: #selector(keyboardWillHide), name: UIResponder.keyboardWillHideNotification, object: nil)
    }
    
    deinit {
        NotificationCenter.default.removeObserver(self)
    }
    
    @objc func keyboardWillShow(notification: NSNotification) {
        guard let keyboardSize = (notification.userInfo?[UIResponder.keyboardFrameEndUserInfoKey] as? NSValue)?.cgRectValue
        else { return }

        let contentInsets = UIEdgeInsets(top: 0.0, left: 0.0, bottom: keyboardSize.height , right: 0.0)
        contentScrollView.contentInset = contentInsets
        contentScrollView.scrollIndicatorInsets = contentInsets
    }

    @objc func keyboardWillHide(notification: NSNotification) {
        let contentInsets = UIEdgeInsets(top: 0.0, left: 0.0, bottom: 0.0, right: 0.0)

        contentScrollView.contentInset = contentInsets
        contentScrollView.scrollIndicatorInsets = contentInsets
    }
    
    @objc func dismissKeyboard() {
        self.view.endEditing(true)
    }
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        
        contentScrollView.contentSize = CGSize(width: contentScrollView.frame.size.width, height: 871)
    }    
    
    @IBAction func onBackClicked(_ sender: Any) {
        self.navigationController?.popViewController(animated: true)
    }

    @IBAction func onSaveClicked(_ sender: Any) {
        self.view.endEditing(true)
        
        guard let name = companyTextField.text, !name.isEmpty else {
            Functions.shared.showToast(message: "Please enter the company name.")
            return
        }
        guard let phone = phoneTextField.text, !phone.isEmpty else {
            Functions.shared.showToast(message: "Please enter a phone number.")
            return
        }
        
        if imagePicked != nil {
            let timestamp = Date().currentTimeMillis()

            Functions.shared.showActivity(message: "")
            Apis.shared.uploadFile(data: imagePicked!.jpegData(compressionQuality: 0.5)! , mime: "image/jpeg", name: "\(timestamp).jpeg") { (success, file, error) in
                if success {
                    self.onAddNewCompany(name: name, phone: phone, email: self.emailTextField.text, url: self.urlTextField.text, photo: file)
                } else {
                    Functions.shared.hideActivity()
                    Functions.shared.showToast(message: error!)
                }
            }
        } else {
            Functions.shared.showActivity(message: "")
            onAddNewCompany(name: name, phone: phone, email: emailTextField.text, url: urlTextField.text, photo: nil)
        }
    }
    
    func onAddNewCompany(name: String, phone: String, email: String?, url: String?, photo: String?) {
        Apis.shared.addCompany(userId: Constants.shared.loggedInUser!.id, name: name, phone: phone, email: email, website: url, photo: phone) { (success, error) in
            Functions.shared.hideActivity()
            if success {
                Functions.shared.showToast(message: "You've added the company successfully!")
                self.companyTextField.text = ""
                self.phoneTextField.text = ""
                self.emailTextField.text = ""
                self.urlTextField.text = ""
            } else {
                Functions.shared.showToast(message: error!)
            }
        }
    }
    
    @IBAction func onUploadClicked(_ sender: Any) {
        let alert = UIAlertController(title: nil, message: nil, preferredStyle: .actionSheet)
        
        alert.addAction(UIAlertAction(title: "Take Picture", style: .default , handler:{ (UIAlertAction)in
            let pickerController = UIImagePickerController()
            pickerController.delegate = self
            pickerController.allowsEditing = true
            pickerController.mediaTypes = ["public.image"]
            pickerController.sourceType = .camera
            self.present(pickerController, animated: true, completion: nil)
        }))
        alert.addAction(UIAlertAction(title: "From Library", style: .default , handler:{ (UIAlertAction)in
            let pickerController = UIImagePickerController()
            pickerController.delegate = self
            pickerController.allowsEditing = true
            pickerController.mediaTypes = ["public.image"]
            pickerController.sourceType = .photoLibrary
            self.present(pickerController, animated: true, completion: nil)
        }))
        alert.addAction(UIAlertAction(title: "Cancel", style: .cancel , handler: nil))

        self.present(alert, animated: true)
    }
    
}

extension AddNewCompanyViewController: UIImagePickerControllerDelegate {

    public func imagePickerController(_ picker: UIImagePickerController, didFinishPickingMediaWithInfo info: [UIImagePickerController.InfoKey: Any]) {
        guard let image = info[.editedImage] as? UIImage else {
            return
        }
        photoImageView.image = image
        imagePicked = image
        picker.dismiss(animated: true, completion: nil)
    }
    
}

extension AddNewCompanyViewController: UITextFieldDelegate {
    
    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        if textField == companyTextField {
            phoneTextField.becomeFirstResponder()
        } else if textField == phoneTextField {
            emailTextField.becomeFirstResponder()
        } else if textField == emailTextField {
            urlTextField.becomeFirstResponder()
        } else if textField == urlTextField {
            urlTextField.resignFirstResponder()
        }
        return true
    }
    
}
