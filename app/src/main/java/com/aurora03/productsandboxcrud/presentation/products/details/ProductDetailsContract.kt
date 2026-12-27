package com.aurora03.productsandboxcrud.presentation.products.details

import com.aurora03.productsandboxcrud.domain.model.Product

data class ProductDetailState(
    val product: Product? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val hasError: Boolean = false
)

sealed interface ProductDetailAction{

    /**
     * Accion para cargar los detalles de un personaje por su ID
     */
    data class LoadProduct(val productId: String) : ProductDetailAction

    /**
     * Accion para volver a la pantalla anterior
     */

    data object NavigateBack: ProductDetailAction

    /**
     * Accion para limpiar el error mostrado
     */
    data object ClearError : ProductDetailAction

    data class DeleteProduct(val productId: String) : ProductDetailAction

}

sealed interface ProductDetailEvent {
    data object ProductDeleted : ProductDetailEvent
}
