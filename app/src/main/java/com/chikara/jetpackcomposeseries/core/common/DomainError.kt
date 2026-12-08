package com.chikara.jetpackcomposeseries.core.common

sealed interface DomainError {
    data object EmptyCredentials : DomainError
    data class Http(val code: Int, val message: String?) : DomainError
    data class Network(val message: String?) : DomainError
    data class Auth(val message: String?) : DomainError
    data class Unknown(val message: String?) : DomainError
}
