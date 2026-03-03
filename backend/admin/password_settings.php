<?php
	SESSION_START();
	if(!isset($_SESSION['user_id'])) {
		echo "<script>window.location.href='index.php'</script>";
	}
?>

<?php
	include('config.php');
	$user_id = $_SESSION['user_id'];
	if(isset($_POST['submit_property'])) {
		$old_password = $_POST['old_password'];
		$query = mysqli_query($db_config, "SELECT * FROM admins WHERE password='".$old_password."' AND id = '".$user_id."'");
		$get_rows = mysqli_num_rows($query);
		if($get_rows > 0) {
			$new_password = $_POST['nw_password'];

			$uppercase = preg_match('@[A-Z]@', $new_password);
			$lowercase = preg_match('@[a-z]@', $new_password);
			$number    = preg_match('@[0-9]@', $new_password);
			// $specialChars = preg_match('@[^\w]@', $password);

			if(!$uppercase || !$lowercase || !$number || strlen($new_password) < 8) {
				$success = 3;
			} else{
				$update_new_password = mysqli_query($db_config, "UPDATE admins SET password='".$new_password."' WHERE id='".$user_id."'");
				if($update_new_password) {
					$success = 1;
				} else {
					$success = 0;
				}
			}
		} else {			
			$success = 2;
		}
	}
?>

