//
//  EditProfileViewController.swift
//  HelloBlue
//
//  Created by Mac on 11/4/21.
//

import UIKit

class EditProfileViewController: UIViewController, UINavigationControllerDelegate {

    @IBOutlet weak var contentScrollView: UIScrollView!
    @IBOutlet weak var firstNameTextField: UITextField!
    @IBOutlet weak var lastNameTextField: UITextField!
    @IBOutlet weak var phoneTextField: UITextField!
    @IBOutlet weak var emailTextField: UITextField!
    @IBOutlet weak var photoImageView: UIImageView!
    
    var imagePicked: UIImage? = nil
    
    override func viewDidLoad() {
        super.viewDidLoad()

        let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(dismissKeyboard))
        self.view.addGestureRecognizer(tapGestureRecognizer)
        
        NotificationCenter.default.addObserver(self, selector: #selector(keyboardWillShow), name: UIResponder.keyboardWillShowNotification, object: nil)
        NotificationCenter.default.addObserver(self, selector: #selector(keyboardWillHide), name: UIResponder.keyboardWillHideNotification, object: nil)
    }
    
    func loadProfile() {
        firstNameTextField.text = Constants.shared.loggedInUser?.firstName
        lastNameTextField.text = Constants.shared.loggedInUser?.lastName
        phoneTextField.text = Constants.shared.loggedInUser?.phone
        emailTextField.text = Constants.shared.loggedInUser?.email
        photoImageView.sd_setImage(with: URL(string: "\(SERVER_URL)/uploads/\(Constants.shared.loggedInUser!.photo ?? "")"), placeholderImage: UIImage(named: "img_photo_placeholder"), options: [], completed: nil)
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
        
        loadProfile()
        contentScrollView.contentSize = CGSize(width: contentScrollView.frame.size.width, height: 871)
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
    
    @IBAction func onSaveClicked(_ sender: Any) {
        self.view.endEditing(true)
        
        guard let firstName = firstNameTextField.text, !firstName.isEmpty else {
            Functions.shared.showToast(message: "Please enter your first name.")
            return
        }
        guard let lastName = lastNameTextField.text, !lastName.isEmpty else {
            Functions.shared.showToast(message: "Please enter your last name.")
            return
        }
        guard let phone = phoneTextField.text, !phone.isEmpty else {
            Functions.shared.showToast(message: "Please enter your phone number.")
            return
        }
        guard let email = emailTextField.text, !email.isEmpty else {
            Functions.shared.showToast(message: "Please enter your email address.")
            return
        }
        guard Functions.shared.isValidEmail(email) else {
            Functions.shared.showToast(message: "Please enter a valid email address.")
            return
        }
        
        if imagePicked != nil {
            let timestamp = Date().currentTimeMillis()

            Functions.shared.showActivity(message: "")
            Apis.shared.uploadFile(data: imagePicked!.jpegData(compressionQuality: 0.5)! , mime: "image/jpeg", name: "\(timestamp).jpeg") { (success, file, error) in
                if success {
                    self.onUpdateProfile(firstName: firstName, lastName: lastName, phone: phone, photo: file!, email: email)
                } else {
                    Functions.shared.hideActivity()
                    Functions.shared.showToast(message: error!)
                }
            }
        } else {
            onUpdateProfile(firstName: firstName, lastName: lastName, phone: phone, photo: nil, email: email)
        }
    }
    
    func onUpdateProfile(firstName: String, lastName: String, phone: String, photo: String?, email: String) {
        Apis.shared.updateUser(userId: Constants.shared.loggedInUser!.id, firstName: firstName, lastName: lastName, phone: phone, email: email, photo: photo) { (success, error) in
            Functions.shared.hideActivity()
            if success {
                Constants.shared.loggedInUser!.firstName = firstName
                Constants.shared.loggedInUser!.lastName = lastName
                Constants.shared.loggedInUser!.phone = phone
                Constants.shared.loggedInUser!.photo = photo
                Constants.shared.loggedInUser!.email = email
                
                Functions.shared.showToast(message: "You have successfully changed your profile!")
            } else {
                Functions.shared.showToast(message: error!)
            }
        }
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

extension EditProfileViewController: UIImagePickerControllerDelegate {

    public func imagePickerController(_ picker: UIImagePickerController, didFinishPickingMediaWithInfo info: [UIImagePickerController.InfoKey: Any]) {
        guard let image = info[.editedImage] as? UIImage else {
            return
        }
        photoImageView.image = image
        imagePicked = image
        picker.dismiss(animated: true, completion: nil)
    }
    
}

extension EditProfileViewController: UITextFieldDelegate {
    
    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        if textField == firstNameTextField {
            lastNameTextField.becomeFirstResponder()
        } else if textField == lastNameTextField {
            phoneTextField.becomeFirstResponder()
        } else if textField == phoneTextField {
            emailTextField.becomeFirstResponder()
        } else if textField == emailTextField {
            emailTextField.resignFirstResponder()
        }
        return true
    }
    
}
