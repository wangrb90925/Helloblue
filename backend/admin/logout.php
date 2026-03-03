<?php
    SESSION_START();
    unset($_SESSION['user_id']);
    unset($_SESSION['visitor_type']);
    echo "<script>window.location.href='index.php'</script>";
?>