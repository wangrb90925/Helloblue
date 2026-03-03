//
//  CompaniesViewController.swift
//  HelloBlue
//
//  Created by Mac on 11/4/21.
//

import UIKit

class CompaniesViewController: UIViewController {
    
    enum TableSection: Int {
        case companyList
        case loaderView
    }
    
    @IBOutlet weak var contentTableView: UITableView!
    @IBOutlet weak var searchTextField: UITextField!
    
    private var companies = [Company]() {
        didSet {
            DispatchQueue.main.async { [weak self] in
                self?.contentTableView.reloadData()
            }
        }
    }
    private var pageLimit = 50
    private let refreshControl = UIRefreshControl()
    private var hasMoreRows = true
    private var keyword = ""
    
    private var phoneButton: UIButton?
    private var emailButton: UIButton?
    private var websiteButton: UIButton?

    override func viewDidLoad() {
        super.viewDidLoad()

        contentTableView.register(UINib(nibName: "CompanyTableViewCell", bundle: nil), forCellReuseIdentifier: "CompanyTableViewCell")
        if #available(iOS 10.0, *) {
            contentTableView.refreshControl = refreshControl
        } else {
            contentTableView.addSubview(refreshControl)
        }
        refreshControl.addTarget(self, action: #selector(reloadCompanies(_:)), for: .valueChanged)
        loadCompanies(offset: 0, keyword: keyword)
    }
    
    @objc private func reloadCompanies(_ sender: Any) {
        keyword = searchTextField.text ?? ""
        loadCompanies(offset: 0, keyword: keyword)
    }
    
    private func loadCompanies(offset: Int, keyword: String, completed: ((Bool) -> Void)? = nil) {
        Apis.shared.loadCompanies(pageLimit: pageLimit, offset: offset, keyword: keyword) { (success, companies, hasMoreRows, error) in
            self.refreshControl.endRefreshing()
            if success {
                if offset == 0 {
                    self.companies = companies!
                    self.contentTableView.reloadData()
                } else {
                    self.appendCompanies(newCompanies: companies!)
                }
                self.hasMoreRows = hasMoreRows!
                completed?(true)
            } else {
                print(error!)
                completed?(false)
            }
        }
    }

    func appendCompanies(newCompanies: [Company]) {
        let filteredCompanies = newCompanies.filter {
            !isCompanyAdded(company: $0)
        }
        companies.append(contentsOf: filteredCompanies)
        contentTableView.reloadData()
    }
    
