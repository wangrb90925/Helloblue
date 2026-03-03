//
//  CompanyTableViewCell.swift
//  HelloBlue
//
//  Created by Mac on 11/4/21.
//

import UIKit

protocol CompanyTableViewCellDelegate: NSObjectProtocol {
    func onFavoriteCompanyClicked(companyId: Int)
    func onUnfavoriteCompanyClicked(companyId: Int, favoriteId: String)
}

class CompanyTableViewCell: UITableViewCell {

    @IBOutlet weak var photoImageView: UIImageView!
    @IBOutlet weak var nameLabel: UILabel!
    @IBOutlet weak var likeButton: UIButton!
    @IBOutlet weak var phoneButton: UIButton!
    @IBOutlet weak var emailButton: UIButton!
    @IBOutlet weak var websiteButton: UIButton!
    
    var delegate: CompanyTableViewCellDelegate?
    var company: Company!
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }
    
    func initCell(company: Company) {
        self.company = company
        photoImageView.sd_setImage(with: URL(string: "\(SERVER_URL)/uploads/\(company.photo ?? "")"), placeholderImage: UIImage(named: "img_business_placeholder"), options: [], completed: nil)
        nameLabel.text = company.name
        phoneButton.setTitle(company.phone ?? "N/A", for: .normal)
        emailButton.setTitle(company.email ?? "N/A", for: .normal)
        websiteButton.setTitle(company.url ?? "N/A", for: .normal)
        likeButton.isSelected = company.favoriteId != nil
    }

    @IBAction func onLikeClicked(_ sender: Any) {
        if company.favoriteId == nil {
            delegate?.onFavoriteCompanyClicked(companyId: company.id)
        } else {
            delegate?.onUnfavoriteCompanyClicked(companyId: company.id, favoriteId: company.favoriteId!)
        }
    }
    
    @IBAction func onPhoneClicked(_ sender: Any) {
        guard let url = URL(string: "tel://" + company.phone!), UIApplication.shared.canOpenURL(url) else {
            Functions.shared.showToast(message: "The phone number is not valid.")
            return
        }
        UIApplication.shared.open(url)
        Apis.shared.addHistory(userId: Constants.shared.loggedInUser!.id, companyId: company.id) { (success, error) in
            if success {
                print("Success to add to history")
            } else {
                print(error!)
            }
        }
    }
    
    @IBAction func onEmailClicked(_ sender: Any) {
        guard let email = company.email else {
            return
        }
        guard let url = URL(string: "mailto://" + email), UIApplication.shared.canOpenURL(url) else {
            Functions.shared.showToast(message: "The email address is not valid.")
            return
        }
        UIApplication.shared.open(url)
    }
    
    @IBAction func onWebsiteClicked(_ sender: Any) {
        guard let website = company.url else {
            return
        }
        guard let url = URL(string: website), UIApplication.shared.canOpenURL(url) else {
            Functions.shared.showToast(message: "The website url is not valid.")
            return
        }
        UIApplication.shared.open(url)
    }
    
}
