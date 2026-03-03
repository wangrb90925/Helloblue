        <div class="page-header navbar navbar-fixed-top">
            <div class="page-header-inner ">
                <a href="javascript:;" class="menu-toggler responsive-toggler" data-toggle="collapse" data-target=".navbar-collapse"></a>
                <div class="top-menu">
                    <ul class="nav navbar-nav pull-right">
                        <li class="dropdown dropdown-user">
                            <a href="javascript:;" class="dropdown-toggle" data-toggle="dropdown" data-hover="dropdown" data-close-others="true">
								<?php
                                    $query = mysqli_query($db_config, "SELECT * FROM admins WHERE id = '".$_SESSION['user_id']."'") or die(mysqli_error($db_config));
                                    $user = mysqli_fetch_array($query);
								?>
                                <span class="username username-hide-on-mobile"> Hi, <?php echo $user['username']; ?></span>
                                <i class="fa fa-angle-down"></i>
                            </a>
                            <ul class="dropdown-menu dropdown-menu-default">
                                <li>
                                    <a href="username_settings.php">
                                        <i class="icon-user"></i>Username
                                    </a>
                                </li>
                                <li>
                                    <a href="password_settings.php">
                                        <i class="icon-lock"></i>Password
                                    </a>
                                </li>
                                <li>
                                    <a href="logout.php">
                                        <i class="icon-key"></i>Log Out
                                    </a>
                                </li>
                            </ul>
                        </li>
                    </ul>
                </div>
            </div>
        </div>
