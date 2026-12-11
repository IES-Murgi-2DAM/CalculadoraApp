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

/**
 * Teclado completo de la calculadora.
 *
 * Solo emite eventos: no calcula ni guarda estado. La pantalla decide qué hacer
 * con cada pulsación. La distribución es de cuatro columnas; la primera fila
 * agrupa las acciones especiales (`C`, `//`, `%`, `÷`) y las tres siguientes
 * los dígitos con su operación a la derecha.
 *
 * @param onDigito Se llama con el dígito pulsado (`"0"`..`"9"`).
 * @param onDecimal Se llama al pulsar el punto decimal.
 * @param onOperacion Se llama con la operación pulsada.
 * @param onIgual Se llama al pulsar `=`.
 * @param onBorrar Se llama al pulsar `C`.
 * @param modifier Modificador de la columna que contiene el teclado.
 */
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

/**
 * Fila de tres dígitos seguida de su operación.
 *
 * Evita repetir cuatro veces el mismo bloque de botones y mantiene la simetría
 * del teclado: la operación siempre queda en la última columna.
 *
 * @param primero Primer dígito de la fila.
 * @param segundo Segundo dígito de la fila.
 * @param tercero Tercer dígito de la fila.
 * @param operacion Operación que se coloca a la derecha.
 * @param onDigito Evento para comunicar el dígito pulsado.
 * @param onOperacion Evento para comunicar la operación pulsada.
 */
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

/**
 * Previsualización del teclado en tema claro.
 */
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

/**
 * Previsualización del teclado en tema oscuro.
 */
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
