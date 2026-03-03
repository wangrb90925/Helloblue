<?php
if (!defined('BASEPATH')) exit('No direct script access allowed');

#[\AllowDynamicProperties]

class User_model extends CI_Model {

    public function __construct() {
        parent::__construct();
        
        // Load the database library
        $this->load->database();        
        $this->table = 'users';
    }

    /*
     * Get rows from the users table
     */
    function getRows($params = array()){
        $this->db->select('*');
        $this->db->from($this->table);
        
        //fetch data by conditions
        if(array_key_exists("conditions",$params)) {
            foreach($params['conditions'] as $key => $value) {
                $this->db->where($key,$value);
            }
        }

        if(array_key_exists("id",$params)){
            $this->db->where('id',$params['id']);
            $query = $this->db->get();
            $result = $query->row_array();
        } else {
            //set start and limit
            if(array_key_exists("start",$params) && array_key_exists("limit",$params)) {
                $this->db->limit($params['limit'],$params['start']);
            } else if(!array_key_exists("start",$params) && array_key_exists("limit",$params)) {
                $this->db->limit($params['limit']);
            }
            
            if(array_key_exists("returnType",$params) && $params['returnType'] == 'count') {
                $result = $this->db->count_all_results();    
            } else if(array_key_exists("returnType",$params) && $params['returnType'] == 'single') {
                $query = $this->db->get();
                $result = ($query->num_rows() > 0)?$query->row_array():false;
            } else {
                $query = $this->db->get();
                $result = ($query->num_rows() > 0)?$query->result_array():[];
            }
        }

        //return fetched data
        return $result;
    }
    
    /*
     * Insert user data
     */
    public function insert($data){
        //add created and modified date if not exists
        if(!array_key_exists("createdAt", $data)) {
            $data['createdAt'] = date("Y-m-d H:i:s");
        }
        if(!array_key_exists("updatedAt", $data)) {
            $data['updatedAt'] = date("Y-m-d H:i:s");
        }
        
        //insert user data to users table
        $insert = $this->db->insert($this->table, $data);
        
        //return the status
        return $insert?$this->db->insert_id():false;
    }
    
    /*
     * Update user data
     */
    public function update($data, $id){
        //add modified date if not exists
        if(!array_key_exists('updatedAt', $data)) {
            $data['updatedAt'] = date("Y-m-d H:i:s");
        }
        
        //update user data in users table
        $update = $this->db->update($this->table, $data, array('id'=>$id));
        
        //return the status
        return $update?true:false;
    }
    
    /*
     * Delete user data
     */
    public function delete($id){
        //update user from users table
        $delete = $this->db->delete('users',array('id'=>$id));
        //return the status
        return $delete?true:false;
    }

        /*
     * Query user data
     */
    public function query($query) {
        $query = $this->db->query($query);
        $result = ($query->num_rows() > 0) ? $query->result_array() : [];
        return $result;
    }

    /*
     * Update user data
     */
    public function update_query($query){
        $query = $this->db->query($query);
        return $query ? true : false;
    }

    /*
     * Update user data
     */
    public function insert_query($query){
        $query = $this->db->query($query);
        return $query ? $this->db->insert_id() : false;
    }   

}