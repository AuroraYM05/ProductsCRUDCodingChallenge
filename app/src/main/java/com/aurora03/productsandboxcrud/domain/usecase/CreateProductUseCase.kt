package com.aurora03.productsandboxcrud.domain.usecase

import com.aurora03.productsandboxcrud.core.util.Resource
import com.aurora03.productsandboxcrud.domain.model.ProductRequest
import com.aurora03.productsandboxcrud.domain.repository.AppRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import com.aurora03.productsandboxcrud.domain.model.Product

class CreateProductUseCase @Inject constructor(
    private val repository: AppRepository
) {
    operator fun invoke(request: ProductRequest): Flow<Resource<Product>> =
        repository.createProduct(request)
}