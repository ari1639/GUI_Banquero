# Documentación – Simulador del Algoritmo del Banquero (Java Swing)

Guía para entender, mantener y modificar el proyecto. (Version 27 de java).


## 1. ¿Qué hace el programa?

Simula el **algoritmo del banquero** (evitación de deadlocks, Silberschatz cap. 8.6.3). El usuario:

1. Indica cuántos procesos (1–10) y cuántos tipos de recurso (2–7) tendrá el sistema.
2. Llena tres estructuras: **recursos totales del sistema**, **matriz de asignación actual** (Allocation) y **matriz de máximos** (Max).
3. Pulsa **Solicitar Recursos** para indicar qué proceso pide qué vector de recursos.
4. Pulsa **Ejecutar** y el programa decide si conceder la solicitud (estado seguro), rechazarla (estado inseguro), hacerla esperar (no hay recursos) o marcarla como error (pide más de lo que declaró necesitar). El resultado aparece en el campo **Estado**.

## 2. Arquitectura y archivos

Modelo - Vista - Controlador:

| Archivo | Paquete | Rol | Qué contiene |
| --- | --- | --- | --- |
| `start_menu.java` | `UI` | Vista | Ventana inicial: pide nº de procesos y de recursos |
| `main_gui.java` | `UI` | Vista | Ventana principal con las matrices, botones y estado |
| `solicitud_recursos_frame.java` | `UI` | Vista | Ventana secundaria para armar la solicitud |
| `PanelRound.java` | `Assets` | Componente | `JPanel` con esquinas redondeadas configurables |
| `model.java` | `Modelo` | Modelo | Lógica del banquero (seguridad y solicitud) |
| `controlador.java` | `controlador` | Controlador | **No incluido.** Une vista y modelo |


## 3. Flujo de uso (de principio a fin)

1. `start_menu.main()` abre `start_menu`.
2. El usuario escribe procesos (`cp`) y recursos (`cr`) y pulsa **Validar**.
3. Se crea `main_gui(this)`, que lee esos números con `getCP()` y `getRP()`, oculta todas las celdas y muestra solo las `m × n` necesarias (`matrixInit`). Luego crea el `controlador`.
4. El usuario llena: vector de recursos (`vmrd*`), asignación (`ap**`) y máximos (`mp**`).
5. **Solicitar Recursos** abre `solicitud_recursos_frame`: se escribe el índice del proceso y el vector pedido. Al pulsar **Solicitar**, ese frame guarda en `main_gui` el proceso (`setPk`) y los campos de la solicitud (`setMSR`).
6. **Ejecutar** llama `con.init()`: el controlador lee los datos, crea/usa el `model` y ejecuta `model.init()`, que valida la solicitud y escribe el resultado en `status`.
7. **Reiniciar** limpia las celdas y crea un `controlador` nuevo.

## 4. Estructura de la interfaz

### 4.1 `start_menu` (ventana de Ingreso de dimensiones)

```
JFrame start_menu
└─ start_menu_bg (JPanel, fondo celeste 204,255,255) – GroupLayout
   ├─ cp_title  (JLabel) "Cantidad de procesos"
   ├─ cp        (JTextField)  ← nº de procesos
   ├─ jLabel2   (JLabel) "min-max : 1-10"
   ├─ jLabel1   (JLabel) "Cantidad de Recursos"
   ├─ cr        (JTextField)  ← nº de recursos
   ├─ jLabel3   (JLabel) "min-max: 2-7"
   └─ validate_button (JButton) "Validar"
```

### 4.2 `main_gui` (ventana principal)


