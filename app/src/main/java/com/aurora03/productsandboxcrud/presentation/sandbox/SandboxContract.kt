package com.aurora03.productsandboxcrud.presentation.sandbox

import com.aurora03.productsandboxcrud.domain.model.Sandbox

data class SandboxState(
    val sandbox: Sandbox? = null,
    val isLoading: Boolean = false,
    val isCheckingSandbox: Boolean = true,
    val errorMessage: String? = null
)

sealed interface SandboxAction{

    data object CreateSandbox: SandboxAction
    data object ClearError : SandboxAction

}