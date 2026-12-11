package es.murgitic.calculadoraapp.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import es.murgitic.calculadoraapp.R
import es.murgitic.calculadoraapp.ui.components.DisplayCalculadora
import es.murgitic.calculadoraapp.ui.components.TecladoCalculadora
import es.murgitic.calculadoraapp.ui.preview.PreviewApp
import es.murgitic.calculadoraapp.ui.theme.Dimens

/**
 * Pantalla única de la calculadora.
 *
 * Esta función es el **contenedor con estado** (stateful): guarda el estado,
 * lo actualiza cuando el usuario pulsa una tecla y pasa a la interfaz solo los
 * datos y los eventos que necesita. Los componentes hijos no guardan nada.
 *
 * El estado se reparte en cinco valores simples guardados con
 * [rememberSaveable]. Se evita un único objeto serializado para no introducir
 * APIs que aún no se han explicado en clase: cada valor tiene su propia clave y
 * se reconstruye el [CalculadoraEstado] al inicio de cada recomposición. Con
 * eso, la calculadora sobrevive a un giro de pantalla o a pasar la app a
 * segundo plano.
 *
 * La lógica de cálculo no vive aquí: vive en las funciones puras de
 * `CalculadoraEstado.kt`. Aquí solo se conectan los eventos con esas funciones
 * mediante `guardarEstado()`. Esa separación es la que después permite mover el
 * estado a un ViewModel sin reescribir la interfaz.
 */
@Composable
fun CalculadoraScreen() {
    var display by rememberSaveable { mutableStateOf("0") }
    var primerOperando by rememberSaveable { mutableStateOf("") }
    var operacion by rememberSaveable { mutableStateOf("") }
    var nuevaEntrada by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf("") }

    fun guardarEstado(nuevo: CalculadoraEstado) {
        display = nuevo.display
        primerOperando = nuevo.primerOperando ?: ""
        operacion = nuevo.operacion?.name ?: ""
        nuevaEntrada = nuevo.nuevaEntrada
        error = nuevo.error?.name ?: ""
    }

    val estado = CalculadoraEstado(
        display = display,
        primerOperando = if (primerOperando == "") null else primerOperando,
        operacion = if (operacion == "") null else Operacion.valueOf(operacion),
        nuevaEntrada = nuevaEntrada,
        error = if (error == "") null else ErrorCalculadora.valueOf(error)
    )

    fun onDigito(digito: String) {
        guardarEstado(introducirDigito(estado, digito))
    }

    fun onDecimal() {
        guardarEstado(introducirDecimal(estado))
    }

    fun onOperacion(nuevaOperacion: Operacion) {
        guardarEstado(seleccionarOperacion(estado, nuevaOperacion))
    }

    fun onIgual() {
        guardarEstado(calcularResultado(estado))
    }

    fun onBorrar() {
        guardarEstado(CalculadoraEstado())
    }

    CalculadoraContenido(
        estado = estado,
        onDigito = ::onDigito,
        onDecimal = ::onDecimal,
        onOperacion = ::onOperacion,
        onIgual = ::onIgual,
        onBorrar = ::onBorrar
    )
}

/**
 * Parte visual de la calculadora, sin estado propio.
 *
 * Recibe una instantánea de [CalculadoraEstado] y cinco eventos. Al no depender
 * de `rememberSaveable` ni de la actividad, se puede previsualizar con
 * cualquier estado y probar con pocas líneas.
 *
 * El diseño se adapta a la orientación:
 * - **Vertical:** display arriba y teclado debajo, con scroll para que el
 *   teclado nunca quede cortado en pantallas pequeñas.
 * - **Horizontal:** display y teclado en dos columnas para aprovechar el ancho.
 *
 * @param estado Estado que se debe pintar.
 * @param onDigito Se llama con el dígito pulsado.
 * @param onDecimal Se llama al pulsar el separador decimal.
 * @param onOperacion Se llama con la operación elegida.
 * @param onIgual Se llama al pulsar `=`.
 * @param onBorrar Se llama al pulsar `C`.
 */