<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="utf-8" />
        <title>Password</title>
        <?php include('metalinks.php'); ?>
		<style>
			.hidden {
			display:none;
			}
		</style>
	</head>
	<body class="page-header-fixed page-sidebar-closed-hide-logo page-content-white">
        <?php include('header.php'); ?>
        <div class="clearfix"> </div>
        <div class="page-container">
            <?php include('sidebar.php'); ?>
            <div class="page-content-wrapper">
                <div class="page-content">
                    <!-- <div class="page-bar">
                        <ul class="page-breadcrumb">
                            <li>
                                <a href="index.html">Home</a>
                                <i class="fa fa-circle"></i>
                            </li>
                            <li>
                                <span>Password</span>
                            </li>
                        </ul>
                    </div>
                    <h3 class="page-title">Password</h3> -->
                    <div class="row">
                        <div class="col-md-12">
                            <div class="portlet light portlet-fit portlet-form bordered">
                                <div class="portlet-title">
                                    <div class="caption">
                                        <i class="icon-lock font-dark"></i>
                                        <span class="caption-subject font-dark sbold uppercase">Update Your Password</span>
                                    </div>
                                </div>
                                <div class="portlet-body">
									<form  id="form_sample_3" class="form-horizontal" method="POST" enctype="multipart/form-data">
                                        <div class="form-body">
                                            <div class="alert alert-danger display-hide">
                                                <button class="close" data-close="alert"></button>Please fill out the following form completely.
											</div>
											<div class="alert alert-success <?php if((isset($success)) && ($success == 1)) { } else { ?> display-hide <?php } ?>">
                                                <button class="close" data-close="alert"></button>You have update your password successfully.
											</div>
                                            <div class="alert alert-danger <?php if((isset($success)) && ($success == 0)) { } else { ?> display-hide <?php } ?>">
                                                <button class="close" data-close="alert"></button>Something went wrong. Please try again later.
											</div>
											<div class="alert alert-danger <?php if((isset($success)) && ($success == 2)) { } else { ?> display-hide <?php } ?>">
                                                <button class="close" data-close="alert"></button>Something went wrong. Please check your password.
											</div>
											<div class="alert alert-danger <?php if((isset($success)) && ($success == 3)) { } else { ?> display-hide <?php } ?>">
                                                <button class="close" data-close="alert"></button>Please choose a stronger password.
											</div>
											<div class="form-group">									   
												<label class="control-label col-md-3">Current Password<span class="required"> * </span>
												</label>
												<div class="col-md-9">
													<div class="input-group">
														<span class="input-group-addon">
															<i class="icon-lock font-dark"></i>
														</span>
														<input type="password" name="old_password" data-required="1" class="form-control" placeholder="Current Password" required/>
													</div>
												</div>
											</div>
											<div class="form-group">
												<label class="control-label col-md-3">New Password
													<span class="required"> * </span>
												</label>
												<div class="col-md-9">
													<div class="input-group">
														<span class="input-group-addon">
															<i class="icon-lock font-dark"></i>
														</span>
														<input type="password" name="nw_password" data-required="1" class="form-control" placeholder="New Password" required/>
													</div>
													<div style="margin-top: 5px;">
														Password must:<br>
														- Be between 8 and 64 characters<br>
														- Include the following:<br>
														&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;• An uppercase character<br>
														&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;• A lowercase character<br>
														&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;• A number<br>
													</div>
												</div>
											</div>
										</div>
                                        <div class="form-actions">
                                            <div class="row">
                                                <div class="col-md-offset-3 col-md-9">
                                                    <input type="submit" class="btn green" name="submit_property" value="Update">
                                                </div>
                                            </div>
                                        </div>
                                    </form>
                                </div>   
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
       	<?php include('footer.php'); ?>
    </body>
	<script>
		var FormValidation=function() {
			var e=function(){},
				r=function(){},
				i=function(){
			var e=$("#form_sample_3"),
				r=$(".alert-danger",e),
				i=$(".alert-success",e);
			e.on("submit",function()
			{
				for(var e in CKEDITOR.instances)CKEDITOR.instances[e].updateElement()
			}),
			e.validate(
			{
				errorElement:"span",
				errorClass:"help-block help-block-error",
				focusInvalid:!1,
				ignore:"",
				rules:
				{			
					Description:{required:!0,minlength:20},
				},
				messages:
				{
					Description:{required:"Description Is Required",minlength:"Atleast {0} Characters"},
				},
				errorPlacement:function(e,r)
				{
					r.parent(".input-group").size()>0?e.insertAfter(r.parent(".input-group")):r.attr("data-error-container")?e.appendTo(r.attr("data-error-container")):r.parents(".radio-list").size()>0?e.appendTo(r.parents(".radio-list").attr("data-error-container")):r.parents(".radio-inline").size()>0?e.appendTo(r.parents(".radio-inline").attr("data-error-container")):r.parents(".checkbox-list").size()>0?e.appendTo(r.parents(".checkbox-list").attr("data-error-container")):r.parents(".checkbox-inline").size()>0?e.appendTo(r.parents(".checkbox-inline").attr("data-error-container")):e.insertAfter(r)
				},
				invalidHandler:function(e,t)
				{
					i.hide(),
					r.show(),
					App.scrollTo(r,-200)
				},
				highlight:function(e)
				{
					$(e).closest(".form-group").addClass("has-error")
				},
				unhighlight:function(e)
				{
					$(e).closest(".form-group").removeClass("has-error")
				},
				success:function(e)
				{
					e.closest(".form-group").removeClass("has-error")
				},
				submitHandler:function(e)
				{
					i.show(),
					r.hide(),
					e[0].submit()
				}
			}),
			$(".select2me",e).change(function(){e.validate().element($(this))}),
			$(".date-picker").datepicker({rtl:App.isRTL(),autoclose:!0}),
			$(".date-picker .form-control").change(function(){e.validate().element($(this))})},
			t=function(){};return{init:function(){t(),e(),r(),i()}}
		}();

		jQuery(document).ready(function(){FormValidation.init()});
		var FormInputMask=function()
		{
			var a=function()
			{
				$('#price').inputmask("numeric", {
					radixPoint: ".",
					groupSeparator: ",",
					digits: 2,
					autoGroup: true,
					rightAlign: false,
					oncleared: function () { self.Value(''); }
				});
				$('#size').inputmask("numeric", {
					radixPoint: ".",
					groupSeparator: ",",
					digits: 2,
					autoGroup: true,
					rightAlign: false,
					oncleared: function () { self.Value(''); }
				});
			};
			return{init:function(){a(),n()}}
		}();
		App.isAngularJsApp()===!1&&jQuery(document).ready(function(){FormInputMask.init()});  
	</script>
</html>

