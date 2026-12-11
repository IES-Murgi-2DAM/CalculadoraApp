package es.murgitic.calculadoraapp.ui.theme

import android.app.Activity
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
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

/**
 * Tema visual de la aplicación.
 *
 * Es el tema generado por Android Studio con Material 3. Se mantiene sin
 * personalizar, tal como pide el enunciado. Desde Android 12 usa el color
 * dinámico del sistema; en versiones anteriores emplea los esquemas morados
 * por defecto.
 *
 * Los componentes no escriben colores literales: leen `MaterialTheme.colorScheme`
 * y, por tanto, se adaptan solos al modo claro, al modo oscuro y al color
 * dinámico.
 *
 * @param darkTheme Usa el esquema oscuro. Por defecto sigue la configuración
 *   del sistema.
 * @param dynamicColor Usa los colores del fondo de pantalla en Android 12 o
 *   superior. Las previews lo desactivan para que el resultado sea estable.
 * @param content Contenido al que se aplica el tema.
 */
@Composable
fun CalculadoraAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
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