<?php
	SESSION_START();
	if(!isset($_SESSION['user_id']))
	{
		echo "<script>window.location.href='index.php'</script>";
	}
	include('config.php');

	$company_id = $_GET['company_id'];
	$query = mysqli_query($db_config, "SELECT * FROM companies WHERE id = '{$company_id}'")or die(mysqli_error($db_config));
	$selected_company = mysqli_fetch_array($query);

	if(isset($_POST['submit']))
	{
		$name = $_POST['name'];
		$phone = $_POST['phone'];
		$email = $_POST['email'];
		$url = $_POST['url'];

		$query = mysqli_query($db_config, "UPDATE companies SET name = '{$name}', phone = '{$phone}', email = '{$email}', url = '{$url}' WHERE id = '{$company_id}'")or die(mysqli_error($db_config));
		if($query) {	
			$success = 1;
			echo "<script>alert('You have successfully updated the company information.')</script>";
			echo "<script>window.location.href='view_companies.php'</script>";	
		} else {
			$success = 0;
			echo "<script>alert('Some problems occurred, please try again.')</script>";
		}
	}
?>

<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="utf-8" />
        <title>Edit Company</title>
        <?php include('metalinks.php'); ?>
		<style>
			.hidden {
				display:none;
			}
		</style>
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
                            <div class="portlet light portlet-fit portlet-form bordered">
                                <div class="portlet-title">
                                    <div class="caption">
                                        <i class="icon-user font-dark"></i>
                                        <span class="caption-subject font-dark sbold uppercase">Edit Company</span>
                                    </div>
                                </div>
                                <div class="portlet-body">
                                    <form  id="form_sample_3" class="form-horizontal" method="POST" enctype="multipart/form-data">
                                        <div class="form-body">
                                            <div class="alert alert-danger display-hide">
                                                <button class="close" data-close="alert"></button> Please fill in all the required fields.
											</div>
											<div class="form-group">
												<label class="control-label col-md-3">ID
													<span class="required"> * </span>
												</label>
												<div class="col-md-9">
													<div class="input-group">
														<span class="input-group-addon"></span>
														<input disabled type="text" name="id" data-required="1" class="form-control" value="<?php echo $selected_company["id"]; ?>" required=""/>
													</div>
												</div>
											</div>
											<div class="form-group">
												<label class="control-label col-md-3">Name
													<span class="required"> * </span>
												</label>
												<div class="col-md-9">
													<div class="input-group">
														<span class="input-group-addon"></span>
														<input type="text" name="name" data-required="1" class="form-control" value="<?php echo $selected_company["name"]; ?>" required=""/>
													</div>
												</div>
											</div>
											<div class="form-group">
												<label class="control-label col-md-3">Phone
													<span class="required"> * </span>
												</label>
												<div class="col-md-9">
													<div class="input-group">
														<span class="input-group-addon"></span>
														<input type="text" name="phone" data-required="1" class="form-control" value="<?php echo $selected_company['phone'];?>" required=""/>
													</div>
												</div>
											</div>
											<div class="form-group">
												<label class="control-label col-md-3">Email
												</label>
												<div class="col-md-9">
													<div class="input-group">
														<span class="input-group-addon"></span>
														<input type="text" name="email" class="form-control" value="<?php echo $selected_company['email'];?>" />
													</div>
												</div>
											</div>
											<div class="form-group">
												<label class="control-label col-md-3">Website
												</label>
												<div class="col-md-9">
													<div class="input-group">
														<span class="input-group-addon"></span>
														<input type="text" name="url" class="form-control" value="<?php echo $selected_company['url'];?>" />
													</div>
												</div>
											</div>
											<input  type="hidden" name="company_id" value="<?php echo $selected_company['id'];?>"/>
											<div class="form-actions">
												<div class="row">
													<div class="col-md-offset-3 col-md-9">
														<input type="submit" class="btn green" name="submit" value="Update">
													</div>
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
			$(document).ready(function() {
				var max_fields      = 10; //maximum input boxes allowed
				var wrapper         = $(".addsz"); //Fields wrapper
				var add_button      = $(".add_somethin"); //Add button ID
				var x = 1; //initlal text box count
				$(add_button).click(function(e) {
					e.preventDefault();
					if(x < max_fields) {
						x++;
						$(wrapper).append("<div class='col-md-12'><div class='fileinput fileinput-new' data-provides='fileinput' style='width:600px;padding-top:20px;'><div class='fileinput-new thumbnail' style='width: 200px; height: 150px;'><img src='http://www.placehold.it/200x150/EFEFEF/AAAAAA&amp;text=no+image' alt='' /> </div><div class='fileinput-preview fileinput-exists thumbnail' style='width: 335px; height: 255px;'> </div><br/><span class='btn default btn-file'><span class='fileinput-new'> Select image </span>&nbsp;&nbsp;&nbsp;<span class='fileinput-exists'> Change </span><input type='file' required name='image1[]' style='width: 335px; height: 255px;'> </span> &nbsp;&nbsp;<a href='javascript:;' class='btn yellow fileinput-exists' data-dismiss='fileinput'> Remove </a> &nbsp;<a href='#' class='remove_field btn red '>Delete</a></div></div>");
					}
				});
				$(wrapper).on("click",".remove_field", function(e) {
					e.preventDefault(); $(this).parent('div').remove(); x--;
				})
			});
			</script>
				<script>
					$(document).ready(function() {
						var max_fields      = 10; //maximum input boxes allowed
						var wrapper         = $(".asso"); //Fields wrapper
						var add_button      = $(".add_something"); //Add button ID
						var x = 1; //initlal text box count

						$(add_button).click(function(e) {
							e.preventDefault();
							if(x < max_fields) {
								x++;
								$(wrapper).append("<div class='col-md-12'><div class='input-group' style='padding-top:20px;'><span class='input-group-addon'><i class='fa fa-bookmark'></i></span><input type='text' name='feature_description[]' data-required='1' class='form-control' placeholder='Enter The Product Title'/></div>&nbsp;&nbsp;<a href='javascript:;' style='margin-top:10px;' class='remove_field1 btn red ' data-dismiss='fileinput'> Remove </a></div>");
							}
						});
						$(wrapper).on("click",".remove_field1", function(e) {
							e.preventDefault(); $(this).parent('div').remove(); x--;
						})

					});
				</script>
			<script>
			var FormValidation = function() {
				var e=function(){},
					r=function(){},
					i=function(){

				var e=$("#form_sample_3"),
					r=$(".alert-danger",e),
					i=$(".alert-success",e);

					e.on("submit",function() {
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
						property_title:{required:!0},
						property_location:{required:!0},
						property_for:{required:!0},
						property_size:{required:!0},
						no_of_bedrooms:{required:!0},
						no_of_bathrooms:{required:!0},
						agent_fee:{required:!0},
						no_of_floors:{required:!0},
						out_of_floors:{required:!0},
						Price:{required:!0},
						Description:{required:!0,minlength:20},
						Contact_name:{required:!0},
						Contact_number:{required:!0,number:!0,minlength:10,maxlength:10},
						Contact_email:{required:!0,email:!0}
					},
					messages:
					{
						property_title:{required:"Please Enter Title For Your Property"},
						property_location:{required:"Please Enter Location For Your Property"},
						property_for:{required:"Please Mention What Kind Of Availabity For Property"},
						property_size:{required:"Please Enter Property Size"},
						no_of_bedrooms:{required:"Choose Number Of Bedrooms"},
						no_of_bathrooms:{required:"Choose Number Of Bathrooms"},
						agent_fee:{required:"Please Choose Your Preference"},
						no_of_floors:{required:"Please Select The Floor"},
						out_of_floors:{required:"Please Select Number Of Floor(s)"},
						Price:{required:"Please Enter Price Of The Property"},
						Description:{required:"Description Is Required",minlength:"Atleast {0} Characters"},
						Contact_name:{required:"Please Enter Contact Person's Name"},
						Contact_number:{required:"Please Enter Contact Person's Number",number:"Contact Must Be In Number",minlength:"Must Be 10 Digit",maxlength:"Must Be 10 Digit"},
						Contact_email:{required:"Please Enter Contact Person's Email",email:"Please Enter A Valid Email Address"}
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