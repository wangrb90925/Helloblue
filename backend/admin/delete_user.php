<?php
    require 'vendor/autoload.php';

    use PHPMailer\PHPMailer\PHPMailer;
    use PHPMailer\PHPMailer\Exception;

    session_start();
    if(isset($_SESSION['user_id'])) {
        include("config.php");	
        $user_id = $_GET['user_id'];
        $value = $_GET['value'];

        $update = mysqli_query($db_config, "UPDATE users SET isActive = '{$value}' WHERE id = '{$user_id}'") or die(mysqli_error($db_config));
        if ($update) {
            echo "<script>window.location.href='view_users.php'</script>";
        } else {
            echo "<script>alert('Some problems occurred, please try again.')</script>";
            echo "<script>window.location.href='view_users.php'</script>";
        }
    }
?>