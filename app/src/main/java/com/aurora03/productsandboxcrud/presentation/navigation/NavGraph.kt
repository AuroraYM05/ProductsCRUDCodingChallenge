package com.aurora03.productsandboxcrud.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.aurora03.productsandboxcrud.presentation.products.details.ProductDetailScreen
import com.aurora03.productsandboxcrud.presentation.products.form.create.ProductFormCreateScreen
import com.aurora03.productsandboxcrud.presentation.products.form.edit.ProductFormEditScreen
import com.aurora03.productsandboxcrud.presentation.products.list.ProductListScreen
import com.aurora03.productsandboxcrud.presentation.sandbox.SandboxCreateScreen

@Composable
fun AppNavGraph(
    navController: NavHostController
){
    NavHost(
        navController = navController,
        startDestination = Screen.SandBox
    ){

        composable <Screen.SandBox>{
            SandboxCreateScreen(
                onSandboxCreate = {
                    navController.navigate(Screen.ProductList){
                        popUpTo<Screen.SandBox>{
                            inclusive = true
                        }
                    }
                }
            )
        }

        //backStackEntry representa la entrada de esta pantalla en el historial
        composable<Screen.ProductList>{ backStackEntry ->

            val productCreated by backStackEntry.savedStateHandle
                .getStateFlow("product_created", false)
                .collectAsStateWithLifecycle()

            ProductListScreen(
                onNavigateToCreate = {
                    navController.navigate(Screen.ProductCreate)
                },
                onNavigateToDetails = { productId ->
                    navController.navigate(Screen.ProductDetail(productId = productId))
                },
                productCreated = productCreated,
                onProductCreatedHandled = {
                    backStackEntry.savedStateHandle["product_created"] = false
                }
            )
        }

        // Crear producto
        composable<Screen.ProductCreate> {
            ProductFormCreateScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onProductCreated = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("product_created", true)

                    navController.popBackStack()
                }
            )
        }

        composable<Screen.ProductEdit> { backStackEntry ->
            val productEditRoute = backStackEntry.toRoute<Screen.ProductEdit>()

            ProductFormEditScreen(
                productId = productEditRoute.productId,
                onNavigateBack = {navController.popBackStack()},
                onProductUpdated = {
                    navController.popBackStack<Screen.ProductList>(inclusive = false)
                }
            )
        }


        //Detalles del producto
        composable<Screen.ProductDetail> { backStackEntry ->
            val productDetailRoute = backStackEntry.toRoute<Screen.ProductDetail>()
            ProductDetailScreen(
                productId = productDetailRoute.productId,
                onNavigateBack = { navController.popBackStack() },
            onNavigateToEdit = {
                navController.navigate(
                    Screen.ProductEdit(
                        productId = productDetailRoute.productId
                    )
                )
            })
        }
    }
}