```
main_gui_bg (JPanel)
├─ Fila de botones:  exec_button "Ejectuar" | s_button "Solicitar Recursos" | r_button "Reiniciar"
├─ Títulos de matrices (PanelRound blancos):
│    matrix_title_proces_bg   → jLabel1 "Matriz de asignacion de recursos"
│    matrix_title_resources_bg → jLabel2 "Matriz de recursos maximos por proceso"
├─ matrix_resources_allocate_bg   (PanelRound 550×450)  → matriz de ASIGNACIÓN
│     cabecera de columnas: ar0…ar6 ("R0"…"R6")
│     cabecera de filas:    ap0…ap9 ("P0"…"P9")
│     celdas:               ap00…ap96
├─ matrix_resources_allocate_bg1  (PanelRound 550×450)  → matriz de MÁXIMOS
│     cabecera de columnas: mr0…mr6
│     cabecera de filas:    mp0…mp9
│     celdas:               mp00…mp96
├─ bg_vector_resources (PanelRound, AbsoluteLayout) → RECURSOS DEL SISTEMA
│     bg_vector_resources_title "Recursos del sistema"
│     vmr0…vmr6   (rótulos "R0"…"R6", no editables, y=55)
│     vmrd0…vmrd6 (datos: total de cada recurso, y=105)
└─ bg_status (PanelRound)
      title_status "Estado:"
      status (JTextField no editable) ← mensaje del resultado
```


### 4.3 Convención de nombres usados en el proyecto


| Campo(s) | Significado |
| --- | --- |
| `vmrd0 … vmrd6` | **Vector de recursos del sistema**: cuántas instancias de cada recurso tiene el sistema de fábrica. Son datos de entrada que **nunca cambian** durante la simulación. Se agrupan en el arreglo `vectorR` |
| `vmr0 … vmr6` | Rótulos "R0"…"R6" que van encima de `vmrd*` (no editables) |
| `apij` (dos dígitos) | Elemento *(i, j)* de la matriz `matrixAP`: **cantidad asignada del recurso j al proceso i**. Ej.: `ap23` = lo que el proceso 2 tiene del recurso 3 |
| `mpij` (dos dígitos) | Elemento *(i, j)* de la matriz `matrixMP`: **cantidad máxima del recurso j** que el proceso i puede llegar a tener. Ej.: `mp51` |
| `ap0 … ap9` y `mp0 … mp9` (un dígito) | Rótulos de fila "P0"…"P9" en cada matriz |
| `ar0 … ar6` y `mr0 … mr6` | Rótulos de columna "R0"…"R6" en la matriz de asignación y en la de máximos |
| `status` | Campo de texto (no editable) con el mensaje del resultado |


### Glosario cruzado: el mismo dato en cada capa

Un mismo concepto cambia de nombre y de forma según la capa. La **Vista** guarda objetos `JTextField` (lo que el usuario escribe); el **Controlador** los convierte en números `int`; el **Modelo** trabaja con esos números.

| Concepto | Vista (`main_gui`) | Controlador | Modelo (`model`) |
| --- | --- | --- | --- |
| Nº de procesos | `m` | `getProcess()` | `m` |
| Nº de recursos | `n` | `getResources()` | `n` |
| Recursos del sistema (total por recurso) | `vectorR` (`vmrd0…`), `JTextField[]` | `rsystem` (`getRsystem()`), `int[]` | `resources` |
| Asignación actual | `matrixAP` (`apij`), `JTextField[][]` | `mpallocated` (`getMpallocated()`), `int[][]` | `allocation` |
| Máximos por proceso | `matrixMP` (`mpij`), `JTextField[][]` | `mrmax` (`getMrmax()`), `int[][]` | `max` |
| Recursos solicitados | `vSR` (a veces escrito `sr`), `JTextField[]` | `mre` (`getMre()`), `int[]` | `request` |
| Proceso solicitante | `pk` (proceso *k*) | `getPk()` | `pk` |
| Lo que aún necesita cada proceso | — | — | `need` = `max` − `allocation` |
| Recursos disponibles | — | — | `available` |
| Resultado | `status` (texto) | `setStatus(String)` | `s` (interruptor numérico) |

### 4.4 `solicitud_recursos_frame` (ventana "Solicitar Recursos")

