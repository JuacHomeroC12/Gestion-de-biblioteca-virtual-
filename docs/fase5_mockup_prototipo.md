# FASE 5: MOCKUP, PROTOTIPO Y FLUJOS DE NAVEGACIÓN
## Sistema de Biblioteca Digital (CLI MVP y Prototipo)

> **Programa:** Análisis y Desarrollo de Software (ADSO) — SENA  
> **Ficha:** 3239188 | **Centro:** Centro de la Industria, la Empresa y los Servicios (CIES) — Neiva  
> **Instructor Técnico:** Carlos Julio Cadena  
> **Equipo 08:** Juan David Romero Calderón, Juan Diego Oteca Pedreros, Jhojan Javier Melo Avella  

---

## 1. Introducción y Propósito del Prototipado

La **Fase 5** materializa la experiencia de usuario (UX) y el diseño de interacción de la interfaz de consola de comandos (**CLI - Command Line Interface**) y prototipo navegable antes de abordar la fase final de programación.

El objetivo central es validar:
- La jerarquía y navegabilidad entre menús y submenús con migas de pan textuales (**Breadcrumbs**).
- La captura asistida y búsqueda guiada de relaciones (eliminando la fricción de memorizar códigos ISNI o IDs numéricos).
- El formato tabular de salida para reportes y listados con anchos dinámicos y elipsis formales.
- La paleta de secuencias de escape ANSI de alto contraste conforme a principios de accesibilidad.
- La retroalimentación visual inmediata ante aciertos y errores (mensajes de validación de reglas de negocio RN-01 a RN-05).

> [!NOTE]
> **Alcance de Acceso (HU-12):** En conformidad con la priorización MoSCoW del MVP, el software opera en una terminal monousuario centralizada para el rol **Bibliotecario**, por lo cual la pantalla de Login con contraseñas queda formalmente excluida de esta versión.

---

## 2. Mapa y Estructura de Navegación del Sistema

El siguiente diagrama modela el árbol de navegación completo de la interfaz de consola:

```mermaid
flowchart TD
    Inicio([Inicio del Sistema]) --> MenuPrincipal[Menú Principal del Sistema]
    
    MenuPrincipal --> Op1[1. Registrar Nuevo Libro]
    MenuPrincipal --> Op2[2. Registrar Nuevo Autor]
    MenuPrincipal --> Op3[3. Registrar Nuevo Usuario]
    MenuPrincipal --> Op4[4. Buscar Libro por ID]
    MenuPrincipal --> Op5[5. Buscar Libros por Título, Autor o ISBN]
    MenuPrincipal --> Op6[6. Modificar Libro Existente]
    MenuPrincipal --> Op7[7. Dar de Baja Libro - Baja Lógica]
    MenuPrincipal --> Op8[8. Gestión de Préstamos y Devoluciones]
    MenuPrincipal --> Op9[9. Módulo de Reportes Rápidos]
    MenuPrincipal --> Op0[0. Salir de la Aplicación]

    %% Flujos de Gestión Transaccional
    Op8 --> SubmenuPrestamos{Submenú Transacciones}
    SubmenuPrestamos --> SP1[1. Registrar Salida: Prestar Libro]
    SubmenuPrestamos --> SP2[2. Registrar Entrada: Devolución]
    SubmenuPrestamos --> SP3[3. Consultar Disponibilidad de Ejemplar]
    SubmenuPrestamos --> SP0[0. Volver al Menú Principal]
    SP0 --> MenuPrincipal

    %% Flujos de Reportes
    Op9 --> SubmenuReportes{Submenú de Reportes}
    SubmenuReportes --> SR1[1. Listado General Activo]
    SubmenuReportes --> SR2[2. Listado de Libros Disponibles]
    SubmenuReportes --> SR3[3. Listado de Préstamos en Curso y Vencidos]
    SubmenuReportes --> SR0[0. Volver al Menú Principal]
    SR0 --> MenuPrincipal

    %% Retornos
    Op1 --> Ret1[Confirmación / Alerta] --> MenuPrincipal
    Op2 --> Ret2[Confirmación Autor] --> MenuPrincipal
    Op3 --> Ret3[Confirmación Usuario] --> MenuPrincipal
    Op4 --> Ret4[Ficha de Detalle] --> MenuPrincipal
    Op5 --> Ret5[Tabla de Coincidencias] --> MenuPrincipal
    Op6 --> Ret6[Confirmación Edición] --> MenuPrincipal
    Op7 --> Ret7[Confirmación Baja Lógica] --> MenuPrincipal
    SP1 --> MenuPrincipal
    SP2 --> MenuPrincipal
    SP3 --> MenuPrincipal
    SR1 --> MenuPrincipal
    SR2 --> MenuPrincipal
    SR3 --> MenuPrincipal
    Op0 --> Fin([Fin de la Sesión])
```

