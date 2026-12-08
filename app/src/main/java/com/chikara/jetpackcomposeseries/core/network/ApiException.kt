package com.chikara.jetpackcomposeseries.core.network

import java.io.IOException

class ApiException(
    val code: Int? = null,
    override val message: String
) : IOException(message)
