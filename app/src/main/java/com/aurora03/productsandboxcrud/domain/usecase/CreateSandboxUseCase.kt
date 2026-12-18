package com.aurora03.productsandboxcrud.domain.usecase

import com.aurora03.productsandboxcrud.core.util.Resource
import com.aurora03.productsandboxcrud.domain.model.Sandbox
import com.aurora03.productsandboxcrud.domain.repository.AppRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CreateSandboxUseCase @Inject constructor(
    private val repository: AppRepository
) {
    operator fun invoke(): Flow<Resource<Sandbox>> = repository.createSandbox()
}