```
JFrame solicitud_recursos_frame
└─ sr_bg (JPanel, fondo 204,255,255) – GroupLayout
   ├─ title_p   (JLabel) "Proceso"
   ├─ ap0       (JTextField EDITABLE) ← índice del proceso que pide (p. ej. 0, 1…)
   ├─ title_p1  (JLabel) "Recursos"
   ├─ matrix_resources_allocate_bg (PanelRound, alto 109)
   │     ar0…ar6    rótulos "R0"…"R6"
   │     ap00…ap06  ← vector de solicitud (una celda por recurso)
   └─ jButton1 (JButton) "Solicitar"
```

obs: aquí `ap0` y `ap00…ap06` **no** significan lo mismo que en `main_gui`; son campos de otra clase con nombres reutilizados (copia y pega). `ap0` es el índice del proceso y `ap00…ap06` son las cantidades solicitadas.

### 4.5 `PanelRound`

Clase externa utilizada con fines decorativos para la interfaz.

## 5. Referencia de clases: variables y métodos

### 5.1 `start_menu`

| Miembro | Tipo | Qué hace |
| --- | --- | --- |
| `logger` | `Logger` | Registro de errores (se usa al fijar el look and feel Nimbus) |
| `cp` | `JTextField` | Entrada del número de procesos |
| `cr` | `JTextField` | Entrada del número de recursos |
| `validate_button` | `JButton` | Abre la ventana principal |
| `start_menu()` | constructor | Inicia componentes y centra la ventana |
| `getCP()` | `int` | `Integer.parseInt(cp.getText())` – nº de procesos |
| `getRP()` | `int` | `Integer.parseInt(cr.getText())` – nº de recursos |
| `validate_buttonMouseClicked` | evento | Crea `main_gui`, lo muestra y oculta `start_menu` |
| `validate_buttonActionPerformed` | evento | Vacío (sin uso) |
| `main(String[])` | estático | Aplica Nimbus y muestra `start_menu`. **Es el punto de entrada del programa** |

### 5.2 `main_gui`

**Atributos propios (fuera del código generado):**

| Atributo | Tipo | Qué guarda |
| --- | --- | --- |
| `matrixAP` | `JTextField[10][7]` | Matriz de asignación en forma de campos de texto: `matrixAP[i][j]` = `apij` = cantidad asignada del recurso j al proceso i |
| `matrixMP` | `JTextField[10][7]` | Matriz de máximos en forma de campos de texto: `matrixMP[i][j]` = `mpij` = cantidad máxima del recurso j que puede tener el proceso i |
| `vectorR` | `JTextField[7]` | Vector de recursos del sistema (`vmrd0…vmrd6`): total de cada recurso, fijo de fábrica |
| `vSR` (en otros lugares `sr`) | `JTextField[]` | Vector de recursos solicitados. Lo asigna `solicitud_recursos_frame` con `setMSR(...)` |
| `pk` | `int` | Proceso *k*: el proceso que hace la solicitud |
| `m` | `int` | Cantidad de procesos |
| `n` | `int` | Cantidad de tipos de recurso |
| `con` | `controlador` | Controlador asociado (convierte los `JTextField` en números y ejecuta el modelo) |
| `v1` | `start_menu` | Ventana anterior; de ahí salen `m` y `n` |

**Métodos:**

