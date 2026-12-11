package es.murgitic.calculadoraapp.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import es.murgitic.calculadoraapp.R
import es.murgitic.calculadoraapp.ui.preview.PreviewApp
import es.murgitic.calculadoraapp.ui.screens.Operacion
import es.murgitic.calculadoraapp.ui.theme.Dimens

@Composable
fun TecladoCalculadora(
    onDigito: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperacion: (Operacion) -> Unit,
    onIgual: () -> Unit,
    onBorrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.espacioPequeno)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.espacioPequeno)) {
            BotonCalculadora(stringResource(R.string.borrar), TipoBoton.ACCION, onBorrar, Modifier.weight(1f))
            BotonCalculadora("//", TipoBoton.OPERACION, { onOperacion(Operacion.DIVISION_ENTERA) }, Modifier.weight(1f))
            BotonCalculadora("%", TipoBoton.OPERACION, { onOperacion(Operacion.RESTO) }, Modifier.weight(1f))
            BotonCalculadora("÷", TipoBoton.OPERACION, { onOperacion(Operacion.DIVISION) }, Modifier.weight(1f))
        }
        FilaNumeros("7", "8", "9", Operacion.MULTIPLICACION, onDigito, onOperacion)
        FilaNumeros("4", "5", "6", Operacion.RESTA, onDigito, onOperacion)
        FilaNumeros("1", "2", "3", Operacion.SUMA, onDigito, onOperacion)
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.espacioPequeno)) {
            BotonCalculadora("0", TipoBoton.NUMERO, { onDigito("0") }, Modifier.weight(1f))
            BotonCalculadora(".", TipoBoton.NUMERO, onDecimal, Modifier.weight(1f))
            BotonCalculadora("=", TipoBoton.ACCION, onIgual, Modifier.weight(2f))
        }
    }
}

@Composable
private fun FilaNumeros(
    primero: String,
    segundo: String,
    tercero: String,
    operacion: Operacion,
    onDigito: (String) -> Unit,
    onOperacion: (Operacion) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.espacioPequeno)) {
        BotonCalculadora(primero, TipoBoton.NUMERO, { onDigito(primero) }, Modifier.weight(1f))
        BotonCalculadora(segundo, TipoBoton.NUMERO, { onDigito(segundo) }, Modifier.weight(1f))
        BotonCalculadora(tercero, TipoBoton.NUMERO, { onDigito(tercero) }, Modifier.weight(1f))
        BotonCalculadora(operacion.simbolo, TipoBoton.OPERACION, { onOperacion(operacion) }, Modifier.weight(1f))
    }
}

@Preview(showBackground = true, name = "TecladoLight", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun TecladoLightPreview() {
    PreviewApp {
        TecladoCalculadora(
            onDigito = {},
            onDecimal = {},
            onOperacion = {},
            onIgual = {},
            onBorrar = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true, name = "TecladoDark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun TecladoDarkPreview() {
    PreviewApp {
        TecladoCalculadora(
            onDigito = {},
            onDecimal = {},
            onOperacion = {},
            onIgual = {},
            onBorrar = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}
