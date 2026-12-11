package es.murgitic.calculadoraapp.ui.preview

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import es.murgitic.calculadoraapp.ui.theme.CalculadoraAppTheme

@Composable
fun PreviewApp(content: @Composable () -> Unit) {
    CalculadoraAppTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}