@Composable
private fun CalculadoraContenido(
    estado: CalculadoraEstado,
    onDigito: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperacion: (Operacion) -> Unit,
    onIgual: () -> Unit,
    onBorrar: () -> Unit
) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (maxWidth > maxHeight) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(Dimens.espacioMediano)
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(Dimens.espacioMediano))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.espacioGrande),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DisplayCalculadora(
                            display = estado.display,
                            primerOperando = estado.primerOperando,
                            operacion = estado.operacion,
                            error = estado.error,
                            modifier = Modifier.weight(1f)
                        )
                        TecladoCalculadora(
                            onDigito = onDigito,
                            onDecimal = onDecimal,
                            onOperacion = onOperacion,
                            onIgual = onIgual,
                            onBorrar = onBorrar,
                            modifier = Modifier.weight(1.1f)
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .padding(Dimens.espacioMediano),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(Dimens.espacioMediano)) {
                        DisplayCalculadora(
                            display = estado.display,
                            primerOperando = estado.primerOperando,
                            operacion = estado.operacion,
                            error = estado.error
                        )
                        TecladoCalculadora(
                            onDigito = onDigito,
                            onDecimal = onDecimal,
                            onOperacion = onOperacion,
                            onIgual = onIgual,
                            onBorrar = onBorrar,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

/**
 * Previsualización a pantalla completa en tema claro.
 *
 * Usa la pantalla real, no una copia, para que la preview muestre exactamente
 * lo que se ejecuta en el dispositivo.
 */
@Preview(showBackground = true, showSystemUi = true, name = "CalculadoraLight", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun CalculadoraLightPreview() {
    PreviewApp { CalculadoraScreen() }
}

/**
 * Previsualización a pantalla completa en tema oscuro.
 *
 * Permite comprobar que los colores del tema se leen bien sin cambiar la
 * configuración del dispositivo.
 */
@Preview(showBackground = true, showSystemUi = true, name = "CalculadoraDark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun CalculadoraDarkPreview() {
    PreviewApp { CalculadoraScreen() }
}

/**
 * Previsualización del diseño horizontal en tema claro.
 *
 * Fuerza un ancho mayor que el alto para activar la bifurcación de
 * [CalculadoraContenido] sin girar el emulador.
 */
@Preview(
    showBackground = true,
    name = "CalculadoraHorizontalLight",
    widthDp = 800,
    heightDp = 400,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
fun CalculadoraHorizontalLightPreview() {
    PreviewApp {
        CalculadoraContenido(
            estado = CalculadoraEstado(display = "20"),
            onDigito = {}, onDecimal = {}, onOperacion = {}, onIgual = {}, onBorrar = {}
        )
    }
}

/**
 * Previsualización del diseño horizontal en tema oscuro.
 */
@Preview(
    showBackground = true,
    name = "CalculadoraHorizontalDark",
    widthDp = 800,
    heightDp = 400,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun CalculadoraHorizontalDarkPreview() {
    PreviewApp {
        CalculadoraContenido(
            estado = CalculadoraEstado(display = "20"),
            onDigito = {}, onDecimal = {}, onOperacion = {}, onIgual = {}, onBorrar = {}
        )
    }
}

/**
 * Previsualización con una operación pendiente.
 *
 * Comprueba el caso en el que el display muestra la expresión (`12 +`) y el
 * segundo operando (`3.5`), que es más fácil de romper que el estado inicial.
 */
@Preview(showBackground = true, name = "CalculadoraConOperacion", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun CalculadoraOperacionPreview() {
    PreviewApp {
        CalculadoraContenido(
            estado = CalculadoraEstado(display = "3.5", primerOperando = "12", operacion = Operacion.SUMA),
            onDigito = {}, onDecimal = {}, onOperacion = {}, onIgual = {}, onBorrar = {}
        )
    }
}
