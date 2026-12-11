package es.murgitic.calculadoraapp

import es.murgitic.calculadoraapp.ui.screens.CalculadoraEstado
import es.murgitic.calculadoraapp.ui.screens.ErrorCalculadora
import es.murgitic.calculadoraapp.ui.screens.Operacion
import es.murgitic.calculadoraapp.ui.screens.calcularResultado
import es.murgitic.calculadoraapp.ui.screens.introducirDecimal
import es.murgitic.calculadoraapp.ui.screens.introducirDigito
import es.murgitic.calculadoraapp.ui.screens.seleccionarOperacion
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pruebas unitarias de la lógica de la calculadora.
 *
 * No necesitan emulador ni Compose: trabajan directamente con
 * [CalculadoraEstado] y las funciones puras. Son la forma más rápida de
 * comprobar los casos límite (división entre cero, decimales, encadenado,
 * límite de dígitos) antes de probar la interfaz.
 *
 * Se ejecutan con `./gradlew :app:testDebugUnitTest`.
 */
class CalculadoraEstadoTest {
    /**
     * Escribe un número carácter a carácter, como haría el usuario.
     *
     * @param estado Estado de partida.
     * @param texto Número que se quiere introducir; puede contener un punto.
     * @return Estado resultante tras introducir todos los caracteres.
     */
    private fun numero(estado: CalculadoraEstado, texto: String): CalculadoraEstado =
        texto.fold(estado) { actual, caracter ->
            if (caracter == '.') introducirDecimal(actual) else introducirDigito(actual, caracter.toString())
        }

    private fun operar(a: String, operacion: Operacion, b: String): CalculadoraEstado {
        val primero = numero(CalculadoraEstado(), a)
        return calcularResultado(numero(seleccionarOperacion(primero, operacion), b))
    }

    @Test
    fun seisOperaciones() {
        assertEquals("10", operar("7", Operacion.SUMA, "3").display)
        assertEquals("4", operar("7", Operacion.RESTA, "3").display)
        assertEquals("21", operar("7", Operacion.MULTIPLICACION, "3").display)
        assertEquals("2.5", operar("5", Operacion.DIVISION, "2").display)
        assertEquals("2", operar("7", Operacion.DIVISION_ENTERA, "3").display)
        assertEquals("1", operar("7", Operacion.RESTO, "3").display)
    }

    @Test
    fun encadenarYReemplazarOperador() {
        var estado = numero(CalculadoraEstado(), "8")
        estado = seleccionarOperacion(estado, Operacion.SUMA)
        estado = seleccionarOperacion(estado, Operacion.MULTIPLICACION)
        estado = numero(estado, "2")
        estado = seleccionarOperacion(estado, Operacion.RESTA)
        estado = numero(estado, "3")
        assertEquals("13", calcularResultado(estado).display)
    }

    @Test
    fun ceroYRecuperacion() {
        for (operacion in listOf(Operacion.DIVISION, Operacion.DIVISION_ENTERA, Operacion.RESTO)) {
            val error = operar("5", operacion, "0")
            assertEquals(ErrorCalculadora.DIVISION_POR_CERO, error.error)
            assertEquals(CalculadoraEstado(display = "7"), introducirDigito(error, "7"))
        }
    }

    @Test
    fun decimalesIgualYLimiteDeEntrada() {
        assertEquals("0.3", operar("0.1", Operacion.SUMA, "0.2").display)
        val inicial = CalculadoraEstado()
        assertEquals(inicial, calcularResultado(inicial))
        assertEquals("0.1", numero(inicial, "0..1").display)
        assertEquals("123456789012345", numero(inicial, "1234567890123456").display)
        val resultado = operar("1", Operacion.SUMA, "2")
        assertEquals("0.", introducirDecimal(resultado).display)
        assertEquals("4", introducirDigito(resultado, "4").display)
    }
}
