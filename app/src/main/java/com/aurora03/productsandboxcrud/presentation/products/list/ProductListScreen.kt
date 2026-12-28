package com.aurora03.productsandboxcrud.presentation.products.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aurora03.productsandboxcrud.R
import com.aurora03.productsandboxcrud.domain.model.Category
import com.aurora03.productsandboxcrud.domain.model.Product
import com.aurora03.productsandboxcrud.presentation.products.components.ProductLisItem
import com.aurora03.productsandboxcrud.presentation.products.components.ProductSearchField
import com.aurora03.productsandboxcrud.presentation.products.components.ProductSortSelector
import com.aurora03.productsandboxcrud.presentation.products.components.ProductStatusSelector
import com.aurora03.productsandboxcrud.ui.theme.Inter
import com.aurora03.productsandboxcrud.ui.theme.ProductSandboxCRUDTheme

@Composable
fun ProductListScreen(
    onNavigateToCreate: () -> Unit,
    onNavigateToDetails: (String) -> Unit,
    productCreated: Boolean,
    onProductCreatedHandled: () -> Unit,
    viewModel: ProductListViewModel = hiltViewModel(),
){
    val uiState by viewModel.uiProductState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.onAction(ProductListAction.LoadProducts)
    }

    LaunchedEffect(productCreated) {
        if (productCreated){
            snackbarHostState.showSnackbar(
                message = "Producto creado correctamente"
            )
            onProductCreatedHandled()
        }
    }
    //Observa el orden seleccionado en el ViewModel
    val selectedOrder by viewModel.selectedOrder.collectAsStateWithLifecycle()

    //Observa el status seleccionado en el ViewModel
    val selectedStatus by viewModel.selectedStatus.collectAsStateWithLifecycle()

    ProductListContent(
        state = uiState,
        onNavigateToCreate = onNavigateToCreate,
        snackbarHostState = snackbarHostState,
        selectedOrder = selectedOrder,
        //Pasa la función del viewModel que recibe los cambios.
       onOrderSelected = {order ->
            viewModel.onSortOrderSelected(order)
        },
        selectedStatus = selectedStatus,
        onStatusSelected = {orderStatus ->
            viewModel.onStatusSelected(orderStatus)
        },
        onAction = { action ->
            when(action){
                is ProductListAction.OnProductClicked -> onNavigateToDetails(action.productId)
                else -> viewModel.onAction(action)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductListContent(
    onNavigateToCreate: () -> Unit,
    snackbarHostState: SnackbarHostState,
    state: ProductListState,
    selectedOrder: String?,
    onOrderSelected: (String?) -> Unit,
    selectedStatus: String?,
    onStatusSelected: (String?) -> Unit,
    onAction:(ProductListAction) -> Unit
){
    val listState = rememberLazyListState()

    var searchQuery by remember {
        mutableStateOf("")
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            val lastVisibleItemIndex = listState.layoutInfo.visibleItemsInfo
                .lastOrNull()?.index ?: 0

            val totalItemsCount = listState.layoutInfo.totalItemsCount
            lastVisibleItemIndex to totalItemsCount
        }.collect { (lastVisibleItemIndex, totalItemsCount) ->
            onAction(
                ProductListAction.OnScrollNearEnd(
                    lastVisibleItemIndex = lastVisibleItemIndex,
                    totalItemsCount = totalItemsCount
                )
            )
        }
    }

    Scaffold(
        modifier = Modifier,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.text_products),
                        fontSize = 20.sp,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                onClick = onNavigateToCreate
            ) {
                Icon(
                    painter = painterResource(R.drawable.add),
                    contentDescription = "Crear producto",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface)
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            Spacer(modifier = Modifier.height(2.dp))

            ProductSearchField(
                searchQuery = searchQuery,
                onSearchQueryChange = { newQuery ->
                    searchQuery = newQuery
                },
                onSearch = {
                    onAction(
                        ProductListAction.SearchProducts(
                            query = searchQuery
                        )
                    )
                }
            )

            Spacer(modifier = Modifier.height(3.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp ),
                horizontalArrangement = Arrangement.spacedBy(8.dp)

            ) {
                    ProductStatusSelector(
                        modifier = Modifier.weight(1f),
                        selectedStatus = selectedStatus,
                        onStatusSelected = onStatusSelected
                    )

                    ProductSortSelector(
                        modifier = Modifier.weight(1f),
                        //Muestra el orden seleccionado
                        selectedOrder = selectedOrder,

                        //Comunica al ViewModel los cambios de selección
                        onOrderSelected = onOrderSelected
                    )
            }
            Spacer(modifier = Modifier.height(3.dp))

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when {
                    //Estado: Esta cargando y no hay productos
                    //Se muestra el indicador de carga
                    state.isLoading && state.products.isEmpty() -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    //Si existe productos se muestra
                    state.products.isNotEmpty() -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            state = listState
                        ) {
                            items(
                                items = state.products,
                                key = { product -> product.id }
                            ) { product ->
                                ProductLisItem(
                                    product = product,
                                    onClick = {
                                            onAction(ProductListAction.OnProductClicked(product.id))
                                    }
                                )
                            }
                        }
                    }

                    //Error en la carga y no hay productos disponibles
                    //Se muestra el mensaje de error y un bootn para recargar
                    state.hasError && state.products.isEmpty() -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = state.errorMessage
                                    ?: stringResource(R.string.errorMessage),
                                textAlign = TextAlign.Center
                            )
                            Button(onClick = {
                                onAction(ProductListAction.LoadProducts)
                            }) { Text(stringResource(R.string.txt_btn_error)) }
                        }
                        //Cuando se realiaza la carga sin errores pero no hay publicaciones,
                        //se muestra un mensaje
                    }
                    state.products.isEmpty() -> {
                        Text(
                            text = "Aún no hay productos",
                            modifier = Modifier.align(Alignment.Center),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
val products = listOf(
    Product(
        id = "d0000000-0000-4000-8000-000000000108",
        spaceId = "d0000000-0000-4000-8000-000000000000",
        ownerId = null,
        name = "Soporte ajustable para laptop",
        description = "Soporte de aluminio plegable con 6 niveles de altura.",
        price = 34900,
        currency = "MXN",
        stock = 20,
        status = "ACTIVE",
        categoryId = "d0000000-0000-4000-8000-00000000000c",
        images = emptyList(),
        version = 1,
        createdAt = "2026-11-24T17:53:05.720Z",
        updatedAt = "2026-11-29T23:14:00.436Z",
        category = Category(
            "d0000000-0000-4000-8000-00000000000c",
            "Accesorios", "Accesorios"
        )

    ),
    Product(
        id = "d0000000-0000-4000-8000-000000000110",
        spaceId = "d0000000-0000-4000-8000-000000000000",
        ownerId = null,
        name = "Mesa ajustable con botones para ajustes",
        description = "Soporte de aluminio plegable con 6 niveles de altura.",
        price = 51480,
        currency = "MXN",
        stock = 20,
        status = "ACTIVE",
        categoryId = "d0000000-0000-4000-8000-00000000000c",
        images = emptyList(),
        version = 1,
        createdAt = "2026-11-24T17:53:05.720Z",
        updatedAt = "2026-11-29T23:14:00.436Z",
        category = Category(
            "d0000000-0000-4000-8000-00000000000c",
            "Accesorios", "Accesorios"
        )
    ),
    Product(
        id = "d0000000-0000-4000-8000-000000000111",
        spaceId = "d0000000-0000-4000-8000-000000000000",
        ownerId = null,
        name = "Lámpara LED de escritorio regulable",
        description = "Lámpara con intensidad ajustable y puerto USB integrado.",
        price = 28590,
        currency = "MXN",
        stock = 12,
        status = "INACTIVE",
        categoryId = "d0000000-0000-4000-8000-00000000000c",
        images = emptyList(),
        version = 1,
        createdAt = "2026-12-01T10:30:00.000Z",
        updatedAt = "2026-12-10T15:45:00.000Z",
        category = Category(
            "d0000000-0000-4000-8000-00000000000c",
            "Accesorios", "Accesorios"
        )
    )
)

@Preview(showBackground = true)
@Composable
fun ProductListScreenPreview() {
    ProductSandboxCRUDTheme {
        ProductListContent(
            state = ProductListState(
                products = products,
            ),
            onAction = {},
            onNavigateToCreate = {},
            snackbarHostState = remember { SnackbarHostState() },
            onOrderSelected = {},
            selectedOrder = null,
            onStatusSelected = {},
            selectedStatus = null,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProductListScreenDarkPreview() {
    ProductSandboxCRUDTheme (darkTheme = true) {
        ProductListContent(
            state = ProductListState(
                products = products,
            ),
            onAction = {},
            onNavigateToCreate = {},
            snackbarHostState = remember { SnackbarHostState() },
            onOrderSelected = {},
            selectedOrder = null,
            onStatusSelected = {},
            selectedStatus = null,
        )
    }
}

