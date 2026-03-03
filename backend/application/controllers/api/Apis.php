<?php
if (!defined('BASEPATH')) exit('No direct script access allowed');

// Load the Rest Controller library
require APPPATH . '/libraries/REST_Controller.php';
require_once('./././vendor/autoload.php');

use Twilio\Rest\Client;

class Apis extends REST_Controller {

    public function __construct() { 
        parent::__construct();
        
        // Load the user model
        $this->load->model('user_model');
        $this->load->model('company_model');
        $this->load->model('favorite_model');
        $this->load->model('setting_model');
        $this->load->model('history_model');
    }

    public function login_post() {
        $email = $this->post('email');
        $password = $this->post('password');

        $user = $this->user_model->getRows(['returnType' => 'single', 'conditions' => ['email' => $email, 'password' => $password]]);
        if($user) {
            if ($user['isDeleted'] == '1') {
                $this->response("The account has been deleted.", REST_Controller::HTTP_BAD_REQUEST);
            }
            $setting = $this->setting_model->getRows(['returnType' => 'single', 'conditions' => []]);

            $user['privacy'] = $setting['privacy'];
            $user['terms'] = $setting['terms'];

            $this->response(['success' => true, 'user' => $user], REST_Controller::HTTP_OK);
        } else {
            $this->response("The email or password you entered is incorrect.", REST_Controller::HTTP_BAD_REQUEST);
        }
    }

    public function delete_account_post() {
        $id = $this->post('id');

        $update = $this->user_model->update(['isDeleted' => 1], $id);
        if($update) {
            $this->response(['success' => true], REST_Controller::HTTP_OK);
        } else {
            $this->response("The email or password you entered is incorrect.", REST_Controller::HTTP_BAD_REQUEST);
        }
    }
    
    public function registration_post() {
        $input = $this->post();
        $email = $this->post('email');

        $emailAlreadyExist = $this->user_model->getRows(['returnType' => 'count', 'conditions' => ['email' => $email]]);            
        if($emailAlreadyExist > 0){
            $this->response("This email is already in use.", REST_Controller::HTTP_BAD_REQUEST);
        } else {
            $insert = $this->user_model->insert($input);
            if($insert){                    
                $user = $this->user_model->getRows(['returnType' => 'single', 'conditions' => ['id' => $insert]]);
                if ($user) {
                    $setting = $this->setting_model->getRows(['returnType' => 'single', 'conditions' => []]);

                    $user['privacy'] = $setting['privacy'];
                    $user['terms'] = $setting['terms'];

                    $this->response(['success' => true, 'user' => $user], REST_Controller::HTTP_OK);
                } else {
                    $this->response("Some problems occurred, please try again.", REST_Controller::HTTP_BAD_REQUEST);
                }                   
            } else {
                $this->response("Some problems occurred, please try again.", REST_Controller::HTTP_BAD_REQUEST);
            }
        }
    }

    public function forgot_password_post() {
        $email = $this->post('email');

        if(!empty($email)) {
            $user = $this->user_model->getRows(['returnType' => 'single', 'conditions' => ['email' => $email]]);
            if($user) {
                $config = Array(        
                    'protocol' => 'smtp',
                    'smtp_host' => 'ssl://email-smtp.us-east-2.amazonaws.com',
                    'smtp_port' => 465,
                    'smtp_user' => 'AKIA3N4PWWBWMSIVQ25F',
                    'smtp_pass' => 'BNGR1eUESpbVUcm/ii7Rek7vQ/MSYTuZHhyYjhh50L+a',
                    'mailtype'  => 'html', 
                    'charset'   => 'iso-8859-1',
                );
                $this->load->library('email', $config);
                $this->email->set_newline("\r\n"); 
                $this->email->from("info@helloblue.io", 'HelloBlue');
                $this->email->to($email);
                $this->email->subject('Forgot your password?');

                $encoded_email = base64_encode($email);
                if(isset($_SERVER['HTTPS']) && $_SERVER['HTTPS'] === 'on')
                    $link = "https";
                else
                    $link = "http";
                $link .= "://";
                $link .= $_SERVER['HTTP_HOST'];
                $reset_link = $link.'/helloblue/reset_password.php?token=';
                $reset_link = $reset_link.$encoded_email;

                $html_link = $link.'/helloblue/uploads/forgot.html';
                $message = file_get_contents($html_link);
                $message = str_replace("RESET_LINK", $reset_link, $message);

                $this->email->message($message);
                if($this->email->send()) {
                    $this->response(['success' => true, 'message' => 'An email has been sent to your rescue email address. Follow the instructions in the email to reset your password.'], REST_Controller::HTTP_OK);
                } else {
                    $this->response("Some problems occurred, please try again.", REST_Controller::HTTP_BAD_REQUEST);
                }
            } else {
                // Set the response and exit
                //BAD_REQUEST (400) being the HTTP response code
                $this->response("We can't find an email address that matches what you entered.", REST_Controller::HTTP_BAD_REQUEST);
            }
        } else {
            // Set the response and exit
            $this->response("missing fields.", REST_Controller::HTTP_BAD_REQUEST);
        }
    }