| Método | Qué hace |
| --- | --- |
| `main_gui(start_menu ant)` | Lee `m` y `n`; construye arreglos; oculta las 10×7 celdas y el vector; llama `matrixInit(m,n)` para mostrar solo `m×n`; crea el `controlador` |
| `getPk()` / `setPk(int)` | Proceso solicitante |
| `getMSR()` / `setMSR(JTextField[])` | Campos de la solicitud |
| `setM(int)` / `setN(int)` | Cambian dimensiones (no reconstruyen la UI) |
| `setS(String)` | Escribe el texto en el campo `status` |
| `excep()` | Muestra un `JOptionPane` de advertencia "Revisa los datos ingresados…" |
| `getVectorR()` | Arma y devuelve el arreglo `vectorR` |
| `getMatrixAP()` / `getMatrixMP()` | Arman y devuelven las matrices de campos 10×7 |
| `actualizarMatrizAsignacion(int[][] allocation, int filas, int cols)` | Pinta en `matrixAP` los valores actuales de asignación (se llama tras conceder una solicitud) |
| `matrixInit(int m, int n)` | Hace visibles solo las celdas `m×n` y los `n` datos del vector |
| `exec_buttonMouseClicked` | Ejecuta `con.init()` |
| `s_buttonMouseClicked` | Abre `solicitud_recursos_frame(this, m, n)` |
| `r_buttonMouseClicked` | Borra textos de ambas matrices y del vector, y crea un `controlador` nuevo |
| `main(String[])` | El `invokeLater` está **comentado**: esta clase no se ejecuta directamente |

### 5.3 `solicitud_recursos_frame`

| Miembro | Tipo | Qué hace |
| --- | --- | --- |
| `v` | `main_gui` | Ventana principal a la que reporta |
| `m`, `n` | `int` | Nº de procesos y recursos |
| `mr` | `JTextField[]` | Alias de `mrequest()` (los 7 campos del vector) |
| constructor |  | Muestra solo los primeros `n` campos de solicitud |
| `proceso()` | `int` | Devuelve el índice escrito en `ap0` |
| `mrequest()` | `JTextField[7]` | Devuelve `ap00…ap06` |
| `limpiar()` | `void` | Vacía los `n` campos de solicitud |
| `jButton1ActionPerformed` | evento | Valida que el proceso no esté vacío, hace `v.setMSR(mrequest())` y `v.setPk(id)`, y muestra "✔ Solicitud enviada". Si el texto no es número muestra un aviso (`NumberFormatException`) |

### 5.4 `model` (lógica del banquero)

**Atributos y su equivalente en el libro:**

Todos los datos llegan **ya como números** desde el controlador (el modelo no conoce los `JTextField`).

| Atributo | Tipo | Significado | Origen |
| --- | --- | --- | --- |
| `c` | `controlador` | Controlador (fuente de datos y destino de mensajes) | constructor |
| `m` | `int` | Cantidad de procesos | `c.getProcess()` |
| `n` | `int` | Cantidad de tipos de recurso | `c.getResources()` |
| `resources` | `int[n]` | Recursos del sistema: total de cada recurso j (lo que el sistema tiene de fábrica) | `c.getRsystem()` (forma numérica de `vectorR`) |
| `max` | `int[m][n]` | Cantidad máxima del recurso j que puede tener el proceso i (matriz **Max**) | `c.getMrmax()` (forma numérica de `matrixMP`) |
| `allocation` | `int[m][n]` | Cantidad del recurso j asignada actualmente al proceso i (matriz **Allocation**) | `c.getMpallocated()` (forma numérica de `matrixAP`) |
| `need` | `int[m][n]` | Cantidad del recurso j que aún necesita el proceso i para finalizar. `need[i][j] = max[i][j] − allocation[i][j]` | calculada en el constructor |
| `request` | `int[n]` | Vector de solicitud (el mismo `mre`, `vSR` o `sr` en su forma numérica) | `c.getMre()` |
| `pk` | `int` | Proceso *k* que solicita | `c.getPk()` |
| `available` | `int[n]` | Vector auxiliar: cuántas instancias del recurso j están libres = `resources[j]` − suma de la columna j de `allocation` | calculado en el constructor |
| `work` | `int[n]` | Vector **Work** del algoritmo de seguridad: copia de `available` que va creciendo al "terminar" procesos | `esSeguro()` |
| `finish` | `boolean[m]` | Vector **Finish**: `true` si el proceso i ya pudo terminar en la simulación de seguridad | `esSeguro()` |
| `secuencia` | `int[]` | Orden de procesos de la secuencia segura (vacía si el estado es inseguro) | `esSeguro()` |
| `s` | `int` | Interruptor (*switch*): guarda el código que devuelve `solicitarRecursos(...)` y `init()` lo usa en el `switch` que elige el mensaje | `init()` |

