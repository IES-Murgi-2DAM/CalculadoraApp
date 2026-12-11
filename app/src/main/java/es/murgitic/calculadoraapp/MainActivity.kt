package es.murgitic.calculadoraapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import es.murgitic.calculadoraapp.ui.screens.CalculadoraScreen
import es.murgitic.calculadoraapp.ui.theme.CalculadoraAppTheme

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

@Preview(showBackground = true, showSystemUi = true, name = "MainActivity")
@Composable
fun MainActivityPreview() {
    CalculadoraAppTheme {
        CalculadoraScreen()
    }
}
