package com.aurora03.productsandboxcrud.data.repository

import android.util.Log
import com.aurora03.productsandboxcrud.core.util.Resource
import com.aurora03.productsandboxcrud.data.local.SandboxDataStore
import com.aurora03.productsandboxcrud.data.mapper.ProductMapper
import com.aurora03.productsandboxcrud.data.mapper.SandboxMapper
import com.aurora03.productsandboxcrud.data.model.ApiErrorResponseDto
import com.aurora03.productsandboxcrud.data.service.ApiService
import com.aurora03.productsandboxcrud.domain.model.Product
import com.aurora03.productsandboxcrud.domain.model.ProductPage
import com.aurora03.productsandboxcrud.domain.model.ProductRequest
import com.aurora03.productsandboxcrud.domain.model.ProductUpdateRequest
import com.aurora03.productsandboxcrud.domain.model.Sandbox
import com.aurora03.productsandboxcrud.domain.repository.AppRepository
import com.squareup.moshi.Moshi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject


class AppRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val productMapper: ProductMapper,
    private val sandboxMapper: SandboxMapper,
    private val sandboxDataStore: SandboxDataStore,
    private val moshi: Moshi
): AppRepository {

    private val errorAdapter = moshi.adapter(ApiErrorResponseDto::class.java)

    companion object{
        private const val TAG = "AppRepositoryImpl"
    }
    override fun getProducts(
        page: Int,
        limit: Int,
        search: String?,
        status: String?,
        //categoryId: String?,
        sort: String?,
        order: String?,
    ): Flow<Resource<ProductPage>> = flow {
        emit(Resource.Loading) //Estado inicial de la función

        try {
            Log.d(TAG, "Iniciando la peticion de productos.")

            val spaceId = getSandboxSpaceId()

            if (spaceId == null){
                emit(Resource.Error("No existe un sandbox guardado. Crea uno nuevamente"))
                return@flow
            }
            //Guarda la petición
            val responseProducts = apiService.getProducts(
                spaceId = spaceId,
                page = page,
                limit = limit,
                search = search,
                status = status,
                sort = sort,
                order = order
            )
            //Se comprueba que la respuesta HTTP sea exitosa
            if (responseProducts.isSuccessful){
                //Guardar el cuerpo de la respuesta
                val dto = responseProducts.body()
                //Se comprueba si el cuerpo de la respuesta no es nulo.
                if(dto != null){
                    //Convierte el DTO recibido de la API en un modelo de dominio ProductPage
                    val productPage = productMapper.mapToPage(dto)
                    emit(Resource.Success(productPage))
                }else{
                    emit(Resource.Error(responseProducts.message()?:
                    "No se logro cargar los productos"))
                }
            }else{
                //Se obtiene el cuerpo del error y la convierte en texto
                val errorJson = responseProducts.errorBody()?.string()
                //Convertimos el json en un objeto Kotlin
                val apiError = errorJson?.let { json ->
                    errorAdapter.fromJson(json)
                }
                //Comprobamos si el servidor respondio que el sandbox ya no existe
                val isSandboxNotFound = responseProducts.code() == 404 &&
                        apiError?.error?.message?.contains("El espacio indicado no existe",
                        ignoreCase = true) == true
                //Si el error corresponde a un sandbox inexistente
                if (isSandboxNotFound){
                    //Se elimina la información del sandbox inactivo o eliminado
                    sandboxDataStore.clearSandbox()
                    //Se informa que es necesario para crear un sandbox.
                    emit(Resource.Error(
                        "Tu sandbox ya no existe. Crea uno nuevo para continuar"))
                    //Se finaliza el flujo
                    return@flow
                }
                //Se obtiene el error del parametro fields
                val errorFields = apiError?.error?.fields
                //Se comprueba si existen errores
                val errorMessage = if(!errorFields.isNullOrEmpty()){
                    /**
                     * Se recorre las entradas del map
                     * field = contiene el nombre del parametro
                     * messages = contiene la lista de mensajes de error
                     * joinToString() une los errores y los separa
                     */
                    errorFields.entries.joinToString("\n"){
                            (field, messages) ->
                        "$field: ${messages.joinToString(" , ")}"
                    }
                }else{
                    //Si no existe mensajes en field se manda un mensaje general
                    apiError?.error?.message?: responseProducts.message()
                }

                //Emite el error
                emit(Resource.Error(
                    "Error HTTP ${responseProducts.code()}: $errorMessage"
                ))
            }
        }catch (e: CancellationException){
            throw e
        }catch (e: Exception){
            emit(Resource.Error(message = "No fue posible cargar los productos. " +
            "Verifica tu conexión a internet e inténtarlo nuevamente.", e))
        }
    }

    override fun getProductById(id: String): Flow<Resource<Product>> = flow {
        emit(Resource.Loading)
        try {
            val spaceId = getSandboxSpaceId()

            if (spaceId == null){
                emit(Resource.Error("No existe un sandbox guardado," +
                        "Crea uno nuevamente"))
                return@flow
            }
            val response = apiService.getProductById(spaceId = spaceId, id = id)
            if (response.isSuccessful){
                val dto = response.body()?.data
                if (dto != null){
                    val product = productMapper.mapToDomain(dto)
                    emit(Resource.Success(data = product))
                }else{
                    emit(Resource.Error(response.message()))
                }
            }else{
                val errorJson = response.errorBody()?.string()

                val apiError = errorJson?.let { json ->
                    errorAdapter.fromJson(json)
                }
                apiError?.requestId?.let { requestId ->
                    Log.e(TAG, "Error en la petición, requestId: $requestId")
                }
                val errorMessage = when(response.code()) {
                    404 -> "El producto no fue encontrado"
                    422 -> "El identificador del producto no es valido"
                    403 -> "No tienes permiso para consultar este producto"
                    else -> "No fue posible cargar el detalle del producto"
                }
                emit(Resource.Error(errorMessage))
            }
        }catch (e: CancellationException){
            throw e
        }catch (e: Exception){
            emit(Resource.Error(message = "No fue posible cargar el detalle del producto. " +
                    "Verifica tu conexión a internet e intentalo nuevamente", e))
        }
    }

    override fun createSandbox(): Flow<Resource<Sandbox>> = flow{

        //Indica que la operación esta iniciando
        emit(Resource.Loading)

        try {
            //Solicitamos al apiService crear el sandbox
            val response = apiService.postSandbox()

            //Comprobamos si la respuesta fue exitosa
            if (response.isSuccessful){
                val dto = response.body()?.data

                if (dto != null){
                    val sandbox = sandboxMapper.mapToDomainSandbox(dto)
                    //Guarda los datos del sandbox en DataStore
                    sandboxDataStore.saveSandbox(sandbox)
                    //Se informa que termino correctamente
                    emit(Resource.Success(data = sandbox))
                } else {
                    emit(Resource.Error("La respuesta esta vacia"))
                }
            }else{
                emit(Resource.Error(
                    "Error HTTP ${response.code()}: ${response.message()}"
                ))
            }
        }catch (e: CancellationException){
            throw e
        }catch (e: Exception){
            Log.e(TAG, "Error al crear el sandbox", e)

            emit(Resource.Error(
                message = "No fue posible crear el sandbox. " +
                        "Verifica tu conexion e intentalo nuevamente", e
            ))
        }
    }

    override fun createProduct(request: ProductRequest): Flow<Resource<Product>> = flow {
        //Indica que la operación esta iniciando
        emit(Resource.Loading)

        try {
            //Se convierte el request
            val productRequest = productMapper.mapToDataProductRequest(request)

            val spaceId = getSandboxSpaceId()

            if (spaceId == null){
                emit(Resource.Error("No existe un sandbox guardado," +
                        "Crea uno nuevamente"))
                return@flow
            }
            Log.d(TAG, "Iniciando la creación del producto.")
            val response = apiService.createProduct(spaceId = spaceId, request = productRequest)

            if (response.isSuccessful){
                val dto = response.body()?.data

                if (dto != null){
                    val productCreated = productMapper.mapToDomain(dto)
                    emit(Resource.Success(data = productCreated))
                } else {
                    emit(Resource.Error("La respuesta esta vacia"))
                }
            }else{
                emit(Resource.Error(
                    "Error HTTP ${response.code()}: ${response.message()}"
                ))
            }
        }catch (e: CancellationException){
            throw e
        }catch (e: Exception){
            Log.e(TAG, "Error al crear el producto", e)

            emit(Resource.Error(
                message = "No fue posible crear el producto. " +
                        "Verifica tu conexion e intentalo nuevamente", e
            ))
        }
    }

    override fun updateProduct(id: String, request: ProductUpdateRequest): Flow<Resource<Product>>
    = flow{
        //Indica que la operación esta iniciando
        emit(Resource.Loading)

        try {
            //Convertimos el requests de domain a data con el mapper
            val productUpdateRequest = productMapper.mapToDataProductUpdateRequest(request)
            Log.d(TAG, "Iniciando la actualización del producto.")

            val spaceId = getSandboxSpaceId()

            if (spaceId == null){
                emit(Resource.Error("No existe un sandbox guardado," +
                        "Crea uno nuevamente"))
                return@flow
            }

            //Se llama al apiservice enviando el spaceid, id y request.
            val response = apiService.updateProduct(spaceId = spaceId, id = id, request = productUpdateRequest)

            if (response.isSuccessful){
                val dto = response.body()?.data
                if (dto != null){
                    val productUpdate = productMapper.mapToDomain(dto)
                    emit(Resource.Success(data = productUpdate))
                }else{
                    emit(Resource.Error(response.message()))
                }
            }else{
                val errorJson = response.errorBody()?.string()

                val apiError = errorJson?.let { json ->
                    errorAdapter.fromJson(json)
                }
                apiError?.requestId?.let { requestId ->
                    Log.e(TAG, "Error en la petición, requestId: $requestId")
                }
                val errorMessage = when(response.code()) {
                    404 -> "El producto no fue encontrado"
                    422 -> "Los datos enviados no son validos"
                    403 -> "No tienes permiso para actualizar este producto"
                    else -> "No fue posible actualizar el producto"
                }
                emit(Resource.Error(errorMessage))
            }
        }catch (e: CancellationException){
            throw e
        }catch (e: Exception){
            Log.e(TAG, "Error al actualizar el producto", e)

            emit(Resource.Error(
                message = "No fue posible actualizar el producto. " +
                        "Verifica tu conexion e intentalo nuevamente", e
            ))
        }
    }

    override fun deleteProduct(id: String): Flow<Resource<Unit>> = flow {
        //Indica que la operación esta iniciando
        emit(Resource.Loading)
        try {
            val spaceId = getSandboxSpaceId()

            if (spaceId == null){
                emit(Resource.Error("No existe un sandbox guardado," +
                        "Crea uno nuevamente"))
                return@flow
            }

            //Se llama al apiservice enviando el spaceId y el id del producto a eliminar
            val response = apiService.deleteProduct(spaceId = spaceId, id = id)

            if (response.isSuccessful){
                emit(Resource.Success(Unit))
            }else{
                emit(Resource.Error(response.message()))
            }
        }catch (e: CancellationException) {
            throw e
        }catch (e: Exception){
            Log.e(TAG, "Error al eliminar el producto", e)

            emit(Resource.Error(
                message = "No fue posible eliminar el producto. " +
                        "Verifica tu conexion e intentalo nuevamente", e
            ))
        }
    }

    // Recupera los datos completos del sandbox guardado localmente.
    override fun getSavedSandbox(): Flow<Sandbox?> {
        return sandboxDataStore.sandbox
    }

    // Recupera el identificador del sandbox almacenado localmente.
    private suspend fun getSandboxSpaceId(): String? {
        return sandboxDataStore.getSpaceId()
    }
}