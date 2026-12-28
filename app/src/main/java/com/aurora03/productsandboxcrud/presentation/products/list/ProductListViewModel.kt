package com.aurora03.productsandboxcrud.presentation.products.list

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aurora03.productsandboxcrud.core.util.Resource
import com.aurora03.productsandboxcrud.domain.usecase.GetProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductListViewModel @Inject constructor(
    private val getProductsUseCase: GetProductsUseCase
): ViewModel() {

    companion object {
        private const val TAG = "ViewModel"
    }

    private val _uiProductState = MutableStateFlow(ProductListState())
    val uiProductState: StateFlow<ProductListState> = _uiProductState.asStateFlow()

    /**
     * Variables para el ordenamiento de los productos
     * Estado privado que almacena el orden seleccionado
     */
    private val _selectedOrder = MutableStateFlow<String?>(null)
    val selectedOrder: StateFlow<String?> = _selectedOrder.asStateFlow()

    /**
     * Variables para el ordenamiento segun el Status
     */
    private val _selectedStatus = MutableStateFlow<String?>(null)
    val selectedStatus: StateFlow<String?> = _selectedStatus.asStateFlow()

    //Variables para la paginación
    private var currentPage = 0
    private var totalPage = 1
    private val pageSize = 5
    private var currentSearch: String? = null

    fun onAction(action: ProductListAction) {
        when (action) {
            is ProductListAction.LoadProducts -> loadProducts()
            is ProductListAction.LoadMoreProducts -> loadMore()
            is ProductListAction.OnScrollNearEnd -> handleScrollNearEnd(action)
            is ProductListAction.ClearError -> clearProductsError()
            is ProductListAction.OnProductClicked -> {
            }

            is ProductListAction.SearchProducts -> {
                loadProducts(search = action.query)
            }
        }
    }

    //Recibe la opción seleccionada de Status

    fun onStatusSelected(status: String?){
        _selectedStatus.value = status
        loadProducts()
    }

    //Recibe la opcion seleccionada desde la vista
    fun onSortOrderSelected(order: String?){
        //Actualiza el estado con la seleccion del usuario
        _selectedOrder.value = order
        //Vuelve a cargar los productos aplicando el nuevo orden.
        loadProducts()
    }


    private fun loadProducts(search: String? = currentSearch) {
        //Guarda el texto que se usa para buscar
        currentSearch = search

        //Reiniciamos la paginacion porque se comienza una busqueda nueva
        currentPage = 0
        totalPage = 1

        viewModelScope.launch {
            getProductsUseCase(
                page = 1,
                limit = pageSize,
                search = currentSearch,
                sort = if (_selectedOrder.value != null) "price" else null,
                order = _selectedOrder.value,
                status = _selectedStatus.value
            ).collect { result ->

                when (result) {
                    is Resource.Loading -> {
                        _uiProductState.update { currentState ->
                            currentState.copy(
                                products = emptyList(),
                                isLoading = true,
                                isLoadingMore = false,
                                hasError = false,
                                errorMessage = null
                            )
                        }

                        Log.d(TAG, "Cargando productos...")
                    }

                    is Resource.Success -> {
                        currentPage = result.data.pagination.page
                        totalPage = result.data.pagination.totalPages

                        _uiProductState.update { currentState ->
                            currentState.copy(
                                products = result.data.products,
                                isLoading = false,
                                hasError = false,
                                errorMessage = null
                            )
                        }
                        Log.d(TAG, "Productos recibidos : ${result.data.products}")
                    }

                    is Resource.Error -> {
                        _uiProductState.update { currentState ->
                            currentState.copy(
                                products = emptyList(),
                                isLoading = false,
                                hasError = true,
                                errorMessage = result.message
                            )
                        }
                        Log.e(TAG, "Error al cargar productos: ${result.message}")
                    }
                }
            }
        }
    }

    private fun loadMore() {
        //Esto evita las peticiones simultaneassi esta cargando o cargando mas productos.
        if (_uiProductState.value.isLoading || _uiProductState.value.isLoadingMore) {
            return
        }

        /**
         * Si currentPage es igual o mayor a totalPage, ya no existen más
         * páginas para consultar.
         */
        if (currentPage >= totalPage)
            return

        val nextPage = currentPage + 1

        viewModelScope.launch {
            getProductsUseCase(
                page = nextPage,
                limit = pageSize,
                search = currentSearch,
                sort = if (_selectedOrder.value != null) "price" else null,
                order = _selectedOrder.value,
                status = _selectedStatus.value
            ).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiProductState.update { currentState ->
                            currentState.copy(
                                isLoadingMore = true,
                                hasError = false,
                                errorMessage = null
                            )
                        }
                    }

                    is Resource.Success -> {
                        currentPage = result.data.pagination.page
                        totalPage = result.data.pagination.totalPages
                        val currentProducts = _uiProductState.value.products
                        val newProducts = result.data.products
                        val mergedProducts = (currentProducts + newProducts).distinctBy { it.id }

                        _uiProductState.update { currentState ->
                            currentState.copy(
                                products = mergedProducts,
                                isLoadingMore = false,
                                hasError = false,
                                errorMessage = null
                            )
                        }
                        Log.d(TAG, "Productos recibidos: ${result.data.products}")
                    }

                    is Resource.Error -> {
                        _uiProductState.update { currentState ->
                            currentState.copy(
                                isLoadingMore = false,
                                hasError = true,
                                errorMessage = result.message
                            )
                        }
                        Log.d(TAG, "Error al cargar más prodcutos: ${result.message}")
                    }
                }
            }
        }
    }

    /**
     * Maneja la deteccion de scroll cerca del final para activar la paginación infinita
     */
    private fun handleScrollNearEnd(action: ProductListAction.OnScrollNearEnd) {
        if (action.totalItemsCount > 0 && action.lastVisibleItemIndex >= action.totalItemsCount - 3
        ) {
            loadMore()
        }
    }
    // Limpiar error de productos
    private fun clearProductsError() {
        _uiProductState.update { currentState ->
            currentState.copy(
                hasError = false,
                errorMessage = null
            )
        }
    }
}