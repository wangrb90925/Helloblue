//
//  HistoryTableViewCell.swift
//  HelloBlue
//
//  Created by Mac on 11/4/21.
//

import UIKit

protocol HistoryTableViewCellDelegate: NSObjectProtocol {
    func onFavoriteCompanyClicked(companyId: Int, historyId: Int)
    func onUnfavoriteCompanyClicked(companyId: Int, historyId: Int, favoriteId: String)
    func onDeleteHistoryCompanyClicked(historyId: Int)
}

class HistoryTableViewCell: UITableViewCell {

    @IBOutlet weak var photoImageView: UIImageView!
    @IBOutlet weak var nameLabel: UILabel!
    @IBOutlet weak var likeButton: UIButton!
    @IBOutlet weak var timeLabel: UILabel!
    @IBOutlet weak var phoneButton: UIButton!
    @IBOutlet weak var emailButton: UIButton!
    @IBOutlet weak var websiteButton: UIButton!
    
    var delegate: HistoryTableViewCellDelegate?
    var history: History!
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }
    
    func initCell(history: History) {
        self.history = history
        
        photoImageView.sd_setImage(with: URL(string: "\(SERVER_URL)/uploads/\(history.company!.photo ?? "")"), placeholderImage: UIImage(named: "img_business_placeholder"), options: [], completed: nil)
        nameLabel.text = history.company!.name
        phoneButton.setTitle(history.company!.phone ?? "N/A", for: .normal)
        emailButton.setTitle(history.company!.email ?? "N/A", for: .normal)
        websiteButton.setTitle(history.company!.url ?? "N/A", for: .normal)
        
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "E, d MMM yyyy HH:mm a"
        timeLabel.text = dateFormatter.string(from: history.createdAt!)
        likeButton.isSelected = history.company!.favoriteId != nil
    }

    @IBAction func onLikeClicked(_ sender: Any) {
        if history.company!.favoriteId == nil {
            delegate?.onFavoriteCompanyClicked(companyId: history.company!.id, historyId: history.id)
        } else {
            delegate?.onUnfavoriteCompanyClicked(companyId: history.company!.id, historyId: history.id, favoriteId: history.company!.favoriteId!)
        }
    }
    
    @IBAction func onDeleteClicked(_ sender: Any) {
        delegate?.onDeleteHistoryCompanyClicked(historyId: history.id)
    }
    
    @IBAction func onPhoneClicked(_ sender: Any) {
        guard let url = URL(string: "tel://" + history.company!.phone!), UIApplication.shared.canOpenURL(url) else {
            Functions.shared.showToast(message: "The phone number is not valid.")
            return
        }
        UIApplication.shared.open(url)
        Apis.shared.addHistory(userId: Constants.shared.loggedInUser!.id, companyId: history.company!.id) { (success, error) in
            if success {
                print("Success to add to history")
            } else {
                print(error!)
            }
        }
    }
    
    @IBAction func onEmailClicked(_ sender: Any) {
        guard let email = history.company!.email else {
            return
        }
        guard let url = URL(string: "mailto://" + email), UIApplication.shared.canOpenURL(url) else {
            Functions.shared.showToast(message: "The email address is not valid.")
            return
        }
        UIApplication.shared.open(url)
    }
    
    @IBAction func onWebsiteClicked(_ sender: Any) {
        guard let website = history.company!.url else {
            return
        }
        guard let url = URL(string: website), UIApplication.shared.canOpenURL(url) else {
            Functions.shared.showToast(message: "The website url is not valid.")
            return
        }
        UIApplication.shared.open(url)
    }
    
}
