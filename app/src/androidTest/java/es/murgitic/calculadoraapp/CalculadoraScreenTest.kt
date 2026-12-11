package es.murgitic.calculadoraapp

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import es.murgitic.calculadoraapp.ui.screens.CalculadoraScreen
import es.murgitic.calculadoraapp.ui.theme.CalculadoraAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de interfaz de la calculadora con Compose.
 *
 * Pulsan las teclas reales localizadas por `testTag` y comprueban el texto del
 * display. Necesitan emulador o dispositivo y se ejecutan con
 * `./gradlew :app:connectedDebugAndroidTest`.
 */
@RunWith(AndroidJUnit4::class)
class CalculadoraScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private fun iniciar() {
        composeTestRule.setContent {
            CalculadoraAppTheme(dynamicColor = false) {
                CalculadoraScreen()
            }
        }
    }

    private fun pulsar(vararg teclas: String) {
        teclas.forEach { composeTestRule.onNodeWithTag("tecla_$it").performClick() }
    }

    private fun displayEsperado(texto: String) {
        composeTestRule.onNodeWithTag("display").assertTextEquals(texto)
    }

    @Test
    fun estadoInicialYSuma() {
        iniciar()
        displayEsperado("0")
        pulsar("1", "2", "+", "8", "=")
        displayEsperado("20")
    }

    @Test
    fun seisOperaciones() {
        iniciar()
        pulsar("7", "−", "3", "=")
        displayEsperado("4")
        pulsar("×", "3", "=")
        displayEsperado("12")
        pulsar("÷", "4", "=")
        displayEsperado("3")
        pulsar("//", "2", "=")
        displayEsperado("1")
        pulsar("+", "1", "=")
        displayEsperado("2")
        pulsar("%", "2", "=")
        displayEsperado("0")
    }

    @Test
    fun encadenadoYReemplazoDeOperador() {
        iniciar()
        pulsar("2", "+", "3", "×", "4", "=")
        displayEsperado("20")
        pulsar("C", "8", "+", "×", "2", "=")
        displayEsperado("16")
    }

    @Test
    fun divisionPorCeroYBorrar() {
        iniciar()
        pulsar("5", "÷", "0", "=")
        val mensaje = InstrumentationRegistry.getInstrumentation()
            .targetContext.getString(R.string.error_division_cero)
        composeTestRule.onNodeWithTag("display").assertTextEquals(mensaje)
        pulsar("C")
        displayEsperado("0")
        pulsar("0", ".", "1", "+", "0", ".", "2", "=")
        displayEsperado("0.3")
    }
}