---

## 3. Wireframes de Pantalla de Inicio y Dashboard Principal

### 3.1. Pantalla de Bienvenida y Dashboard CLI
Esta es la vista raíz que recibe al bibliotecario al iniciar la aplicación:

```text
================================================================================
          SISTEMA DE GESTIÓN DE BIBLIOTECA DIGITAL — CIES NEIVA
                             (MVP - VERSIÓN 1.0)
================================================================================
 Operador Activo: Bibliotecario de Turno | Fecha del Sistema: 2026-11-07
--------------------------------------------------------------------------------
 [⚠ ATENCIÓN] 1 préstamo vencido: #1 "Cien años de soledad" (venció el 2026-10-25).
              Consulte: [9] Reportes > [3] Préstamos Activos y Vencidos
--------------------------------------------------------------------------------
 [1] Registrar nuevo libro en catálogo
 [2] Registrar nuevo autor
 [3] Registrar nuevo usuario prestatario
 [4] Buscar libro por ID
 [5] Buscar libros por Título, Autor o ISBN
 [6] Modificar datos de libro
 [7] Dar de baja libro del catálogo (Baja lógica)
 [8] Gestión de Préstamos y Devoluciones (Transacciones)
 [9] Módulo de Reportes y Listados
 [0] Salir del sistema
================================================================================
 Ingrese una opción numérica (0-9): _
```

> **Alerta proactiva de vencimientos (Obs 12):** cada vez que se muestra el menú principal, el sistema consulta los préstamos activos y, si hay préstamos vencidos o que vencen en las próximas 48 horas, imprime el aviso `[⚠ ATENCIÓN]` antes de las opciones. Si no hay préstamos en riesgo, la línea no aparece.

---

## 4. Wireframes de Formularios de Captura de Datos Asistida (Obs 01 & Obs 03)

### 4.1. Formulario 1: Registrar Libro (HU-01 / RF-01)
El bibliotecario **nunca digita códigos de memoria**:
- El ID del libro lo asigna el sistema automáticamente (`AUTO_INCREMENT`).
- El autor se busca escribiendo parte del nombre o apellido (por ejemplo, `García`) o `?` para ver la lista completa. Solo quien ya conoce el ISNI lo digita directamente.
- La categoría se elige de una lista numerada.
- En cualquier campo de texto, la tecla `TAB` autocompleta con los valores registrados (JLine 3, ver sección 7).

```text
================================================================================
Ruta: Menú Principal > [1] Registrar Nuevo Libro en Catálogo
[Presione 0 o ESC para cancelar y regresar]
================================================================================
 Ingrese Título: Crónica de una muerte anunciada
 Autor (escriba nombre/apellido, ISNI o '?' para ver todos): García
 >> Coincidencias encontradas:
    [1] Gabriel García Márquez (ISNI: 0000-0001-2141-4109)
 Seleccione autor (1..N) o 0 para buscar de nuevo: 1
 [✔] Autor asociado: Gabriel García Márquez
 Ingrese Año de Publicación (1000 - año actual): 1981
 Ingrese Código ISBN (10 o 13 dígitos): 978-0307475428
 >> Categorías disponibles:
    [1] Novela y Ficción   [2] Ciencia y Tecnología   [3] Historia y Filosofía
 Seleccione categoría (1..N): 1
--------------------------------------------------------------------------------
 [SISTEMA] Validando formato y unicidad de ISBN...
 [✔ ÉXITO] Libro #5 registrado en el catálogo con estado: DISPONIBLE.
 Presione ENTER para continuar...
```

Variante con el comodín `?` (cuando no se recuerda ni el apellido):

```text
 Autor (escriba nombre/apellido, ISNI o '?' para ver todos): ?
 >> Autores registrados (orden alfabético):
    [1] Gabriel García Márquez        (ISNI: 0000-0001-2141-4109)
    [2] Miguel de Cervantes Saavedra  (ISNI: 0000-0001-2144-5430)
    [3] Robert C. Martin              (ORCID: 0000-0003-4512-9901)
 Seleccione autor (1..N) o 0 para buscar de nuevo: 2
 [✔] Autor asociado: Miguel de Cervantes Saavedra
```

