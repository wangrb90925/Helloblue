package com.cloudtenlabs.helloblue.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class Company : Serializable{

    @SerializedName("id")
    @Expose
    var id: Int = 0

    @SerializedName("name")
    @Expose
    var name: String = ""

    @SerializedName("phone")
    @Expose
    var phone: String? = null

    @SerializedName("email")
    @Expose
    var email: String? = null

    @SerializedName("photo")
    @Expose
    var photo: String = ""

    @SerializedName("url")
    @Expose
    var url: String? = null

    @SerializedName("favoriteId")
    @Expose
    var favoriteId: String? = null

}
