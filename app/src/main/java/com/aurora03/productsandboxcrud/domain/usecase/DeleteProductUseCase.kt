package com.aurora03.productsandboxcrud.domain.usecase

import com.aurora03.productsandboxcrud.core.util.Resource
import com.aurora03.productsandboxcrud.domain.repository.AppRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DeleteProductUseCase @Inject constructor(
    private val repository: AppRepository
) {
    operator fun invoke(id: String,): Flow<Resource<Unit>> =
        repository.deleteProduct(id)
}