**Métodos:**

| Método | Qué hace |
| --- | --- |
| `model(controlador c)` | Copia datos del controlador, calcula `need` y `available`, inicializa `finish` y `work` |
| `prepararSolicitud(pk, req)` | Cambia proceso y vector solicitados |
| `NeedWork(i, w)` | `true` si `need[i] ≤ w` en todas las columnas |
| `esSeguro()` | Algoritmo de seguridad (8.6.3.1). Llena `secuencia` |
| `procesoCompletado(i)` | `true` si `need[i]` es todo ceros |
| `pedir(i, req)` | Algoritmo de solicitud (8.6.3.2). Devuelve el código de resultado |
| `solicitarRecursos(p, req)` | Envoltorio de `pedir` |
| `getSecuencia()` | Copia de la secuencia segura |
| `init()` | Llama a `solicitarRecursos(pk, request)` y escribe el mensaje en la UI según el código |

## 6. Logica del algoritmo implementada en el codigo

### 6.1 Algoritmo de seguridad – `esSeguro()`

1. `finish[] = false` y `work = available`.
2. Busca un proceso `i` con `finish[i] == false` y `need[i] ≤ work`.
3. Si lo encuentra: `work += allocation[i]`, `finish[i] = true`, lo agrega a la secuencia y repite desde 2.
4. Si no encuentra ninguno antes de terminar los `m` procesos: estado **inseguro** (`secuencia` queda vacía, devuelve `false`).
5. Si los `m` procesos terminan: estado **seguro** y `secuencia` contiene el orden.

### 6.2 Solicitud – `pedir(i, req)`

| Paso | Condición | Resultado |
| --- | --- | --- |
| 1 | `req > need[i]` en algún recurso | devuelve **-1** (excede su máximo declarado) |
| 2 | `req > available` en algún recurso | devuelve **1** (debe esperar) |
| 3 | Asigna "de prueba": `available -= req`, `allocation[i] += req`, `need[i] -= req` |  |
| 4 | Si `esSeguro()` | devuelve **0** (concedida) |
| 5 | Si no es seguro | revierte los cambios y devuelve **2** (rechazada) |


### 6.3 Códigos de resultado y mensaje en pantalla (`init()`)

| Código | Significado | Mensaje en `status` |
| --- | --- | --- |
| -1 | Pide más de lo que necesita | "Error la solocitud superio la cantidad de recursos necesarios" |
| 0 | Aceptada, estado seguro | "Solicitud aceptada para el proceso:*k*. Estado seguro" (y se actualiza la matriz de asignación en pantalla) |
| 1 | No hay recursos suficientes | "Recursos insuficientes. El proceso debe esperar" |
| 2 | Estado inseguro | "Solicitud rechazada. Estado inseguro" |

## 7. Contrato del controlador

El controlador es el **traductor** entre la vista y el modelo: toma lo que el usuario escribió en los `JTextField` de `main_gui`, comprueba que sean números válidos, los convierte en `int`, se los entrega al modelo y devuelve el mensaje del resultado a la pantalla. Sus datos numéricos:

| Dato del controlador | Getter | Es la forma numérica de… | Tipo | Lo usa el modelo como |
| --- | --- | --- | --- | --- |
| `mrmax` | `getMrmax()` | `matrixMP` (matriz de recursos máximos) | `int[][]` | `max` |
| `mpallocated` | `getMpallocated()` | `matrixAP` (matriz de recursos asignados) | `int[][]` | `allocation` |
| `rsystem` | `getRsystem()` | `vectorR` (vector de recursos del sistema) | `int[]` | `resources` |
| `mre` | `getMre()` | `vSR` o `sr` (vector de recursos solicitados) | `int[]` | `request` |

Funciones del controlador, en el orden en que importan:

| Función | Qué hace |
| --- | --- |
| `controlador(main_gui, start_menu)` | Constructor. Lee `process` y `resources` del menú inicial, toma de la vista los arreglos de `JTextField` (`matrixAP`, `matrixMP`, `vectorR`, `vSR`, `pk`) y reserva los arreglos numéricos vacíos (`rsystem`, `mre`, `mpallocated`, `mrmax`). `modelo` queda en `null`. Ojo: en este momento `vSR` suele ser `null` porque aún no se hizo ninguna solicitud |
| `init()` | Lo llama el botón **Ejecutar**. **Primera vez** (`modelo == null`): `validateNull()` → `initMaN()`, `initVector()`, `initMRE()`, `initMatrixAP()`, `initMatrixMP()` → `validar()` → crea `new model(this)` y ejecuta `modelo.init()`. **Siguientes veces**: `actualizarSolicitudActual()` y `modelo.init()` (reutiliza el mismo modelo). Si algo falla muestra el aviso `vista.excep()` |
| `validateNull()` | Refresca `vSR` y `pk` desde la vista y comprueba con `NulosMatrix`/`NulosVector` que ninguna celda de asignación, máximos, recursos y solicitud esté vacía, sea no numérica o negativa. Devuelve `true` si todo está bien |
| `NulosVector(JTextField[])` / `NulosMatrix(JTextField[][])` | Recorren los campos y devuelven `true` si **hay un problema** (el nombre está "invertido": `true` significa inválido) |
| `parsearEnteroNoNegativo(JTextField)` | Devuelve el entero del campo, o `null` si está vacío, no es número o es negativo |
| `initMaN()` | Envía `process` y `resources` a la vista (`setM`, `setN`) |
| `initVector()`, `initMatrixAP()`, `initMatrixMP()`, `initMRE()` | Copian el texto de los `JTextField` a los arreglos numéricos `rsystem`, `mpallocated`, `mrmax` y `mre` con `Integer.parseInt` |
| `validar()` | Valida los números ya convertidos: `pk` dentro de `0 … process-1` y ningún valor negativo en `mrmax`, `mpallocated`, `rsystem`, `mre` |
| `actualizarSolicitudActual()` | Para las ejecuciones siguientes: relee `pk` y `vSR`, valida, recarga `mre` y llama `modelo.prepararSolicitud(pk, mre)` |
| `setStatus(String)` | Guarda el mensaje en `status` y lo muestra con `vista.setS(...)` |
| `getVista()`, `getPk()`, `getProcess()`, `getResources()`, `getMrmax()`, `getMpallocated()`, `getRsystem()`, `getMre()` | Getters que usa el modelo |
| `setMre(int[])` | Sin uso |

**Importante.** Se crea **una sola vez**, en la primera ejecución correcta, y el controlador lo reutiliza. Como `model` guarda la misma referencia de `allocation` que `mpallocated`, cada solicitud concedida modifica esos arreglos y las siguientes solicitudes parten del estado ya actualizado. Por eso conviene hacer varias solicitudes seguidas: el sistema "evoluciona". Para empezar de cero se usa **Reiniciar**, que crea un controlador nuevo (con `modelo = null`).

## 8. Cómo modificar cosas para mejoras posteriores

**Cambiar el límite máximo de procesos o recursos (hoy 10 y 7).** El límite está "quemado" en varios lugares: las 70 celdas `apIJ` y `mpIJ` creadas en el editor visual, los bucles `i<10`, `j<7` y `i<7` del constructor de `main_gui`, los arreglos de `getMatrixAP/MP/VectorR`, los 7 campos de `solicitud_recursos_frame.mrequest()` y los textos "min-max" de `start_menu`. Para ampliar hay que agregar los campos en el diseñador **y** actualizar todos esos arreglos y bucles.

**Agregar validación de dimensiones en `start_menu`.** En `validate_buttonMouseClicked`, antes de crear `main_gui`, usa `try/catch (NumberFormatException)` y comprueba `1 ≤ getCP() ≤ 10` y `2 ≤ getRP() ≤ 7`; si falla, muestra un `JOptionPane` y haz `return`.

