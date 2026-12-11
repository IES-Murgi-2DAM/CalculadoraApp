package es.murgitic.calculadoraapp

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de conservación del estado al recrear la actividad.
 *
 * `recreate()` simula un giro de pantalla o un cambio de configuración: la
 * actividad se destruye y se vuelve a crear. Si el estado no estuviera en
 * `rememberSaveable`, el display volvería a `"0"`.
 */
@RunWith(AndroidJUnit4::class)
class CalculadoraPersistenciaTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private fun pulsar(vararg teclas: String) {
        teclas.forEach { composeTestRule.onNodeWithTag("tecla_$it").performClick() }
    }

    @Test
    fun elEstadoSobreviveAlGiro() {
        pulsar("1", "2", "+", "8", "=")
        composeTestRule.onNodeWithTag("display").assertTextEquals("20")

        composeTestRule.activityRule.scenario.recreate()

        composeTestRule.onNodeWithTag("display").assertTextEquals("20")
        pulsar("×", "2", "=")
        composeTestRule.onNodeWithTag("display").assertTextEquals("40")
    }

    @Test
    fun laOperacionPendienteSobreviveAlGiro() {
        pulsar("1", "2", "+", "8")
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.onNodeWithTag("display").assertTextEquals("8")
        pulsar("=")
        composeTestRule.onNodeWithTag("display").assertTextEquals("20")
    }

    @Test
    fun trasUnResultadoElSiguienteDigitoEmpiezaDeNuevo() {
        pulsar("1", "2", "+", "8", "=")
        composeTestRule.activityRule.scenario.recreate()
        pulsar("4")
        composeTestRule.onNodeWithTag("display").assertTextEquals("4")
    }
}
