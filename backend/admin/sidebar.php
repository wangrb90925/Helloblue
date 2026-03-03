<?php
    ob_start();
    //session_start();
    $user_id = $_SESSION['user_id'];
?>            
<div class="page-sidebar-wrapper">
    <div class="page-sidebar navbar-collapse collapse">
        <ul class="page-sidebar-menu  page-header-fixed " data-keep-expanded="false" data-auto-scroll="true" data-slide-speed="200" style="padding-top: 20px">
            <li class="sidebar-toggler-wrapper hide">
                <div class="sidebar-toggler"> </div>
            </li>
            <li class="nav-item start active open">
                <a href="#" class="nav-link nav-toggle">
                    <!-- <i class="icon-home"></i> -->
                    <span class="title">Dashboard</span>
                    <span class="selected"></span>
                </a>
            </li>
            <li class="heading">
                <h3 class="uppercase"></h3>
            </li>		
            <li class="nav-item">
                <a href="view_users.php" class="nav-link nav-toggle">
                    <i class="icon-user font-light"></i>
                    <span class="title">Users</span>
                    <span class="arrow"></span>
                </a>
            </li>
            <li class="nav-item">
                <a href="view_companies.php" class="nav-link nav-toggle">
                    <i class="icon-user font-light"></i>
                    <span class="title">Companies</span>
                    <span class="arrow"></span>
                </a>
            </li>   
        </ul>
    </div>
</div>
<?php
    ob_end_flush();
?>