Si la búsqueda no encuentra coincidencias, el sistema no aborta el formulario: ofrece `[1] Buscar de nuevo` o `[2] Registrar el autor ahora` (abre el Formulario 2 y regresa al mismo punto con el autor recién creado ya asociado).

---

### 4.2. Formulario 2: Registrar Autor (HU-02 / RF-02)
Formulario invocado al catalogar un autor nuevo con validación estructural:

```text
================================================================================
Ruta: Menú Principal > [2] Registrar Nuevo Autor
[Presione 0 o ESC para cancelar y regresar]
================================================================================
 Ingrese Código Normalizado (ISNI / ORCID, formato 0000-0000-0000-000X): 12345
 [✖ VALIDACIÓN]: El código debe tener 16 caracteres en bloques de 4 (0000-0000-0000-000X).
 Ingrese Código Normalizado (ISNI / ORCID, formato 0000-0000-0000-000X): 0000-0001-2283-3990
 Ingrese Nombre Completo del Autor: Isabel Allende
 Ingrese Nacionalidad: Chilena
--------------------------------------------------------------------------------
 [SISTEMA] Validando unicidad de identificador...
 [✔ ÉXITO] Autor registrado correctamente en la base de datos de autores.
 Presione ENTER para continuar...
```

---

### 4.3. Formulario 3: Registrar Usuario (HU-03 / RF-03)
Alta de prestatario con validación de documento único y teléfono de 10 dígitos:

```text
================================================================================
Ruta: Menú Principal > [3] Registrar Nuevo Usuario Prestatario
[Presione 0 o ESC para cancelar y regresar]
================================================================================
 Ingrese Número de Documento de Identidad (6-15 dígitos): 1075456789
 Ingrese Nombre Completo: María Fernanda López
 Ingrese Número Telefónico (10 dígitos): 3201234567
--------------------------------------------------------------------------------
 [SISTEMA] Validando documento...
 [✔ ÉXITO] Usuario registrado exitosamente con estado: ACTIVO.
 Presione ENTER para continuar...
```

---

### 4.4. Formulario 4: Prestar Libro Asistido (HU-05 / RF-05 / Obs 01 & 03)
Captura transaccional de préstamo con búsqueda guiada de lectores y títulos:

```text
================================================================================
Ruta: Menú Principal > [8] Gestión de Préstamos > [1] Registrar Salida (Préstamo)
[Presione 0 o ESC para cancelar y regresar]
================================================================================
 Ingrese Documento o Nombre del Lector: Oteca
 >> Coincidencias encontradas:
    [1] Juan Diego Oteca Pedreros (Doc: 1075334812 | Estado: ACTIVO)
 Seleccione lector (1..N): 1
 [✔] Lector seleccionado: Juan Diego Oteca Pedreros | Estado: HABILITADO

 Ingrese ID, Título o ISBN del Libro a Prestar: Quijote
 >> Coincidencias encontradas:
    [1] [#2] Don Quijote de la Mancha — M. de Cervantes Saavedra (DISPONIBLE)
 Seleccione ejemplar (1..N): 1
 [✔] Libro seleccionado: "Don Quijote de la Mancha" | Estado: DISPONIBLE

 Ingrese Días de Préstamo pactados (1-30) [Por defecto: 14]: 14
--------------------------------------------------------------------------------
 [SISTEMA] Calculando fecha límite: 2026-11-07 + 14 días = 2026-11-21...
 [SISTEMA] Actualizando estado del libro a NO DISPONIBLE...
 [✔ ÉXITO] Préstamo #3 registrado exitosamente.
 Presione ENTER para continuar...
```

---

### 4.5. Formulario 5: Registrar Devolución (HU-06 / RF-06)
Reintegro de material y control de entrega a tiempo o tardía:

```text
================================================================================
Ruta: Menú Principal > [8] Gestión de Préstamos > [2] Registrar Devolución Física
[Presione 0 o ESC para cancelar y regresar]
================================================================================
 Ingrese ID del Préstamo o ID del Libro: 1
 [✔] Préstamo Activo Encontrado:
     - Préstamo: #1
     - Libro: "Cien años de soledad" (ID: 1)
     - Usuario: Juan David Romero Calderón (Doc: 1075248911)
     - Fecha Préstamo: 2026-10-15 | Fecha Límite Pactada: 2026-10-25
     - Fecha Actual del Sistema: 2026-11-07
--------------------------------------------------------------------------------
 Confirmar recepción física del ejemplar (S/N): S
 [SISTEMA] Validando fechas...
 [⚠ ADVERTENCIA] Devolución registrada con retraso (13 días después de la fecha límite).
                 Préstamo cerrado con estado OVERDUE y libro DISPONIBLE.
 Presione ENTER para continuar...
```

---

## 5. Wireframes de Listados, Búsquedas y Reportes (Obs 05: Formato Tabular Dinámico)

### 5.1. Consulta Rápida de Disponibilidad (HU-04 / RF-04)

```text
================================================================================
Ruta: Menú Principal > [4] Buscar Libro por ID / Disponibilidad
[Presione 0 o ESC para volver]
================================================================================
 Ingrese ID numérico o título del libro: Cien años de soledad

 [FICHA TÉCNICA DEL EJEMPLAR]
  ID Numérico: 1
  Título de la Obra: Cien años de soledad
  Código ISBN: 978-0307474728
  Autor Maestro: Gabriel García Márquez (Colombiana)
  Categoría Temática: Novela y Ficción
  ESTADO DE DISPONIBILIDAD: [ NO DISPONIBLE - EN PRÉSTAMO ACTIVO ]
  Fecha Límite Pactada de Devolución: 2026-10-25 (vencida)
  Lector Asignado: Juan David Romero Calderón (Tel: 3124567890)
--------------------------------------------------------------------------------
 Presione ENTER para volver...
```

---

### 5.2. Búsqueda por Título, Autor o ISBN con Elipsis Formal (HU-07 / RF-07 / Obs 05)
Las tablas de salida se imprimen con formato tabular (`System.out.printf` / `String.format`). El ancho de cada columna se calcula a partir del texto más largo del resultado, con un tope de 30 caracteres para el título. Cuando un título supera el tope, se corta en una frontera de palabra y se completa con punto suspensivo formal (`...`), nunca a mitad de palabra sin indicarlo:

```java
// Regla de recorte: máximo 'ancho' caracteres, incluyendo los tres puntos.
static String ajustar(String texto, int ancho) {
    if (texto.length() <= ancho) return texto;
    String corte = texto.substring(0, ancho - 3);
    int espacio = corte.lastIndexOf(' ');
    if (espacio > ancho / 2) corte = corte.substring(0, espacio);
    return corte.stripTrailing() + "...";
}
// Uso: System.out.printf(" %-4d | %-15s | %-30s | %-16s | %s%n", id, isbn, ajustar(titulo, 30), autor, estado);
```

Resultado en pantalla:

```text
================================================================================
Ruta: Menú Principal > [5] Búsqueda por Título, Autor o ISBN (Coincidencia Parcial)
[Presione 0 o ESC para volver]
================================================================================
 Criterio de búsqueda: "García"
--------------------------------------------------------------------------------
 ID   | ISBN            | TÍTULO DE LA OBRA              | AUTOR            | ESTADO
------+-----------------+--------------------------------+------------------+------------
 1    | 978-0307474728  | Cien años de soledad           | G. García M.     | Prestado
 4    | 978-0307387738  | El amor en los tiempos del...  | G. García M.     | Disponible
 5    | 978-0307475428  | Crónica de una muerte...       | G. García M.     | Disponible
--------------------------------------------------------------------------------
 Total de coincidencias encontradas: 3 registros activos.
 Presione ENTER para volver al menú principal...
```

---

### 5.3. Reporte de Préstamos Activos y Alertas de Vencimiento (HU-09 / Obs 12)

```text
================================================================================
Ruta: Menú Principal > [9] Módulo de Reportes > [3] Préstamos Activos y Vencidos
[Presione 0 o ESC para volver]
================================================================================
 Fecha del Sistema: 2026-11-07
 ID P. | TÍTULO DEL LIBRO               | PRESTATARIO       | EMISIÓN    | VENCE      | ESTADO
-------+--------------------------------+-------------------+------------+------------+--------------
 1     | Cien años de soledad           | Juan David Romero | 2026-10-15 | 2026-10-25 | ✖ VENCIDO
 3     | Don Quijote de la Mancha       | Juan Diego Oteca  | 2026-11-07 | 2026-11-21 | ✔ EN CURSO
================================================================================
 Resumen: ✖ En mora: 1 | ⚠ Vencen en 48 h: 0 | En curso sin riesgo: 1
 Presione ENTER para volver...
```

