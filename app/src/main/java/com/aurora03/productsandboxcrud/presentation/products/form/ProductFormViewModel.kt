package com.aurora03.productsandboxcrud.presentation.products.form
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aurora03.productsandboxcrud.core.util.Resource
import com.aurora03.productsandboxcrud.domain.model.ProductRequest
import com.aurora03.productsandboxcrud.domain.model.ProductUpdateRequest
import com.aurora03.productsandboxcrud.domain.usecase.CreateProductUseCase
import com.aurora03.productsandboxcrud.domain.usecase.GetProductByIdUseCase
import com.aurora03.productsandboxcrud.domain.usecase.UpdateProductUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class ProductFormViewModel @Inject constructor(
    private val createProductUseCase: CreateProductUseCase,
    private val updateProductUseCase: UpdateProductUseCase,
    private val getProductByIdUseCase: GetProductByIdUseCase
): ViewModel(){
    private val _uiFormState = MutableStateFlow(ProductFormState())
    val uiFormState : StateFlow<ProductFormState> = _uiFormState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<ProductFormEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    fun onAction(action: ProductFormAction){
        when(action){
            is ProductFormAction.OnNameChange -> { _uiFormState.update {
                it.copy(
                    productName = action.value
                )
            }}
            is ProductFormAction.OnDescriptionChange -> { _uiFormState.update {
                it.copy(
                    productDescription = action.value
                )
            }}
            is ProductFormAction.OnPriceChange -> { _uiFormState.update {
                it.copy(
                    productPrice = action.value
                )
            }}
            is ProductFormAction.OnStockChange -> {_uiFormState.update {
                it.copy(
                    productStock = action.value
                )
            }}
            is ProductFormAction.OnCurrencyChange -> {_uiFormState.update {
                it.copy(
                    productCurrency = action.value
                )
            }}
            is ProductFormAction.OnStatusChange -> {_uiFormState.update {
                it.copy(
                    productStatus = action.value
                )
            }}
            is ProductFormAction.CreateProduct -> createProduct()
            is ProductFormAction.LoadProductForEdit -> {
                loadProductFormEdit(action.productId)
            }
            is ProductFormAction.UpdateProduct -> updateProduct(action.productId)
            is ProductFormAction.NavigateBack -> {}
            is ProductFormAction.ClearError -> clearError()
        }
    }

    fun createProduct(){
        //Obtiene el estado actual del formulario
        val state = _uiFormState.value

        //Evita enviar otra petición mientras exista una en proceso
        if (state.isLoading) return

        //Validamos los campos antes de convertir sus valores.
        val validationError = validateForm(state)

        //Si existe un error, actualizamos el estado y detenemos la ejecución.
        if (validationError != null){
            _uiFormState.update {
                it.copy(errorMessage = validationError)
            }
            return
        }

        //Se obtiene el precio escrito por el usuario
        val priceInCents = state.productPrice
            .trim()
            //Convierte el string a Bigdecimal
            .toBigDecimal()
            //Se multiplica por 100 para convertirla a centavos
            .multiply(100.toBigDecimal())
            //Convertimos el resultado a entero
            .toInt()

        //Convertimos el stock a entero
        val stock = state.productStock
            .trim()
            .toInt()


        val request = ProductRequest(
            name = state.productName,
            description = state.productDescription,
            price = priceInCents,
            currency = state.productCurrency,
            stock = stock,
            status = state.productStatus
        )
        viewModelScope.launch {
            createProductUseCase(request = request).collect { resource ->
                when(resource){
                    is Resource.Loading -> {
                        _uiFormState.update { currentState ->
                            currentState.copy(
                                isLoading = true,
                                errorMessage = null
                            )
                        }
                    }
                    is Resource.Success -> {
                        _uiFormState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                        _uiEvent.emit(ProductFormEvent.ProductCreated)
                    }
                    is Resource.Error -> {
                        _uiFormState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                errorMessage = resource.message
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Carga los productos para mostrarlos en el formulario de edición.
     */
    private fun loadProductFormEdit(productId: String){
        viewModelScope.launch {
            getProductByIdUseCase(productId).collect { resource ->
                when(resource){
                    is Resource.Loading -> {
                        _uiFormState.update { state ->
                            state.copy(
                                isLoading = true,
                                errorMessage = null
                            )
                        }
                    }

                    is Resource.Success -> {
                        val product = resource.data
                        _uiFormState.update { state ->
                            state.copy(
                                productName = product.name,
                                productDescription = product.description,

                                productPrice = (product.price / 100.0).toString(),
                                productStock = product.stock.toString(),
                                productCurrency = product.currency,
                                productStatus = product.status,
                                productId = productId,
                                productVersion = product.version,
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                    }

                    is Resource.Error -> {
                        _uiFormState.update { state ->
                            state.copy(
                                isLoading = false,
                                errorMessage = resource.message
                            )
                        }
                    }
                }
            }
        }
    }

    fun updateProduct(productId: String){
        val state = _uiFormState.value
        val version = state.productVersion ?: return

        val request = ProductUpdateRequest(
            name = state.productName,
            stock = state.productStock.toInt(),
            version = version
        )

        viewModelScope.launch {
            updateProductUseCase( productId, request).collect { resource ->
                when(resource){
                    is Resource.Loading -> {
                        _uiFormState.update { currentState ->
                            currentState.copy(
                                isLoading = true,
                                errorMessage = null
                            )
                        }
                    }

                    is Resource.Success<*> -> {
                        _uiFormState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                        _uiEvent.emit(ProductFormEvent.ProductUpdated)
                    }

                    is Resource.Error -> {
                        _uiFormState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                errorMessage = resource.message
                            )
                        }
                    }
                }
            }
        }

    }

    private fun validateForm(state: ProductFormState): String? {
        //Comprobar si el nombre esta vacio o contiene solo espacios.

        if (state.productName.isBlank()){
            return "El nombre del producto es obligatorio"
        }

        //El el valor no es numerioc, devuelve null en lugar de lanzar una excepcion
        val price = state.productPrice
            .trim() //Elimina espacios al inicio y al final
            .toBigDecimalOrNull() //Intenta convertirlo a decimales

        //Comprueba si la conversion del precio fallo
        if (price == null){
            return "Ingresa un precio valido"
        }

        if (price <= BigDecimal.ZERO){
            return "El precio debe ser mayor que cero"
        }

        //Comprueba que el precio no tengan mas de dos decimales
        if (price.stripTrailingZeros().scale() > 2){
            return "El precio solo puede tener dos decimales"
        }

        //Comprueba que el numero sea valido y entero
        val stock = state.productStock
            .trim()
            .toIntOrNull()

        //Comprueba si la conversion del stock fallo.
        if (stock == null){
            return "Ingresa una cantidad de stock valida"
        }

        //El stock puede ser cero, pero no puede ser negativo
        if (stock < 0){
            return "El stock no puede ser negativo"
        }

        return null
    }
    private fun clearError(){
        _uiFormState.update { currentState ->
            currentState.copy(
                errorMessage = null
            )
        }
    }
}