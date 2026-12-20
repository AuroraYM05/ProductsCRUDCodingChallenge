package com.aurora03.productsandboxcrud.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.aurora03.productsandboxcrud.presentation.products.details.ProductDetailScreen
import com.aurora03.productsandboxcrud.presentation.products.form.create.ProductFormCreateScreen
import com.aurora03.productsandboxcrud.presentation.products.list.ProductListScreen

@Composable
fun AppNavGraph(
    navController: NavHostController
){
    NavHost(
        navController = navController,
        startDestination = Screen.ProductList
    ){
        composable<Screen.ProductList>{
            ProductListScreen(
                onNavigateToCreate = {
                    navController.navigate(Screen.ProductCreate)
                },
                onNavigateToDetails = { productId ->
                    navController.navigate(Screen.ProductDetail(productId = productId))
                }
            )
        }

        // Crear producto
        composable<Screen.ProductCreate> {
            ProductFormCreateScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        //Detalles del producto
        composable<Screen.ProductDetail> { backStackEntry ->
            val productDetailRoute = backStackEntry.toRoute<Screen.ProductDetail>()
            ProductDetailScreen(
                productId = productDetailRoute.productId,
                onNavigateBack = {navController.popBackStack()}
            )
        }
    }
}