package com.aurora03.productsandboxcrud.presentation.products.list

import com.aurora03.productsandboxcrud.domain.model.Product

data class ProductListState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val hasError: Boolean = false
)

sealed interface ProductListAction {
    data object LoadProducts : ProductListAction
    data object LoadMoreProducts: ProductListAction
    data class OnProductClicked(val productId : String): ProductListAction
    data object ClearError: ProductListAction
    data class OnScrollNearEnd(val lastVisibleItemIndex: Int, val totalItemsCount:Int
    ): ProductListAction
   // data class SearchProducts(val query: String) : ProductListAction
}