El reporte se ordena por prioridad: primero los vencidos, luego los que vencen en las próximas 48 horas y al final los que no tienen riesgo. Cada estado lleva símbolo y texto, de modo que no depende del color.

---

## 6. Catálogo Visual de Mensajes de Validación y Error

Para cumplir con el estándar **RNF-03 (Usabilidad)** y **RNF-02 (Confiabilidad)**, el sistema maneja plantillas gráficas estandarizadas para evitar cierres abruptos:

| Tipo | Evento / Regla | Representación Visual en Consola CLI |
| :---: | :--- | :--- |
| **Error** | ISBN Duplicado (RN-01) | `[✖ ERROR]: Registro ISBN existente.` |
| **Error** | Autor Duplicado (RN-02) | `[✖ ERROR]: Este identificador ya se encuentra registrado para otro autor.` |
| **Error** | Documento Duplicado (RN-03) | `[✖ ERROR]: Este documento ya se encuentra registrado.` |
| **Error** | Usuario Inactivo (RN-04) | `[✖ ERROR]: Usuario no habilitado para préstamos. Estado actual: INACTIVO.` |
| **Error** | Libro Prestado (RF-05) | `[✖ ERROR]: El libro seleccionado no cuenta con existencias disponibles para préstamo.` |
| **Error** | Eliminación Denegada (RN-05) | `[✖ ERROR]: No se puede eliminar un libro que tiene un préstamo activo.` |
| **Error** | Campo Vacío (CA-2) | `[✖ VALIDACIÓN]: Campo obligatorio. Diligencie la información requerida.` |
| **Alerta** | Devolución Tardía (HU-06) | `[⚠ ADVERTENCIA]: Devolución registrada con retraso. Plazo vencido.` |
| **Alerta** | Préstamo por Vencer | `[⚠ ATENCIÓN]: El préstamo vence en las próximas 48 horas.` |
| **Éxito** | Transacción OK | `[✔ ÉXITO]: Operación procesada y confirmada en memoria.` |

---

## 7. Estándar de Colores ANSI y Accesibilidad en Consola (Obs 02)

### 7.1. Biblioteca de terminal adoptada

La consola se construye sobre **JLine 3** (`org.jline:jline`), la biblioteca estándar de Java para interfaces de terminal (la usan Maven, Gradle y JShell). En Windows usa internamente **Jansi** para habilitar las secuencias ANSI. JLine resuelve tres compromisos de la auditoría a la vez:

| Necesidad | Cómo la resuelve JLine 3 |
| :--- | :--- |
| Colores ANSI consistentes en Linux, macOS y Windows (Obs 02) | `AttributedStringBuilder` + `AttributedStyle` emiten las secuencias ANSI y las traducen en la consola de Windows. |
| Tecla `ESC` para cancelar (Obs 03) | `Terminal.enterRawMode()` con `NonBlockingReader` lee cada tecla al instante y detecta `ESC` (código 27) sin esperar `ENTER`, cosa que `Scanner` no puede hacer. Escribir `0` + `ENTER` también cancela, para terminales sin modo raw. |
| Búsqueda asistida de autores, lectores y libros (Obs 01) | `Completer` con los nombres registrados: la tecla `TAB` sugiere coincidencias mientras se escribe. |

### 7.2. Paleta de alto contraste según el fondo de la terminal

Usar un solo color para todos los fondos es justamente lo que produce bajo contraste (amarillo o verde brillante sobre fondo blanco). Por eso la consola define **dos paletas** y elige una al iniciar:

1. Si existe la variable `NO_COLOR`, se usa la opción `--sin-color`, o la salida no es una terminal (por ejemplo, redirigida a un archivo), **no se emite ningún color**.
2. Si el usuario pasa `--tema=claro` o `--tema=oscuro`, se respeta su elección.
3. Si no, se detecta el fondo con la variable `COLORFGBG` (la publican la mayoría de terminales); si no está disponible, se usa la paleta oscura.

Los **encabezados no usan color**: van en negrita con el color de texto propio de la terminal (`\033[1m`), que siempre tiene el máximo contraste con su fondo. Los colores usan la gama de 256 colores, no los 8 colores básicos, cuyo tono real cambia de una terminal a otra.

