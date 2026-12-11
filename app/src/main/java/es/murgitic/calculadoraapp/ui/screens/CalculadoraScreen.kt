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

@Preview(showBackground = true, showSystemUi = true, name = "CalculadoraLight", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun CalculadoraLightPreview() {
    PreviewApp { CalculadoraScreen() }
}

@Preview(showBackground = true, showSystemUi = true, name = "CalculadoraDark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun CalculadoraDarkPreview() {
    PreviewApp { CalculadoraScreen() }
}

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
