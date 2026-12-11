# AP205 · Calculadora

**Autor:** José A. González · **Rama:** `feature/AP205`

## Descripción

Calculadora de pantalla única con display y teclado completo. Permite sumar,
restar, multiplicar, dividir, hacer división entera y calcular el resto, además
de encadenar operaciones y trabajar con decimales. La app está hecha con Kotlin,
Jetpack Compose y Material 3, sin navegación ni listas de datos.

## Cómo ejecutar

1. Abre el proyecto en IntelliJ IDEA Ultimate y espera a que Gradle sincronice.
2. Comprueba que el SDK de Android está configurado en `local.properties`.
3. Selecciona un emulador o conecta un móvil y ejecuta la configuración
   `app`.
4. Prueba una operación completa: número, operador, segundo número e igual.

## Decisiones de diseño

- **Estado:** un `CalculadoraEstado` centralizado en `CalculadoraScreen` guarda
  el texto del display, el primer operando, la operación pendiente, una bandera
  de «nueva entrada» y un posible error. Los componentes hijos solo reciben
  datos y lambdas, por lo que no tienen estado propio.
- **Props mínimas:** `DisplayCalculadora` recibe únicamente los cuatro datos que
  pinta (`display`, `primerOperando`, `operacion` y `error`), no el estado
  completo. `TecladoCalculadora` solo recibe eventos. El contenedor conserva el
  estado y lo distribuye.
- **Eventos con nombre:** la pantalla define `onDigito`, `onDecimal`,
  `onOperacion`, `onIgual` y `onBorrar`. La vista recibe esas funciones, no
  lambdas con lógica. El cálculo sigue en funciones puras separadas, así que la
  UI solo presenta el estado y emite eventos.
- **Distribución:** cuadrícula de cuatro columnas, con los números a la
  izquierda y los operadores en la columna derecha. En la primera fila se sitúan
  borrar, división entera, resto y división. Es una distribución simétrica que
  aprovecha el ancho en vertical y mantiene los botones grandes.
- **Dos operadores seguidos:** el segundo sustituye al primero sin calcular
  nada, salvo que ya se haya escrito el segundo operando; en ese caso se calcula
  el resultado y se usa como primer operando de la nueva operación.
- **Igual sin operador:** no modifica el display.
- **Decimales:** se usa el punto como separador y se ignora un segundo punto.
  Los resultados se muestran sin ceros finales (`2.50` se ve como `2.5`) y, si
  son demasiado grandes o pequeños, se recurre a notación científica.
- **División por cero:** el display muestra «No se puede dividir entre cero» en
  color de error. La app no se cierra y el siguiente dígito inicia un cálculo
  nuevo.
- **Giro de pantalla y segundo plano:** cada dato del estado se guarda con un
  `rememberSaveable` simple (display, primer operando, operación, nueva entrada
  y error); al volver se reconstruye `CalculadoraEstado`. Así se conserva al
  girar, al cambiar de configuración y al volver desde segundo plano. En
  horizontal la pantalla pasa a dos columnas.
- **Colores y formas:** todos los colores, tipografías y formas proceden de
  `MaterialTheme`. Los números usan `surfaceContainerHighest`, los operadores
  `secondaryContainer` y las acciones `primary`.

## Estructura

```text
ui/
├── components/
│   ├── BotonCalculadora.kt
│   ├── DisplayCalculadora.kt
│   └── TecladoCalculadora.kt
├── preview/
│   └── PreviewApp.kt
├── screens/
│   ├── CalculadoraEstado.kt
│   └── CalculadoraScreen.kt
└── theme/
    ├── Color.kt
    ├── Dimens.kt
    ├── Theme.kt
    └── Type.kt
```

Las pruebas están en `app/src/test` (`CalculadoraEstadoTest`) y en
`app/src/androidTest` (`CalculadoraScreenTest` y `CalculadoraPersistenciaTest`).

La lógica de cálculo vive en `CalculadoraEstado.kt`, separada de la interfaz,
para poder probarla con pruebas unitarias de JVM. `PreviewApp` envuelve las
previews en el tema y en una `Surface`, y todas las previews duplican la versión
clara y oscura. También hay previews del display con error y de la pantalla con
una operación en curso.

## Documentación

