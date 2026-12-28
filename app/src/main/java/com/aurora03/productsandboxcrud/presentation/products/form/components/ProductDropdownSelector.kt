package com.aurora03.productsandboxcrud.presentation.products.form.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aurora03.productsandboxcrud.R
import com.aurora03.productsandboxcrud.ui.theme.Inter

@Composable
fun ProductDropdownSelector(
    label: String, //Texto para identificar el selector
    selectedOption: String, //Opcion seleccionada actualmente
    options: List<String>, //Listas de opciones
    onOptionSelected: (String) -> Unit, //Funcion que comunica la opcion seleccionada
    icon: Int,
    modifier: Modifier = Modifier
){
    var expanded by remember {
        mutableStateOf(false)
    }

    Box (
        modifier = modifier
    ){
        Column (
            modifier = Modifier.fillMaxWidth()
        ){
            Row(

            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(25.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = label,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(2.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)

                    // Agrega un borde alrededor del selector.
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Establece el color de fondo del selector.
                    .background(
                        MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(12.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()


                        // Cuando el usuario pulsa el campo,
                        // cambia expanded a true y abre el menú.
                        .clickable {
                            expanded = true
                        }

                        // Agrega espacio interno alrededor del contenido.
                        .padding(12.dp),

                    // Alinea verticalmente el texto y el icono al centro.
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedOption,

                        // Ocupa el espacio disponible antes del icono.
                        modifier = Modifier.weight(1f),

                        fontFamily = Inter,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Icon(
                        painter = painterResource(R.drawable.arrow_down),

                        // Describe la función del icono para accesibilidad.
                        contentDescription = "Mostrar opciones",

                        modifier = Modifier.size(24.dp),

                        // Utiliza el color principal del tema.
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                DropdownMenu(

                    // Determina si el menú se muestra o permanece oculto.
                    expanded = expanded,

                    // Se ejecuta cuando el usuario cierra el menú
                    // tocando fuera de él o descartándolo.
                    onDismissRequest = {
                        expanded = false
                    },

                    // Define el color de fondo del menú.
                    containerColor = MaterialTheme.colorScheme.surface
                ) {

                    options.forEach { option ->

                        // Crea un elemento seleccionable por cada opción.
                        DropdownMenuItem(

                            // Texto que se muestra en cada elemento.
                            text = {
                                Text(option)
                            },

                            // Icono que aparece a la derecha del elemento.
                            trailingIcon = {

                                // Comprueba si esta opción coincide
                                // con la opción actualmente seleccionada.
                                if (selectedOption == option) {

                                    // Si coincide, muestra una palomita.
                                    Icon(
                                        painter = painterResource(
                                            R.drawable.check_small),
                                        contentDescription = "Opción seleccionada",
                                        modifier = Modifier.size(24.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },

                            // Acción que se ejecuta al seleccionar una opción.
                            onClick = {

                                // Comunica al componente padre
                                // cuál fue la opción seleccionada.
                                onOptionSelected(option)

                                // Cierra el menú después de seleccionar.
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}