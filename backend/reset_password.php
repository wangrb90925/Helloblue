<?php
	$link = mysqli_connect("127.0.0.1", "root", "Rkakfsus97313");
	mysqli_select_db($link, "helloblue");

	if(isset($_REQUEST['token'])) {
		$email = base64_decode($_REQUEST['token']);
		$result = query("SELECT id FROM users WHERE email='%s' limit 1", $email);
		if (count($result['result']) > 0) {			
			include 'reset_password_header.php';
			include 'reset_password_footer.php';
		} else {
			include 'reset_password_header.php';
			echo 'Invalid Token';
		}
	} else if(isset($_REQUEST['save'])) {
		$new_password = $_REQUEST['new_password'];
		$email = $_REQUEST['email'];
		
		$result = query("UPDATE users SET password='%s' WHERE email='%s'", $new_password, $email);	
		if (!isset($result["error"])) {
			echo 'Your password has been reset successfully!';
			exit;
		} else {
			echo 'Your password reset was unsuccessful. Please try again later';
			exit;
		}
	} else {
		include 'reset_password_header.php';
		echo 'Invalid Token';
	}

	function query() {
		global $link;
		$debug = false;
		
		//get the sql query
		$args = func_get_args();
		$sql = array_shift($args);
	
		//secure the input
		for ($i=0;$i<count($args);$i++) {
			$args[$i] = urldecode($args[$i]);
			$args[$i] = mysqli_real_escape_string($link, $args[$i]);
		}
		
		//build the final query
		$sql = vsprintf($sql, $args);
		
		if ($debug) print $sql;
		
		//execute and fetch the results
		$result = mysqli_query($link, $sql);
	
		if (mysqli_errno($link)==0 && $result) {
			
			$rows = array();
	
			if ($result!==true)
			while ($d = mysqli_fetch_assoc($result)) {
				array_push($rows,$d);
			}
			
			//return json
			return array('result'=>$rows);
			
		} else {
		
			//error
			return array('error'=>'Database error');
		}
	}

?>
		