    public function update_user_put($id) {
        $input = $this->put();
        $email = $this->put('email');

        if (isset($email) && !empty($email)) {
            $emailAlreadyExist = $this->user_model->query("SELECT id FROM users WHERE email = '{$email}' AND id <> '{$id}'");
            if(count($emailAlreadyExist) > 0){
                $this->response("This email address is already in use.", REST_Controller::HTTP_BAD_REQUEST);
            } else {
                $update = $this->user_model->update($input, $id);            
                if($update) {
                    // Set the response and exit
                    $this->response(['success' => true], REST_Controller::HTTP_OK);
                } else {
                    // Set the response and exit
                    $this->response("Some problems occurred, please try again.", REST_Controller::HTTP_BAD_REQUEST);
                }
            }
        } else {
            $update = $this->user_model->update($input, $id);            
            if($update) {
                // Set the response and exit
                $this->response(['success' => true], REST_Controller::HTTP_OK);
            } else {
                // Set the response and exit
                $this->response("Some problems occurred, please try again.", REST_Controller::HTTP_BAD_REQUEST);
            }
        }
    }

    public function change_password_put($id) {
        $input = $this->put();
        $currentPassword = $this->put('currentPassword');
        $newPassword = $this->put('newPassword');

        $userExist = $this->user_model->query("SELECT id FROM users WHERE password = '{$currentPassword}' AND id = '{$id}'");
        if(count($userExist) == 0) {
            $this->response("Your current password does not matches with the password you provided.", REST_Controller::HTTP_BAD_REQUEST);
        } else {
            $update = $this->user_model->update(['password' => $newPassword], $id);
            if($update) {
                // Set the response and exit
                $this->response(['success' => true], REST_Controller::HTTP_OK);
            } else {
                // Set the response and exit
                $this->response("Some problems occurred, please try again.", REST_Controller::HTTP_BAD_REQUEST);
            }
        }
    }

    public function add_company_post() {
        $input = $this->post();

        $insert = $this->company_model->insert($input);
        if($insert){
            $this->response(['success' => true, 'id' => $insert], REST_Controller::HTTP_OK);          
        } else {
            $this->response("Some problems occurred, please try again.", REST_Controller::HTTP_BAD_REQUEST);
        }
    }

    public function update_company_put($id) {
        $input = $this->put();
        $update = $this->company_model->update($input, $id);            
        if($update) {
            $this->response(['success' => true], REST_Controller::HTTP_OK);
        } else {
            $this->response("Some problems occurred, please try again.", REST_Controller::HTTP_BAD_REQUEST);
        }
    }

    public function delete_company_delete($id) {
        $delete = $this->company_model->delete($id);
        if($delete) {
            $this->response(['success' => true], REST_Controller::HTTP_OK);
        } else {
            $this->response("Some problems occurred, please try again.", REST_Controller::HTTP_BAD_REQUEST);
        }
    }

    public function favorite_company_post() {
        $input = $this->post();

        $insert = $this->favorite_model->insert($input);
        if($insert){
            $this->response(['success' => true, 'id' => $insert], REST_Controller::HTTP_OK);          
        } else {
            $this->response("Some problems occurred, please try again.", REST_Controller::HTTP_BAD_REQUEST);
        }
    }

    public function unfavorite_company_delete($id) {
        $delete = $this->favorite_model->delete($id);
        if($delete) {
            $this->response(['success' => true], REST_Controller::HTTP_OK);
        } else {
            $this->response("Some problems occurred, please try again.", REST_Controller::HTTP_BAD_REQUEST);
        }
    }

    public function delete_history_delete($id) {
        $delete = $this->history_model->delete($id);
        if($delete) {
            $this->response(['success' => true], REST_Controller::HTTP_OK);
        } else {
            $this->response("Some problems occurred, please try again.", REST_Controller::HTTP_BAD_REQUEST);
        }
    }

