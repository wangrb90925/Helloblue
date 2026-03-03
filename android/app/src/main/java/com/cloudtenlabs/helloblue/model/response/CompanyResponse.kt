package com.cloudtenlabs.helloblue.model.response

import com.cloudtenlabs.helloblue.model.Company
import com.cloudtenlabs.helloblue.model.User
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class CompanyResponse : Serializable{

    @SerializedName("success")
    @Expose
    var success: Boolean = false

    @SerializedName("companies")
    @Expose
    var companies: List<Company> = arrayListOf()

    @SerializedName("has_more_rows")
    @Expose
    var has_more_rows: Boolean = false

}