El código está documentado con **KDoc**, el equivalente a Javadoc en Kotlin.
Cada clase, enum y función pública explica qué hace, qué recibe, qué devuelve y
los casos especiales; los comentarios están pensados para que sirvan de guía al
alumnado.

La documentación HTML se genera con **Dokka** (ya configurado en
`app/build.gradle.kts`):

```bash
./gradlew :app:dokkaGenerateHtml
```

El resultado queda en `app/build/dokka/html/index.html`. Ábrelo con el navegador
desde IntelliJ (clic derecho sobre el archivo → *Open In* → *Browser*) o visita
la URL que muestra Gradle al terminar.

En Dokka 2.x la tarea es `dokkaGenerateHtml`; la antigua `dokkaHtml` está
deshabilitada. La carpeta `build/` está ignorada por Git, así que regenerar la
documentación no ensucia el repositorio.

Si Gradle no arranca, comprueba en IntelliJ que el *Gradle JVM* es JDK 17:
*Settings* → *Build, Execution, Deployment* → *Build Tools* → *Gradle*.

## Pruebas realizadas

**Emulador:** Pixel 6a con API 35 (Android 15).

**Pruebas automatizadas:**

- `CalculadoraEstadoTest` (JVM, 4 casos): seis operaciones, encadenado,
  sustitución de operador, división por cero con recuperación, decimales,
  límite de dígitos e igual sin operador. Resultado: 4 de 4 correctas.
- `CalculadoraScreenTest` y `CalculadoraPersistenciaTest` (Compose, 7 casos):
  estado inicial, suma, seis operaciones, encadenado, dos operadores seguidos,
  división por cero, borrar, decimales y conservación del estado al recrear la
  actividad, incluida una operación pendiente y el inicio de un número nuevo
  tras un resultado. Resultado: 7 de 7 correctas.

| Comprobación | Resultado | Observaciones |
|---|---|---|
| Abrir la aplicación | Correcto | Arranca sin errores. |
| Mostrar el estado inicial | Correcto | El display muestra `0`. |
| Sumar 12 + 8 = 20 | Correcto | Comprobado con pulsaciones reales. |
| Restar, multiplicar, dividir | Correcto | Prueba automatizada. |
| División entera y resto | Correcto | Prueba automatizada. |
| Encadenar 2 + 3 × 4 | Correcto | Muestra 20. |
| Pulsar dos operadores seguidos | Correcto | El segundo sustituye al primero. |
| Pulsar igual sin operador | Correcto | No cambia el display. |
| Operar con decimales | Correcto | `0.1 + 0.2` muestra `0.3`. |
| Dividir entre cero | Correcto | Mensaje visible; `C` recupera la calculadora. |
| Borrar y volver a operar | Correcto | Vuelve a `0` y permite operar. |
| Girar la pantalla | Correcto | El resultado se conserva y la vista pasa a dos columnas. |
| Volver desde segundo plano | Correcto | El resultado se conserva. |
| Pulsaciones rápidas y repetidas | Pendiente | Comprobar manualmente. |

**Móvil real:** pendiente de indicar modelo y versión de Android.

| Comprobación | Resultado | Observaciones |
|---|---|---|
| Instalar y abrir la app | Pendiente | |
| Operación completa y encadenada | Pendiente | |
| División por cero | Pendiente | |
| Girar la pantalla | Pendiente | |

## Problemas encontrados

- Al principio el display y el teclado se quedaban pegados arriba en pantallas
  grandes. Se resolvió con una columna desplazable que ocupa como mínimo el alto
  disponible y reparte el espacio con `Arrangement.SpaceBetween`.
- La división con `Double` mostraba errores como `0.30000000000000004`. Se
  cambió el cálculo a `BigDecimal` con `MathContext.DECIMAL64` y se eliminaron
  los ceros finales.
- En horizontal el contenido no cabía y había que desplazarse. Se añadió una
  vista en dos columnas: display a la izquierda y teclado a la derecha. En
  vertical, si la pantalla es muy corta, la columna es desplazable.
- Las previews no coincidían entre claro y oscuro por el color dinámico. Se
  añadió el parámetro `dynamicColor = false` en `PreviewApp`.
- Se empezó guardando el estado con `listSaver`, pero se sustituyó por varios
  `rememberSaveable` simples para no depender de una API de guardado que no se
  había trabajado.
