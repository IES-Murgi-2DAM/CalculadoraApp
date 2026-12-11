package es.murgitic.calculadoraapp.ui.screens

import java.math.BigDecimal
import java.math.MathContext

/**
 * Operaciones aritméticas que entiende la calculadora.
 *
 * Cada valor guarda el símbolo que se muestra en el teclado y en el display.
 * Así la interfaz no repite cadenas y la operación y su representación quedan
 * juntas.
 *
 * @property simbolo Texto visible para el usuario (`+`, `−`, `×`...).
 */
enum class Operacion(val simbolo: String) {
    /** Suma de dos números. */
    SUMA("+"),

    /** Resta: al primer número se le quita el segundo. */
    RESTA("−"),

    /** Multiplicación de dos números. */
    MULTIPLICACION("×"),

    /** División decimal. */
    DIVISION("÷"),

    /** División entera: descarta la parte decimal del cociente. */
    DIVISION_ENTERA("//"),

    /** Resto de la división entera. */
    RESTO("%")
}

/**
 * Errores que puede representar el estado de la calculadora.
 *
 * Se usa un enum, no un `String`, para que la lógica y la interfaz compartan un
 * conjunto cerrado de casos. Así el `when` que decide qué mostrar puede ser
 * exhaustivo y el compilador avisa si se añade un error nuevo.
 */
enum class ErrorCalculadora {
    /** Se intentó dividir entre cero. */
    DIVISION_POR_CERO,

    /** El resultado es demasiado grande o pequeño para mostrarlo. */
    RESULTADO_NO_REPRESENTABLE
}

/**
 * Instantánea inmutable del estado de la calculadora.
 *
 * No es una entidad de datos como un producto: es el conjunto de valores que la
 * pantalla necesita para dibujarse y que las transiciones necesitan para
 * calcular. Se modela como `data class` porque el estado se trata como un
 * valor: cada transición devuelve una copia nueva y nunca modifica la anterior.
 *
 * Esa inmutabilidad encaja con Compose (un cambio de estado es un objeto nuevo
 * y la recomposición se dispara sola), facilita las pruebas (se compara un
 * estado esperado con el obtenido) y prepara el salto a MVVM: en un ViewModel
 * esta clase sería el `UiState` que se expone a la pantalla.
 *
 * Los campos se pueden separar en dos grupos:
 * - **Visibles:** [display] y [error] son los que se pintan.
 * - **Internos de cálculo:** [primerOperando], [operacion] y [nuevaEntrada]
 *   permiten encadenar operaciones y decidir si el siguiente dígito empieza un
 *   número nuevo.
 *
 * @property display Texto principal del display. Empieza en `"0"`.
 * @property primerOperando Primer número de la operación pendiente, o `null`
 *   si todavía no se ha elegido ninguna operación.
 * @property operacion Operación pendiente, o `null` si no hay ninguna.
 * @property nuevaEntrada `true` cuando el siguiente dígito debe empezar un
 *   número nuevo. Ocurre tras elegir un operador o pulsar `=`.
 * @property error Error que debe mostrarse en lugar del resultado, o `null`.
 */
data class CalculadoraEstado(
    val display: String = "0",
    val primerOperando: String? = null,
    val operacion: Operacion? = null,
    val nuevaEntrada: Boolean = false,
    val error: ErrorCalculadora? = null
)

/**
 * Incorpora un dígito al número que se está escribiendo.
 *
 * Casos que resuelve:
 * - Si hay un error, el dígito empieza un cálculo nuevo.
 * - Si `nuevaEntrada` es `true`, reemplaza el display en lugar de añadirse.
 * - El `"0"` inicial se sustituye por el primer dígito, no se concatena.
 * - Se limita la entrada a 15 dígitos para que el texto no crezca sin control.
 *
 * Es una función pura: recibe un estado y devuelve otro; no muta nada. Eso
 * permite probarla sin Compose y reutilizarla desde un futuro ViewModel.
 *
 * @param estado Estado actual de la calculadora.
 * @param digito Carácter entre `'0'` y `'9'`.
 * @return Nuevo estado con el dígito incorporado.
 * @throws IllegalArgumentException Si [digito] no es exactamente un dígito.
 */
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

/**
 * Añade el separador decimal al número actual.
 *
 * Solo se permite un punto por número. Si se acaba de calcular un resultado o
 * se está esperando un operando nuevo, empieza en `"0."`; si el display ya
 * contiene un punto o está en notación científica (`E`), no cambia nada.
 *
 * @param estado Estado actual.
 * @return Nuevo estado con el separador decimal, o el mismo si no procede.
 */
fun introducirDecimal(estado: CalculadoraEstado): CalculadoraEstado {
    if (estado.error != null) return CalculadoraEstado(display = "0.")
    if (estado.nuevaEntrada) return estado.copy(display = "0.", nuevaEntrada = false)
    if ('.' in estado.display || 'E' in estado.display) return estado
    return estado.copy(display = estado.display + ".")
}

/**
 * Selecciona la operación que se aplicará al primer operando.
 *
 * Si ya había una operación pendiente y se estaba escribiendo el segundo
 * operando, primero calcula el resultado anterior y lo usa como primer
 * operando. Si se pulsa otro operador justo después de uno, el nuevo sustituye
 * al anterior sin calcular nada. Así se pueden encadenar operaciones sin pulsar
 * `=` entre medias.
 *
 * @param estado Estado actual.
 * @param operacion Operación elegida por el usuario.
 * @return Nuevo estado con la operación pendiente y `nuevaEntrada = true`.
 */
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

/**
 * Calcula el resultado de la operación pendiente.
 *
 * Usa [BigDecimal] en lugar de `Double` para evitar errores de coma flotante
 * como `0.1 + 0.2 = 0.30000000000000004`. El resultado se muestra sin ceros
 * finales; si es demasiado grande o pequeño se recurre a notación científica.
 *
 * Casos especiales:
 * - Sin operación o sin primer operando: devuelve el mismo estado.
 * - Si se está esperando un número nuevo o hay un error: no calcula.
 * - División, división entera o resto entre cero: devuelve un estado con
 *   [ErrorCalculadora.DIVISION_POR_CERO].
 * - Resultado no representable: devuelve
 *   [ErrorCalculadora.RESULTADO_NO_REPRESENTABLE].
 *
 * @param estado Estado actual.
 * @return Estado con el resultado y `nuevaEntrada = true`, o con el error
 *   correspondiente.
 */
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
