package com.aurora03.productsandboxcrud.presentation.products.form

data class ProductFormState(
    val productName: String = "",
    val productDescription: String = "",
    val productPrice: String = "",
    val productStock: String = "",
    val productCurrency: String = "MXN",
    val productStatus: String = "ACTIVE",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,

    //Para actualizar
    val productId: String? = null,
    val productVersion: Int? = null
)


sealed interface ProductFormEvent{
    data object ProductCreated: ProductFormEvent

    data object ProductUpdated: ProductFormEvent
}

sealed interface ProductFormAction{

    data class OnNameChange(val value: String) : ProductFormAction
    data class OnDescriptionChange(val value: String) : ProductFormAction
    data class OnPriceChange(val value: String) : ProductFormAction
    data class OnStockChange(val value: String) : ProductFormAction
    data class OnCurrencyChange(val value: String) : ProductFormAction
    data class OnStatusChange(val value: String) : ProductFormAction

    data object CreateProduct: ProductFormAction

    data class LoadProductForEdit(val productId: String) : ProductFormAction
    data class UpdateProduct(val productId: String): ProductFormAction

    data object NavigateBack: ProductFormAction
    data object ClearError : ProductFormAction
}