**Cambiar colores o esquinas.**

- Fondos de ventana: `setBackground(...)` de `main_gui_bg`, `sr_bg`, `start_menu_bg` (desde la propiedad *background* en el diseñador).
- Redondeo: propiedades `roundTopLeft`… de cada `PanelRound`.

**Cambiar los mensajes de resultado.** Solo en `model.init()` (switch sobre `s`).

**Cambiar la lógica de liberación automática de recursos.** En `model.pedir()`, el bloque `if (completo) {...}` dentro de `if (esSeguro())`. Si quieres el comportamiento puro del libro, elimina ese bloque.

**Mostrar la secuencia segura al usuario.** Tras una solicitud aceptada, llama `getSecuencia()` en `model.init()` (caso 0) y agrégala al texto de `setStatus(...)`. Para que el campo no se quede corto, considera cambiar `status` a un `JTextArea`.

**Agregar una matriz Need visible.** Crea un tercer `PanelRound` con celdas, un método tipo `actualizarMatrizNeed(...)` en `main_gui` y llámalo desde `model.init()`.

**Regla para editar los formularios.** Pon tu código fuera de los bloques `//GEN-BEGIN … //GEN-END`; los manejadores de eventos (`..MouseClicked`, `..ActionPerformed`) sí son editables porque su cuerpo queda fuera del bloque generado.

## 9. Observaciones y puntos negativos del proyecto

Utilidad para quien vaya a continuar el proyecto:

1. **Cerrar cualquier ventana cierra todo el programa.** `main_gui`, `start_menu` y `solicitud_recursos_frame` usan `EXIT_ON_CLOSE`. Cerrar la ventana de solicitud mata la aplicación. Cámbialo a `DISPOSE_ON_CLOSE` en `solicitud_recursos_frame`.
2. **Validación parcial.** El controlador revisa campos vacíos, no numéricos o negativos y que `pk` esté en rango, pero no valida `start_menu` (`getCP()`/`getRP()` lanzan `NumberFormatException` y no se respetan los rangos 1–10 / 2–7). Tampoco comprueba que `allocation ≤ max` ni que la suma de asignaciones no supere `rsystem` (el `available` quedaría negativo y el resultado no sería confiable).
3. **Ejecutar sin solicitar antes.** Si no se pulsó antes **Solicitar Recursos → Solicitar**, `vSR` es `null` y el usuario solo ve el aviso genérico "Revisa los datos ingresados". El detalle del fallo se imprime únicamente en la consola (`System.out.println`).
4. **Después de la primera ejecución, los cambios en las matrices de pantalla se ignoran.** El modelo ya guardó su copia; hay que pulsar **Reiniciar** para que el controlador vuelva a leer los campos.
5. **Los botones usan `mouseClicked`** en lugar de `actionPerformed`: no se activan con teclado (Enter/Espacio).
6. **Typos en textos visibles:** "Ejectuar" (botón), "solocitud superio" (mensaje en `model.init()`), "asignacion" sin tilde.
7. **`getSecuencia()` puede lanzar `NullPointerException`** si se llama antes de `esSeguro()` (`secuencia` empieza en `null`).
8. **Reiniciar** borra matrices y vector de recursos pero no el campo `status`, y el bucle limpia `vectorR[j]` dentro del doble bucle (redundante).
9. **Código sobrante:** `validate_buttonActionPerformed`, `vmrd0ActionPerformed`, `controlador.setMre`, el código comentado de `start_menu`, y `initMaN()` repite lo que ya sabe la vista.
10. **Nombres poco descriptivos** (`ap00`, `mp31`, `s`, `pk`, `v1`) y `NulosVector`/`NulosMatrix` con sentido invertido (devuelven `true` cuando hay error). Conviene renombrar con *Refactor → Rename* de NetBeans.

---