    public function load_companies_get() {
        $userId = $this->get('userId');
        $keyword = $this->get('keyword');
        $offset = $this->get('offset');
        $pageLimit = $this->get('pageLimit');

        $offset = (int) $offset;
        $pageLimit = (int) $pageLimit;

        $companies = $this->company_model->query("SELECT * FROM companies WHERE (userId IS NULL OR userId = '{$userId}') AND name LIKE '%{$keyword}%' ORDER BY name ASC LIMIT {$pageLimit} OFFSET {$offset}");
        for ($i=0; $i < count($companies); $i++) {
            $favorite = $this->favorite_model->getRows([
                'returnType' => 'single',
                'conditions' => [
                    'userId' => $userId,
                    'companyId' => $companies[$i]['id'],
                ]
            ]);
            if ($favorite !== false) {
                $companies[$i]['favoriteId'] = $favorite['id'];
            }
        }
        if (count($companies) < $pageLimit) {
            $this->response(['success' => true, 'companies' => $companies, 'has_more_rows' => false], REST_Controller::HTTP_OK);
        } else {
            $offset = $offset + $pageLimit;
            $hasMoreCompanies = $this->company_model->query("SELECT * FROM companies WHERE (userId IS NULL OR userId = '{$userId}') AND name LIKE '%{$keyword}%'  ORDER BY name ASC LIMIT {$pageLimit} OFFSET {$offset}");
            $this->response(['success' => true, 'companies' => $companies, 'has_more_rows' => count($hasMoreCompanies) > 0], REST_Controller::HTTP_OK);
        }
    }

    public function load_favorite_companies_get() {
        $userId = $this->get('userId');
        $keyword = $this->get('keyword');
        $offset = $this->get('offset');
        $pageLimit = $this->get('pageLimit');

        $offset = (int) $offset;
        $pageLimit = (int) $pageLimit;

        $companies = $this->company_model->query("SELECT c.* FROM companies c WHERE c.id IN (SELECT companyId AS id FROM favorites WHERE userId = '{$userId}') AND (userId IS NULL OR userId = '{$userId}') AND name LIKE '%{$keyword}%' ORDER BY name ASC LIMIT {$pageLimit} OFFSET {$offset}");
        for ($i=0; $i < count($companies); $i++) {
            $favorite = $this->favorite_model->getRows([
                'returnType' => 'single',
                'conditions' => [
                    'userId' => $userId,
                    'companyId' => $companies[$i]['id'],
                ]
            ]);
            if ($favorite !== false) {
                $companies[$i]['favoriteId'] = $favorite['id'];
            }
        }
        if (count($companies) < $pageLimit) {
            $this->response(['success' => true, 'companies' => $companies, 'has_more_rows' => false], REST_Controller::HTTP_OK);
        } else {
            $offset = $offset + $pageLimit;
            $hasMoreCompanies = $this->company_model->query("SELECT c.* FROM companies c WHERE c.id IN (SELECT companyId AS id FROM favorites WHERE userId = '{$userId}') AND (userId IS NULL OR userId = '{$userId}') AND name LIKE '%{$keyword}%' ORDER BY name ASC LIMIT {$pageLimit} OFFSET {$offset}");
            $this->response(['success' => true, 'companies' => $companies, 'has_more_rows' => count($hasMoreCompanies) > 0], REST_Controller::HTTP_OK);
        }
    }

    public function load_histories_get() {
        $userId = $this->get('userId');
        $keyword = $this->get('keyword');
        $offset = $this->get('offset');
        $pageLimit = $this->get('pageLimit');

        $offset = (int) $offset;
        $pageLimit = (int) $pageLimit;

        $histories = $this->history_model->query("SELECT h.*, c.name, c.phone, c.email, c.photo, c.url FROM histories h LEFT JOIN companies c ON c.id = h.companyId WHERE h.userId = '{$userId}' AND c.name LIKE '%{$keyword}%' ORDER BY h.createdAt DESC LIMIT {$pageLimit} OFFSET {$offset}");
        for ($i=0; $i < count($histories); $i++) {
            $company = [
                'id' => $histories[$i]['companyId'],
                'name' => $histories[$i]['name'],
                'phone' => $histories[$i]['phone'],
                'email' => $histories[$i]['email'],
                'photo' => $histories[$i]['photo'],
                'url' => $histories[$i]['url'],
            ];
            $favorite = $this->favorite_model->getRows([
                'returnType' => 'single',
                'conditions' => [
                    'userId' => $userId,
                    'companyId' => $company['id'],
                ]
            ]);
            if ($favorite !== false) {
                $company['favoriteId'] = $favorite['id'];
            }
            $histories[$i]['company'] = $company;            
        }
        if (count($histories) < $pageLimit) {
            $this->response(['success' => true, 'histories' => $histories, 'has_more_rows' => false], REST_Controller::HTTP_OK);
        } else {
            $offset = $offset + $pageLimit;
            $hasMoreHistories = $this->history_model->query("SELECT h.*, c.name, c.phone, c.email, c.photo, c.url FROM histories h LEFT JOIN companies c ON c.id = h.companyId WHERE h.userId = '{$userId}' AND c.name LIKE '%{$keyword}%' ORDER BY c.name ASC LIMIT {$pageLimit} OFFSET {$offset}");
            $this->response(['success' => true, 'histories' => $histories, 'has_more_rows' => count($hasMoreHistories) > 0], REST_Controller::HTTP_OK);
        }
    }

