<?php
    session_start();
    unset($_SESSION['user_id']);
    if(isset($_SESSION['user_id'])) {
        echo "<script>window.location.href='view_users.php'</script>";
    }
	include ("config.php");
	if(isset($_POST['submit']))	{
        $username = $_POST['username'];
        $password = $_POST['password'];

        echo "<script>alert(".$password.")</script>";

		$query = mysqli_query($db_config, "SELECT * FROM admins WHERE username='$username' AND password='$password'") or die(mysqli_error($db_config));
		$get_login_details = mysqli_fetch_array($query);
		$get_rows = mysqli_num_rows($query);
		if($get_rows > 0) {
            $_SESSION['user_id'] = $get_login_details['id'];
            echo "<script>window.location.href='view_users.php'</script>";
		} else {
			echo "<script>alert('Incorrect username or password.')</script>";
		}
	}
?>

<!DOCTYPE html>
<html lang="en">
    <tital></tital>
    <head>
        <meta charset="utf-8" />
        <title>helloblue</title>
        <meta http-equiv="X-UA-Compatible" content="IE=edge">
        <meta content="width=device-width, initial-scale=1" name="viewport" />
        <?php
            include ("metalinks.php");
        ?>
    </head>
    <body class="login page-footer-fixed">
        <div class="content" style="margin-top: 190px;">
            <form class="login-form" method="post">
                <h3 class="form-title font-green">Sign In</h3>
                <div class="alert alert-danger display-hide">
                    <button class="close" data-close="alert"></button>
                    <span>Please enter your username and password.</span>
                </div>
                <div class="form-group">
                    <label class="control-label visible-ie8 visible-ie9">Username</label>
                    <input class="form-control form-control-solid placeholder-no-fix" type="text" autocomplete="off"
                        placeholder="Username" name="username" /> </div>
                <div class="form-group">
                    <label class="control-label visible-ie8 visible-ie9">Password</label>
                    <input class="form-control form-control-solid placeholder-no-fix" type="password" autocomplete="off"
                        placeholder="Password" name="password" /> </div>
                <div class="form-actions">
                    <input type="submit" class="btn green uppercase" name="submit" value="login">
                </div>
            </form>
            <!-- <form action="/spain/signin.php" method="POST"> -->
        </div>
        <?php
            include ("footer.php");
        ?>
    </body>
</html>