    <form method="POST" name="Form" action="reset_password.php" onsubmit="return validateForm()">
		<div class="modal-body form-horizontal">
			<div class="control-group">
				<label for="new_password" class="control-label">New Password</label>
				<div class="controls">
					<input type="password" name="new_password" id="new_password">
				</div>
			</div>
			<br>
			<div class="control-group">
				<label for="confirm_password" class="control-label">Confirm Password</label>
				<div class="controls">
					<input type="password" name="confirm_password" id="confirm_password">
				</div>
			</div>
		</div>
		<br>
		<div class="modal-footer">
			<input type="submit" name="save" id="save" value="Save Password" />
		</div>
		<input type="hidden" name="email" id="email" value="<?php echo $email; ?>" />
	</form>
</div>

<script type="text/javascript">
	function validateForm() {
		var new_password = document.forms['Form']['new_password'].value;
		var confirm_password = document.forms['Form']['confirm_password'].value;
		if(new_password == null || new_password == "") {
			alert("Please input a New Password.");
			return false;
		}
		if(confirm_password == null || confirm_password == "") {
			alert("Please input a Confirm Password.");
			return false;
		}
		if(new_password != confirm_password) {
			alert("Password does not match the confirm password.");
			return false;
		}
	}
</script>