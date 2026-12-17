package com.aurora03.productsandboxcrud.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(

    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceContainer = SurfaceContainerDark,

    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,

    secondary = sucessDark,


    onSurface = OnSurfaceDark,
    onSurfaceVariant = OnSurfaceVariantDark,

    outline = outlineDark,

    primaryContainer = primaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,

    //Etiqueta de disponible
    secondaryContainer = SuccessContainerDark, //Fondo de etiquetas de exito
    onSecondaryContainer = OnSuccessContainerDark, //Texto e iconos de la etiqueta de exito

    //Etiqueta de error
    error = errorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

private val LightColorScheme = lightColorScheme(

    background = BackgroundLight,
    surface = SurfaceLight,
    surfaceContainer = SurfaceContainerLight,

    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,

    secondary = sucessLight,

    onSurface = OnSurfaceLight,
    onSurfaceVariant = OnSurfaceVariantLight,

    outline = outlineLight,
    primaryContainer = primaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,

    // Etiqueta de disponible
    secondaryContainer = SuccessContainerLight,
    onSecondaryContainer = OnSuccessContainerLight,

    // Etiqueta de error
    error = errorlight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

@Composable
fun ProductSandboxCRUDTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}