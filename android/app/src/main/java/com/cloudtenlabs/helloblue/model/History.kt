package com.cloudtenlabs.helloblue.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class History : Serializable{

    @SerializedName("id")
    @Expose
    var id: Int = 0

    @SerializedName("createdAt")
    @Expose
    var createdAt: String = ""

    @SerializedName("company")
    @Expose
    var company: Company = Company()

}
