<?php
    require 'vendor/autoload.php';

    use PHPMailer\PHPMailer\PHPMailer;
    use PHPMailer\PHPMailer\Exception;

    session_start();
    if(isset($_SESSION['user_id'])) {
        include("config.php");

        $company_id = $_GET['company_id'];
        $update = mysqli_query($db_config, "UPDATE companies SET userId = NULL WHERE id = '{$company_id}'") or die(mysqli_error($db_config));

        if ($update) {
            echo "<script>window.location.href='view_companies.php'</script>";
        } else {
            echo "<script>alert('Some problems occurred, please try again.')</script>";
            echo "<script>window.location.href='view_companies.php'</script>";
        }
    }
?>