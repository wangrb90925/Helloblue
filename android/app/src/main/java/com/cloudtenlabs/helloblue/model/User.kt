package com.cloudtenlabs.helloblue.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class User : Serializable{

    @SerializedName("id")
    @Expose
    var id: Int = 0

    @SerializedName("firstName")
    @Expose
    var firstName: String = ""

    @SerializedName("lastName")
    @Expose
    var lastName: String = ""

    @SerializedName("email")
    @Expose
    var email: String = ""

    @SerializedName("photo")
    @Expose
    var photo: String = ""

    @SerializedName("phone")
    @Expose
    var phone: String = ""

}