    func isCompanyAdded(company: Company) -> Bool {
        if companies.contains(where: {item in item.id == company.id}) {
            return true
        } else {
            return false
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
    
    @IBAction func onAddNewCompanyClicked(_ sender: Any) {
        let storyboard = UIStoryboard(name: "Home", bundle: nil)
        let viewController = storyboard.instantiateViewController(identifier: "AddNewCompanyViewController") as! AddNewCompanyViewController
        self.navigationController?.pushViewController(viewController, animated: true)
    }
    
    func indexOfCompany(companyId: Int) -> Int {
        for i in 0..<companies.count {
            if companies[i].id == companyId {
                return i
            }
        }
        return -1
    }
    
}

extension CompaniesViewController: CompanyTableViewCellDelegate {
    
    func onFavoriteCompanyClicked(companyId: Int) {
        Functions.shared.showActivity(message: "")
        Apis.shared.favoriteCompany(userId: Constants.shared.loggedInUser!.id, companyId: companyId) { (success, favoriteId, error) in
            Functions.shared.hideActivity()
            if success {
                let index = self.indexOfCompany(companyId: companyId)
                self.companies[index].favoriteId = favoriteId!
                self.contentTableView.reloadData()
            } else {
                Functions.shared.showToast(message: error!)
            }
        }
    }
    
    func onUnfavoriteCompanyClicked(companyId: Int, favoriteId: String) {
        Functions.shared.showActivity(message: "")
        Apis.shared.unfavoriteCompany(favoriteId: favoriteId) { (success, error) in
            Functions.shared.hideActivity()
            if success {
                let index = self.indexOfCompany(companyId: companyId)
                self.companies[index].favoriteId = nil
                self.contentTableView.reloadData()
            } else {
                Functions.shared.showToast(message: error!)
            }
        }
    }
    
}

extension CompaniesViewController: UITableViewDataSource, UITableViewDelegate {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return hasMoreRows ? 2 : 1
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        guard let tableSection = TableSection(rawValue: section) else { return 0 }
        switch tableSection {
        case .companyList:
            if companies.count == 0 {
                contentTableView.setEmptyMessage("No companies found")
            } else {
                contentTableView.restore()
            }
            return companies.count
        case .loaderView:
            return companies.count >= pageLimit ? 1 : 0
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        guard let tableSection = TableSection(rawValue: indexPath.section) else { return 0 }
        switch tableSection {
        case .companyList:
            return 160
        case .loaderView:
            return 50
        }
    }
    
    private func showTutorials(_ likeButton: UIView, _ phoneButton: UIView, _ emailButton: UIView, _ websiteButton: UIView) {
        let userDefaults = UserDefaults.standard
        if !userDefaults.bool(forKey: "BUSINESS_TUTORIAL_SHOWN") {
            let likeLabelDescriptor = LabelDescriptor(for: "Add to favorites")
            likeLabelDescriptor.position  = .left

            let likeViewDescriptor = HoleViewDescriptor(view: likeButton, type: .circle)
            likeViewDescriptor.labelDescriptor  = likeLabelDescriptor
            
            let phoneLabelDescriptor = LabelDescriptor(for: "Call phone")
            phoneLabelDescriptor.position  = .left

            let phoneViewDescriptor = HoleViewDescriptor(view: phoneButton, type: .rect(cornerRadius: 0, margin: 0))
            phoneViewDescriptor.labelDescriptor  = phoneLabelDescriptor
            
            let emailLabelDescriptor = LabelDescriptor(for: "Send email")
            emailLabelDescriptor.position  = .left

            let emailViewDescriptor = HoleViewDescriptor(view: emailButton, type: .rect(cornerRadius: 0, margin: 0))
            emailViewDescriptor.labelDescriptor  = emailLabelDescriptor
            
            let websiteLabelDescriptor = LabelDescriptor(for: "Visit website")
            websiteLabelDescriptor.position  = .left

            let websiteViewDescriptor = HoleViewDescriptor(view: websiteButton, type: .rect(cornerRadius: 0, margin: 0))
            websiteViewDescriptor.labelDescriptor  = websiteLabelDescriptor
            
            let task = PassthroughTask(with: [likeViewDescriptor, phoneViewDescriptor, emailViewDescriptor, websiteViewDescriptor])
            
            PassthroughManager.shared.display(tasks: [task])
            userDefaults.setValue(true, forKey: "BUSINESS_TUTORIAL_SHOWN")
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        guard let tableSection = TableSection(rawValue: indexPath.section) else { return UITableViewCell() }
        switch tableSection {
        case .companyList:
            let cell = tableView.dequeueReusableCell(withIdentifier: "CompanyTableViewCell", for: indexPath) as! CompanyTableViewCell
            let company = companies[indexPath.row]
            cell.initCell(company: company)
            cell.delegate = self
            
            if indexPath.row == 0 {
                showTutorials(cell.likeButton, cell.phoneButton, cell.emailButton, cell.websiteButton)
            }
            
            return cell
        case .loaderView:
            let cell = tableView.dequeueReusableCell(withIdentifier: "LoaderCell")!
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, willDisplay cell: UITableViewCell, forRowAt indexPath: IndexPath) {
        guard let tableSection = TableSection(rawValue: indexPath.section) else { return }
        guard !companies.isEmpty else { return }
        if tableSection == .loaderView {
            if hasMoreRows {
                loadCompanies(offset: companies.count, keyword: keyword) { [weak self] success in
                    if !success {
                        self?.hideBottomLoader()
                    }
                }
            } else {
                contentTableView.reloadData()
            }
        }
    }

    private func hideBottomLoader() {
        DispatchQueue.main.async {
            let lastListIndexPath = IndexPath(row: self.companies.count - 1, section: TableSection.companyList.rawValue)
            self.contentTableView.scrollToRow(at: lastListIndexPath, at: .bottom, animated: true)
        }
    }
    
}

extension CompaniesViewController: UITextFieldDelegate {
    
    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        textField.resignFirstResponder()
        return true
    }
    
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        if let text = textField.text, let textRange = Range(range, in: text) {
            let updatedText = text.replacingCharacters(in: textRange, with: string)
            keyword = updatedText
            loadCompanies(offset: 0, keyword: keyword)
        }
        return true
    }
    
    func textFieldShouldClear(_ textField: UITextField) -> Bool {
        keyword = ""
        loadCompanies(offset: 0, keyword: keyword)
        return true
    }
    
}
