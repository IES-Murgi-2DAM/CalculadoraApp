package es.murgitic.calculadoraapp.ui.screens

import java.math.BigDecimal
import java.math.MathContext

enum class Operacion(val simbolo: String) {
    SUMA("+"),
    RESTA("−"),
    MULTIPLICACION("×"),
    DIVISION("÷"),
    DIVISION_ENTERA("//"),
    RESTO("%")
}

enum class ErrorCalculadora {
    DIVISION_POR_CERO,
    RESULTADO_NO_REPRESENTABLE
}

data class CalculadoraEstado(
    val display: String = "0",
    val primerOperando: String? = null,
    val operacion: Operacion? = null,
    val nuevaEntrada: Boolean = false,
    val error: ErrorCalculadora? = null
)

fun introducirDigito(estado: CalculadoraEstado, digito: String): CalculadoraEstado {
    require(digito.length == 1 && digito[0] in '0'..'9')
    val actual = if (estado.nuevaEntrada || estado.error != null) "0" else estado.display
    if (actual.count { it.isDigit() } >= 15) return estado
    val display = if (actual == "0") digito else actual + digito
    return if (estado.error != null) {
        CalculadoraEstado(display = display)
    } else {
        estado.copy(display = display, nuevaEntrada = false)
    }
}

fun introducirDecimal(estado: CalculadoraEstado): CalculadoraEstado {
    if (estado.error != null) return CalculadoraEstado(display = "0.")
    if (estado.nuevaEntrada) return estado.copy(display = "0.", nuevaEntrada = false)
    if ('.' in estado.display || 'E' in estado.display) return estado
    return estado.copy(display = estado.display + ".")
}

fun seleccionarOperacion(estado: CalculadoraEstado, operacion: Operacion): CalculadoraEstado {
    if (estado.error != null) return estado
    val calculado = if (estado.operacion != null && !estado.nuevaEntrada) {
        calcularResultado(estado)
    } else {
        estado
    }
    if (calculado.error != null) return calculado
    return calculado.copy(
        primerOperando = calculado.display,
        operacion = operacion,
        nuevaEntrada = true
    )
}

fun calcularResultado(estado: CalculadoraEstado): CalculadoraEstado {
    val operacion = estado.operacion ?: return estado
    val primero = estado.primerOperando ?: return estado
    if (estado.nuevaEntrada || estado.error != null) return estado

    val a = BigDecimal(primero)
    val b = BigDecimal(estado.display)
    if (b.compareTo(BigDecimal.ZERO) == 0 &&
        operacion in setOf(Operacion.DIVISION, Operacion.DIVISION_ENTERA, Operacion.RESTO)
    ) {
        return CalculadoraEstado(error = ErrorCalculadora.DIVISION_POR_CERO)
    }

    return try {
        val precision = MathContext.DECIMAL64
        val resultado = when (operacion) {
            Operacion.SUMA -> a.add(b, precision)
            Operacion.RESTA -> a.subtract(b, precision)
            Operacion.MULTIPLICACION -> a.multiply(b, precision)
            Operacion.DIVISION -> a.divide(b, precision)
            Operacion.DIVISION_ENTERA -> a.divideToIntegralValue(b, precision)
            Operacion.RESTO -> a.remainder(b, precision)
        }.stripTrailingZeros()
        val texto = if (resultado.scale() in -15..15) resultado.toPlainString() else resultado.toString()
        CalculadoraEstado(display = texto, nuevaEntrada = true)
    } catch (excepcion: ArithmeticException) {
        CalculadoraEstado(error = ErrorCalculadora.RESULTADO_NO_REPRESENTABLE)
    }
}
