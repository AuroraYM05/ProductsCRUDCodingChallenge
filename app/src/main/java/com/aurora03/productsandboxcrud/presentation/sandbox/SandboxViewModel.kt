package com.aurora03.productsandboxcrud.presentation.sandbox

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aurora03.productsandboxcrud.core.util.Resource
import com.aurora03.productsandboxcrud.domain.usecase.CreateSandboxUseCase
import com.aurora03.productsandboxcrud.domain.usecase.GetProductsUseCase
import com.aurora03.productsandboxcrud.domain.usecase.GetSavedSandboxUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SandboxViewModel @Inject constructor(
    private val createSandboxUseCase: CreateSandboxUseCase,
    private val getSavedSandboxUseCase: GetSavedSandboxUseCase,
    private val getProductsUseCase: GetProductsUseCase
): ViewModel(){

    private val _uiState = MutableStateFlow(SandboxState())
    val uiState : StateFlow<SandboxState> = _uiState.asStateFlow()

    fun onAction(action: SandboxAction){
        when(action){
            SandboxAction.CreateSandbox -> createSandbox()
            is SandboxAction.ClearError -> clearError()
        }
    }

    fun createSandbox(){
        val state = _uiState.value

        if (
            state.isLoading ||
            state.isCheckingSandbox ||
            state.sandbox != null
        ) return


        viewModelScope.launch {
            createSandboxUseCase().collect { resource ->
                when(resource){
                    is Resource.Loading -> {
                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoading = true,
                                errorMessage = null
                            )
                        }
                    }

                    is Resource.Success -> {
                        _uiState.update { currentState ->
                            currentState.copy(
                                sandbox = resource.data,
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                    }

                    is Resource.Error -> {
                        _uiState.update { currentState ->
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

    private fun clearError(){
        _uiState.update { currentState ->
            currentState.copy(
                errorMessage = null
            )
        }
    }

    private fun getSavedSandbox() {
        viewModelScope.launch {

            // Observamos el sandbox guardado localmente en DataStore.
            // Este Flow también notificará cuando sus datos sean eliminados.
            getSavedSandboxUseCase().collect { savedSandbox ->

                if (savedSandbox == null) {

                    // No hay un sandbox guardado.
                    // Por lo tanto, podemos mostrar directamente
                    // la pantalla para crear uno nuevo.
                    _uiState.update { currentState ->
                        currentState.copy(
                            sandbox = null,
                            isCheckingSandbox = false,
                            errorMessage = null
                        )
                    }

                } else {

                    val currentState = _uiState.value

                    // Evitamos realizar otra comprobación si ya estamos
                    // creando un sandbox o si este ya fue validado.
                    if (
                        currentState.isLoading ||
                        currentState.sandbox?.spaceId == savedSandbox.spaceId
                    ) {
                        return@collect
                    }

                    // Ocultamos los detalles mientras comprobamos
                    // si el servidor todavía reconoce este sandbox.
                    _uiState.update { current ->
                        current.copy(
                            sandbox = null,
                            isCheckingSandbox = true,
                            errorMessage = null
                        )
                    }

                    // Consultamos un solo producto.
                    // No necesitamos descargar todo el catálogo:
                    // solo comprobar que el servidor reconoce el espacio.
                    getProductsUseCase(
                        page = 1,
                        limit = 1
                    ).collect { resource ->

                        when (resource) {

                            is Resource.Loading -> {
                                // La comprobación sigue en curso.
                                _uiState.update { current ->
                                    current.copy(
                                        sandbox = null,
                                        isCheckingSandbox = true,
                                        errorMessage = null
                                    )
                                }
                            }

                            is Resource.Success<*> -> {
                                // El servidor reconoce el sandbox.
                                // Ahora sí podemos mostrar sus detalles.
                                _uiState.update { current ->
                                    current.copy(
                                        sandbox = savedSandbox,
                                        isCheckingSandbox = false,
                                        errorMessage = null
                                    )
                                }
                            }

                            is Resource.Error -> {

                                // Comprobamos si el sandbox sigue guardado.
                                // Si el error fue el 404 específico del espacio,
                                // el repositorio ya habrá limpiado DataStore.
                                val sandboxStillSaved =
                                    getSavedSandboxUseCase().first() != null

                                _uiState.update { current ->
                                    current.copy(
                                        // No mostramos detalles que no hemos
                                        // podido validar.
                                        sandbox = null,
                                        isCheckingSandbox = false,

                                        // Si todavía está guardado, no sabemos
                                        // si desapareció: podría ser un error
                                        // de conexión. Conservamos sus datos.
                                        errorMessage = if (sandboxStillSaved) {
                                            "No fue posible comprobar si tu sandbox " +
                                                    "sigue activo. Verifica tu conexión " +
                                                    "e inténtalo nuevamente."
                                        } else {
                                            // Si DataStore está vacío, permitimos
                                            // mostrar la pantalla de creación.
                                            null
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    init {
        getSavedSandbox()
    }
}