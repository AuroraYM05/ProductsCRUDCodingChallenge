package com.aurora03.productsandboxcrud.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class Screen {

    @Serializable
    data object SandBox: Screen()
    @Serializable
    data object ProductCreate : Screen()
    @Serializable
    data object ProductList: Screen()

    @Serializable
    data class ProductEdit(val productId: String): Screen()
    @Serializable
    data class ProductDetail(val productId: String) : Screen()
}