package com.cloudtenlabs.helloblue.model.response

import com.cloudtenlabs.helloblue.model.User
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class LoginResponse : Serializable{

    @SerializedName("success")
    @Expose
    var success: Boolean = false

    @SerializedName("message")
    @Expose
    var message: String = ""

    @SerializedName("id")
    @Expose
    var id: Int = 0

    @SerializedName("user")
    @Expose
    var user: User = User()

}