    public function load_companies_by_name_get() {
        $userId = $this->get('userId');
        $name = $this->get('name');

        // $companies = $this->company_model->query("SELECT companies.*, REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(name, '.', CASE WHEN name LIKE '%.COM' THEN '.' ELSE '' END), '/', ' '), '(', ''), ')', ''), ',', ''), '?', ''), '-', ' '), '&', ' AND '), '  ', ' ') AS keyword, REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(name, '\'S', ''), '.', CASE WHEN name LIKE '%.COM' THEN '.' ELSE '' END), '/', ' '), '(', ''), ')', ''), ',', ''), '?', ''), '-', ' '), '&', ' AND '), '  ', ' ') AS keyword1 FROM companies HAVING keyword = \"{$name}\" OR keyword1 = \"{$name}\" ORDER BY name ASC");

        // $query = "SELECT companies.*, REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(name, '.', CASE WHEN name LIKE '%.COM' THEN '.' ELSE '' END), '/', ' '), '(', ''), ')', ''), ',', ''), '?', ''), '-', ' '), '&', ' AND '), '  ', ' ') AS keyword, REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(name, '\'S', ''), '.', CASE WHEN name LIKE '%.COM' THEN '.' ELSE '' END), '/', ' '), '(', ''), ')', ''), ',', ''), '?', ''), '-', ' '), '&', ' AND '), '  ', ' ') AS keyword1, MATCH (name) AGAINST (\"{$name}\" IN BOOLEAN MODE) AS score FROM companies HAVING score > 9 ORDER BY score DESC";

        // update companies set keyword1 = REGEXP_REPLACE(keyword1, '[^a-zA-z0-9 ]', ''), keyword2 = REGEXP_REPLACE(keyword2, '[^a-zA-z0-9 ]', ''), keyword3 = REGEXP_REPLACE(keyword3, '[^a-zA-z0-9 ]', '')

        $query = "SELECT *, GREATEST(MATCH (name) AGAINST (\"{$name}\" IN NATURAL LANGUAGE MODE), MATCH (keyword1) AGAINST (\"{$name}\" IN NATURAL LANGUAGE MODE), MATCH (keyword2) AGAINST (\"{$name}\" IN NATURAL LANGUAGE MODE), MATCH (keyword3) AGAINST (\"{$name}\" IN NATURAL LANGUAGE MODE)) AS score FROM companies HAVING score > 9 OR (`name` = \"{$name}\" OR `keyword1` = \"{$name}\" OR `keyword2` = \"{$name}\" OR `keyword3` = \"{$name}\") ORDER BY score desc";
        $companies = $this->company_model->query($query);

        $companiesUnique = [];
        $phones = [];
        foreach ($companies as $company) {
            if (!in_array($company['phone'], $phones)) {
                array_push($phones, $company['phone']);
                array_push($companiesUnique, $company);
            }
        }

        $isSameExist = false;
        $companiesFilterd = [];
        foreach ($companiesUnique as $company) {
            if (strcasecmp($company['name'], $name) == 0 || strcasecmp($company['keyword1'], $name) == 0 || strcasecmp($company['keyword2'], $name) == 0 || strcasecmp($company['keyword3'], $name) == 0) {
                $isSameExist = true;
                array_push($companiesFilterd, $company);
            }
        }
        if (count($companiesFilterd) > 0) {
            $companiesFilterd = [$companiesFilterd[0]];
        }
        if (count($companiesUnique) > 0) {
            $companiesUnique = [$companiesUnique[0]];
        }

        $this->response(['success' => true, 'companies' => $isSameExist ? $companiesFilterd : $companiesUnique, 'query' => $query], REST_Controller::HTTP_OK);
    }

    public function add_history_company_post() {
        $input = $this->post();

        $insert = $this->history_model->insert($input);
        if($insert){
            $this->response(['success' => true, 'id' => $insert], REST_Controller::HTTP_OK);          
        } else {
            $this->response("Some problems occurred, please try again.", REST_Controller::HTTP_BAD_REQUEST);
        }
    }

    function sortByImportance($a, $b) {
        // return $b['importance'] - $a['importance'];

        $tempA = $a['importance'] + rand(0, $a['importance']);
        $tempB = $b['importance'] + rand(0, $b['importance']);

        return $tempA - $tempB;
    }

}