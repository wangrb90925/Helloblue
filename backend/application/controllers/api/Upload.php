<?php
if (!defined('BASEPATH')) exit('No direct script access allowed');

// Load the Rest Controller library
require APPPATH . '/libraries/REST_Controller.php';

class Upload extends CI_Controller {

    public function __construct() {
        parent::__construct();
        $this->load->helper(array('form', 'url'));
    }

    public function index() {
        $this->load->view('upload_form', array('error' => ' ' ));
    }

    public function do_upload() {
        $config['upload_path']          = APPPATH . "../uploads/";
        $config['allowed_types']        = 'gif|jpg|png|jpeg';
        // $config['max_size']             = 100;
        // $config['max_width']            = 1024;
        // $config['max_height']           = 768;

        $this->load->library('upload', $config);

        if (!$this->upload->do_upload('file')){
            // $this->response->setStatusCode(400, $this->upload->display_errors());
            // $this->response($this->upload->display_errors(), REST_Controller::HTTP_BAD_REQUEST);
            echo json_encode(['success'=>false, 'message'=>$this->upload->display_errors()]);
        } else {
            echo json_encode(['success' => true, 'file' => $this->upload->data()['file_name']]);
        }
    }

    public function upload_files()
    {
        $files = $_FILES['files'];

        $config['upload_path']          = APPPATH . "../uploads/";
        $config['allowed_types']        = 'gif|jpg|png|jpeg';

        $this->load->library('upload', $config);        

        $images = array();
        foreach ($files['name'] as $key => $image) {
            $_FILES['images[]']['name']= $files['name'][$key];
            $_FILES['images[]']['type']= $files['type'][$key];
            $_FILES['images[]']['tmp_name']= $files['tmp_name'][$key];
            $_FILES['images[]']['error']= $files['error'][$key];
            $_FILES['images[]']['size']= $files['size'][$key];

            $this->upload->initialize($config);

            if ($this->upload->do_upload('images[]')) {
                $uploaded = $this->upload->data();
                $images[] = $uploaded['file_name'];
            } else {
                // $this->response->setStatusCode(400, $this->upload->display_errors());
                // $this->response($this->upload->display_errors(), REST_Controller::HTTP_BAD_REQUEST);
                echo json_encode(['success'=>false, 'message'=>$this->upload->display_errors()]);
            }
        }
        echo json_encode(['success' => true, 'files' => $images]);
    }
    
}