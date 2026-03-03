<?php
    SESSION_START();
    if(!isset($_SESSION['user_id']))
    {
        echo "<script>window.location.href='index.php'</script>";
    }
    include('config.php');
?>

<!DOCTYPE html>
<html lang="en">
    <head>
        <title>Companies</title>
        <?php include('metalinks.php'); ?>
        <script src="https://code.jquery.com/jquery-1.9.1.min.js"></script>
        <script src="https://cdn.datatables.net/1.11.3/css/jquery.dataTables.min.css"></script>
        <script> 
            $(document).ready(function() {
                $('#example').DataTable( {
                    "processing": true,
                    "serverSide": true,
                    "ajax": "ajax/get-companies.php",
                } );
            } );
        </script>
    </head>
    <body class="page-header-fixed page-sidebar-closed-hide-logo page-content-white">
        <?php include('header.php'); ?>
        <div class="clearfix"></div>
        <div class="page-container">
            <?php include('sidebar.php'); ?>
            <div class="page-content-wrapper">
                <div class="page-content">
                    <div class="row">
                        <div class="col-md-12">
                            <a href="add_company.php" class="btn green"><i class="fa fa-plus"></i> Add </a><br/><br/>
                            <div class="portlet light bordered">
                                <div class="portlet-title">
                                    <div class="caption font-dark">
                                        <i class="icon-user font-dark"></i>
                                        <span class="caption-subject bold uppercase">Companies</span>
                                    </div>
                                    <div class="tools"> </div>
                                </div>
                                <div class="portlet-body">
                                    <table id="example" class="table table-striped table-bordered table-hover dt-responsive" style="width:100%">
                                        <thead>
                                            <tr>
                                                <th>No</th>
                                                <th>Name</th>
                                                <th>Phone</th>
                                                <th>Email</th>
                                                <th>Website</th>
                                                <th>Approve</th>
                                                <th>Action</th>
                                            </tr>
                                        </thead>                                        
                                        <tfoot>
                                            <tr>
                                                <th>No</th>
                                                <th>Name</th>
                                                <th>Phone</th>
                                                <th>Email</th>
                                                <th>Website</th>
                                                <th>Approve</th>
                                                <th>Action</th>
                                            </tr>
                                        </tfoot>
                                    </table>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        <?php include('footer.php') ?>
    </body>
</html>