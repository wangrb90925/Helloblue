package com.cloudtenlabs.helloblue.common

import java.io.Serializable

/**
 * Model class for common API error response
 */

data class APIError(
        var errorCode: Int = 0,
        var message: String = "",
        var messageResource: Int = 0,
        var error:String = ""
) : Serializable