| Elemento CLI | Paleta oscura (fondo negro) | Contraste | Paleta clara (fondo blanco) | Contraste | Símbolo obligatorio |
| :--- | :--- | :---: | :--- | :---: | :--- |
| **Encabezados / Títulos** | `\033[1m` negrita, color de texto de la terminal | Máximo | `\033[1m` negrita, color de texto de la terminal | Máximo | — |
| **Ruta (breadcrumb)** | `\033[38;5;117m` azul cielo `#87D7FF` | 13:1 | `\033[38;5;24m` azul petróleo `#005F87` | 7:1 | `Ruta:` |
| **Éxito** | `\033[38;5;114m` verde `#87D787` | 12:1 | `\033[38;5;28m` verde `#008700` | 4,7:1 | `[✔ ÉXITO]` |
| **Advertencia** | `\033[38;5;221m` ámbar `#FFD75F` | 15:1 | `\033[38;5;130m` ocre `#AF5F00` | 4,7:1 | `[⚠ ADVERTENCIA]` |
| **Error** | `\033[38;5;203m` rojo coral `#FF5F5F` | 7:1 | `\033[38;5;124m` rojo oscuro `#AF0000` | 7,4:1 | `[✖ ERROR]` |
| **Ayuda / texto secundario** | `\033[38;5;246m` gris `#949494` | 6,9:1 | `\033[38;5;242m` gris `#6C6C6C` | 5,3:1 | — |
| **Restablecer** | `\033[0m` | — | `\033[0m` | — | Se emite al final de cada mensaje. |

Todos los pares superan la relación mínima de **4,5:1 de WCAG 2.1 (nivel AA)** para texto normal. Como cada estado lleva siempre su símbolo y su palabra (`ÉXITO`, `ADVERTENCIA`, `ERROR`), el mensaje se entiende igual aunque los colores estén desactivados o el usuario no distinga colores.

### 7.3. Soporte de caracteres UTF-8 (tildes, eñes y símbolos)

- La aplicación se ejecuta con `-Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8` (Java 18+ ya usa UTF-8 por defecto, JEP 400).
- En Windows, JLine/Jansi activa la página de códigos UTF-8 de la consola; en terminales antiguas basta con ejecutar `chcp 65001` antes de iniciar.
- Si la terminal no puede mostrar `✔ ✖ ⚠`, la consola los reemplaza por equivalentes ASCII: `[OK]`, `[X]` y `[!]`.

### 7.4. Implementación de referencia

```java
public final class Estilos {
    public enum Tema { OSCURO, CLARO, SIN_COLOR }

    private static Tema tema = detectarTema();

    static Tema detectarTema() {
        if (System.getenv("NO_COLOR") != null || System.console() == null) return Tema.SIN_COLOR;
        String fgbg = System.getenv("COLORFGBG");            // ej. "0;15" = texto negro sobre fondo blanco
        if (fgbg != null && fgbg.matches(".*;(7|15)$")) return Tema.CLARO;
        return Tema.OSCURO;
    }

    public static void usarTema(Tema t) { tema = t; }        // --tema=claro | --tema=oscuro | --sin-color

    private static String pintar(String texto, int colorOscuro, int colorClaro) {
        if (tema == Tema.SIN_COLOR) return texto;
        int c = (tema == Tema.CLARO) ? colorClaro : colorOscuro;
        return "\033[38;5;" + c + "m" + texto + "\033[0m";
    }

    public static String titulo(String t)      { return tema == Tema.SIN_COLOR ? t : "\033[1m" + t + "\033[0m"; }
    public static String ruta(String t)        { return pintar("Ruta: " + t, 117, 24); }
    public static String exito(String t)       { return pintar("[✔ ÉXITO] " + t, 114, 28); }
    public static String advertencia(String t) { return pintar("[⚠ ADVERTENCIA] " + t, 221, 130); }
    public static String error(String t)       { return pintar("[✖ ERROR] " + t, 203, 124); }
    public static String ayuda(String t)       { return pintar(t, 246, 242); }
}
```

---

## 8. Simulación de Recorrido del Prototipo Navegable (User Journey)

El flujo típico de operación del bibliotecario se valida en 5 pasos secuenciales:

```mermaid
sequenceDiagram
    autonumber
    actor B as Bibliotecario
    participant CLI as Consola CLI (Menú Principal)
    participant F as Formulario de Préstamos
    participant R as Reporte de Disponibilidad

    B ->> CLI: 1. Selecciona Opción [8] (Gestión de Préstamos)
    CLI -->> B: Despliega Submenú Transaccional con Breadcrumb
    B ->> F: 2. Selecciona Opción [1] (Prestar Libro)
    F -->> B: Solicita Lector (Búsqueda asistida) y Libro
    B ->> F: Digita "Oteca", selecciona [1]; digita "Quijote", selecciona [1]
    F -->> B: [✔ ÉXITO] Préstamo #3 Registrado. Libro pasa a NO DISPONIBLE.
    B ->> CLI: 3. Regresa al Menú Principal [0]
    B ->> R: 4. Selecciona Opción [9] -> Reporte de Disponibilidad
    R -->> B: Muestra tabla con el Libro 2 (Don Quijote) como "Prestado"
    B ->> CLI: 5. Selecciona Opción [0] para Salir de la Aplicación
```

---

## 9. Arquitectura Preparada para la Expansión de Roles (Obs 04)

El MVP es monousuario (HU-12 queda como *Won't Have*), pero el diseño no lo amarra a la consola. Toda la lógica de negocio vive en la capa de servicios definida en la Fase 3; la consola solo captura datos y muestra resultados. Así, una interfaz web para lectores puede conectarse más adelante **sin reescribir la lógica de préstamos**.

```mermaid
flowchart TB
    subgraph Presentacion["Capa de Presentación (intercambiable)"]
        CLI["Consola del Bibliotecario<br/>(MVP - Fase 6)"]
        WEB["Portal Web de Consulta para Lectores<br/>(versión futura, fuera del MVP)"]
    end

    subgraph Servicios["Capa de Servicios (lógica de negocio única)"]
        CS["CatalogoService<br/>RN-01, RN-02, búsquedas LIKE"]
        US["UsuarioService<br/>RN-03, RN-04"]
        PS["PrestamoService<br/>RN-05, vencimientos"]
    end

    subgraph Datos["Capa de Acceso a Datos"]
        REPO["Interfaces de repositorio<br/>LibroRepository, AutorRepository, CategoriaRepository, UsuarioRepository, PrestamoRepository"]
        SQL["Implementación MySQL JDBC<br/>(schema.sql - Activa en Fase 6)"]
        MEM["Implementación en memoria<br/>(ArrayList - Pruebas unitarias / respaldo)"]
    end

    CLI --> CS & US & PS
    WEB -. "solo lectura" .-> CS
    CS & US & PS --> REPO
    REPO --> SQL
    REPO -.-> MEM
```

**Reglas de diseño que garantizan la expansión:**

| Regla | Consecuencia |
| :--- | :--- |
| Los servicios no imprimen ni leen de la consola: reciben parámetros y devuelven objetos o lanzan excepciones de negocio (`IsbnDuplicadoException`, `UsuarioInactivoException`, etc.). | La misma validación sirve para la consola y para una API web. |
| Los servicios dependen de **interfaces** de repositorio, no de `ArrayList` directamente. | Pasar de memoria a MySQL es cambiar una clase, no la lógica. |
| Las búsquedas por coincidencia parcial están en `CatalogoService.buscar(String texto)`. | El portal del lector reutiliza la misma búsqueda del bibliotecario. |

**Vista futura del lector (fuera del alcance del MVP):** una pantalla de solo lectura donde el lector consulta el catálogo y la disponibilidad por su cuenta, sin pedirle la pantalla al bibliotecario. Usa únicamente `CatalogoService.buscar()` y `consultarDisponibilidad()`; no puede registrar ni modificar nada, por lo que no exige el login multirrol de HU-12. Queda registrada como candidata para la priorización de una versión posterior.

---

## 10. Prototipo Navegable en HTML (Validación Visual de Flujos)

Además de los wireframes de consola, el repositorio incluye **propuestas de prototipo navegable** que se abren directamente en el navegador, sin servidor ni instalación. Están en la carpeta [`propuestas-prototipo/`](../propuestas-prototipo/README.md) de la raíz del repositorio, con una carpeta por integrante para revisarlas en equipo una por una.

Esta sección describe la propuesta vigente: [`juan-diego-oteca/index.html`](../propuestas-prototipo/juan-diego-oteca/index.html).

> [!NOTE]
> El prototipo **no reemplaza la consola (RS-02)**: sirve para validar con el instructor los flujos, las reglas de negocio y los mensajes antes de programar la CLI en Java. Opera para el único rol **Bibliotecario** (sin login, HU-12) y guarda los datos en el `localStorage` del navegador; no se conecta a MySQL. Sus datos de ejemplo se basan en los datos semilla de [`database/schema.sql`](../database/schema.sql) y usa los mismos nombres de campo en inglés de la Fase 4 (`is_available`, `is_deleted`, `status`, etc.).

### 10.1. Correspondencia entre pantallas, historias y opciones de la consola

| Pantalla del prototipo | Historias / Requisitos | Opción equivalente en la CLI |
| :--- | :--- | :--- |
| Botón **Registrar Libro** (formulario con autor y categoría en listas) | HU-01 / RF-01 | `[1]` |
| **Autores** → Registrar Autor | HU-02 / RF-02 | `[2]` |
| **Lectores** → Registrar Usuario | HU-03 / RF-03 | `[3]` |
| Botón **Consultar Disponibilidad** (ficha del ejemplar con fecha límite y lector responsable cuando está prestado) | HU-04 / RF-04 | `[4]` y `[8] > [3]` |
| **Nuevo Préstamo** (búsqueda predictiva de lector y libro; plazo de 1 a 30 días, 14 por defecto) | HU-05 / RF-05 | `[8] > [1]` |
| Botón **Devolver** en la tabla de préstamos | HU-06 / RF-06 | `[8] > [2]` |
| Buscador del catálogo (título, autor o ISBN, sin distinguir tildes) | HU-07 / RF-07 | `[5]` |
| **Editar** y **Dar de baja** (baja lógica) | HU-08 / RF-08 / RN-05 | `[6]` y `[7]` |
| **Panel de Control**, campana de notificaciones y filtros de préstamos | HU-09 / Obs 12 | `[9]` |
| **Categorías** | RS-05 | — |
| **Copia de Seguridad** (descargar, cargar y restablecer datos) | Obs 07 | — |

### 10.2. Reglas aplicadas en el prototipo

- Los mensajes de éxito y error siguen los textos de los criterios de aceptación de la Fase 1 y la Fase 2 (RNF-03), y la interfaz no muestra códigos internos como `HU-XX` o `RN-XX` (Obs 13).
- Los formularios validan en vivo el formato y la longitud de cada dato (ISBN con dígito de control, código de autor de 16 caracteres, documento de 6 a 15 dígitos y teléfono de 10 dígitos), igual que las restricciones `CHECK` de la Fase 4 (Obs 06).
- El botón **Habilitar / Inhabilitar** de la vista Lectores permite demostrar la regla RN-04 (préstamo rechazado a un usuario inactivo).

### 10.3. Copia de Seguridad (atención a la Obs 07)

Como el prototipo guarda la información en el navegador, la vista **Copia de Seguridad** completa el ciclo de respaldo que pidió el instructor:

| Acción | Qué hace |
| :--- | :--- |
| **Descargar copia** | Genera un archivo `copia_biblioteca_AAAA-MM-DD.json` con las 5 tablas (`categories`, `authors`, `books`, `users`, `loans`). |
| **Cargar copia** | Lee un archivo `.json` (máximo 5 MB), lo valida y, si el bibliotecario confirma, reemplaza la información actual. |
| **Restablecer** | Vuelve a cargar los datos de ejemplo iniciales del prototipo. |

Antes de cargar una copia, el sistema verifica las mismas reglas de la base de datos y rechaza el archivo con un mensaje claro si encuentra algún problema:
- Están las 5 tablas y cada registro tiene un número único.
- Libros, autores y lectores tienen sus datos obligatorios.
- No hay ISBN, códigos de autor ni documentos repetidos (RN-01, RN-02, RN-03).
- Cada libro apunta a un autor y a una categoría existentes, y cada préstamo a un libro y un lector existentes (llaves foráneas).
- Los préstamos tienen un estado válido (`ACTIVE`, `RETURNED`, `OVERDUE`) y una fecha límite que no es anterior a la fecha del préstamo.
- Ningún libro aparece prestado dos veces al mismo tiempo (`uk_loans_active_book`), y su disponibilidad coincide con sus préstamos en curso.

Si el archivo no pasa la validación, la información actual no se modifica.

---
*Fin de la especificación técnica de prototipado y experiencia de usuario CLI — Ajustado según observaciones de auditoría técnica.*
