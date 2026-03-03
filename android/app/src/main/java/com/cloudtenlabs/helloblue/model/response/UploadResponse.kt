package com.cloudtenlabs.helloblue.model.response

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class UploadResponse : Serializable{

    @SerializedName("success")
    @Expose
    var success: Boolean = false

    @SerializedName("message")
    @Expose
    var message: String = ""

    @SerializedName("file")
    @Expose
    var file: String = ""

}
