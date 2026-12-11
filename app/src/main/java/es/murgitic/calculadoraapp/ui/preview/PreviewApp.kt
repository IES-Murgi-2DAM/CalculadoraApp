package es.murgitic.calculadoraapp.ui.preview

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import es.murgitic.calculadoraapp.ui.theme.CalculadoraAppTheme

/**
 * Envoltorio común para todas las previsualizaciones.
 *
 * Aplica el tema de la app y un fondo `Surface` para que una preview suelta no
 * aparezca sobre un fondo transparente. Se desactiva el color dinámico para
 * que las previews claro/oscuro sean siempre iguales, independientemente del
 * dispositivo o del emulador.
 *
 * @param content Contenido que se quiere previsualizar.
 */
@Composable
fun PreviewApp(content: @Composable () -> Unit) {
    CalculadoraAppTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}
