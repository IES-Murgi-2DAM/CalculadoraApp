package es.murgitic.calculadoraapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import es.murgitic.calculadoraapp.ui.screens.CalculadoraScreen
import es.murgitic.calculadoraapp.ui.theme.CalculadoraAppTheme

/**
 * Actividad principal de la aplicación.
 *
 * Es el punto de entrada de Android. Su única responsabilidad es crear el
 * contenido con Compose y aplicarle el tema; toda la interfaz vive en
 * [CalculadoraScreen]. Mantener la actividad delgada facilita cambiar de
 * pantalla o de arquitectura sin tocar el arranque.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculadoraAppTheme {
                CalculadoraScreen()
            }
        }
    }
}

/**
 * Previsualización de la actividad completa.
 *
 * Reproduce lo que verá el usuario al abrir la app, sin necesidad de arrancar
 * el emulador.
 */
@Preview(showBackground = true, showSystemUi = true, name = "MainActivity")
@Composable
fun MainActivityPreview() {
    CalculadoraAppTheme {
        CalculadoraScreen()
    }
}
