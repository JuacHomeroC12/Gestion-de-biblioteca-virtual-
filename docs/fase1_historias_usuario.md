# FASE 1: ÉPICAS E HISTORIAS DE USUARIO
## Sistema de Biblioteca Digital

> **Programa:** Análisis y Desarrollo de Software (ADSO) — SENA  
> **Ficha:** 3239188 | **Centro:** Centro de la Industria, la Empresa y los Servicios (CIES) — Neiva  
> **Instructor:** Carlos Julio Cadena  
> **Equipo 08:** Juan David Romero Calderón, Juan Diego Oteca Pedreros, Jhojan Javier Melo Avella  

---

## 1. Planteamiento del Problema

La biblioteca no cuenta con un mecanismo unificado que relacione en tiempo real el estado de un ejemplar con su usuario responsable, lo que convierte cada consulta simple —¿está disponible este libro?, ¿quién lo tiene?, ¿desde cuándo?— en una tarea que exige cruzar manualmente fichas, cuadernos o planillas dispersas. 

Esta desconexión entre registros genera tres efectos críticos:
1. **Incertidumbre en inventario:** El bibliotecario no puede confirmar con certeza si un ejemplar está en anaquel, prestado o extraviado, lo que deriva en préstamos duplicados o promesas de disponibilidad no cumplidas.
2. **Falta de control de plazos:** Al no existir una fecha de vencimiento vinculada automáticamente a cada préstamo, la identificación de devoluciones atrasadas depende de revisiones manuales, detectando los retrasos tarde o no detectándolos.
3. **Ausencia de trazabilidad histórica:** La falta de un historial trazable por usuario y por ejemplar dificulta establecer responsabilidades cuando un libro se pierde o se deteriora.

---

## 2. Objetivo General

Desarrollar un **Producto Mínimo Viable (MVP)** de un sistema de gestión bibliotecaria por consola (CLI) en Java que centralice el registro de ejemplares, autores, usuarios y préstamos en una base de datos relacional MySQL 8.0 (con arquitectura desacoplada por repositorios), de modo que el estado de disponibilidad de cada libro y la vigencia de cada préstamo puedan consultarse de forma inmediata, reduciendo el tiempo operativo del bibliotecario y eliminando el margen de error en el inventario.

---

## 3. Épicas del Sistema

| Código | Épica | Descripción | Historias Asociadas |
| :---: | :--- | :--- | :--- |
| **EP-01** | **Gestión del Catálogo** | Registro, consulta, catalogación, búsqueda y ampliación de copias de libros y autores. | HU-01, HU-02, HU-04, HU-07, HU-13, HU-14 |
| **EP-02** | **Gestión de Usuarios** | Registro, habilitación/inhabilitación y acceso de usuarios receptores de servicios de préstamo. | HU-03, HU-12 |
| **EP-03** | **Gestión de Préstamos y Devoluciones** | Control transaccional de salidas, recepciones, reportes de vigencia y verificación de disponibilidad. | HU-05, HU-06, HU-09 |
| **EP-04** | **Gestión de Penalizaciones y Alertas** | Monitoreo, notificaciones de vencimiento y sanciones derivadas de devoluciones extemporáneas. | HU-10, HU-11 |
| **EP-05** | **Administración y Control de Registros** | Modificación, actualización y baja lógica controlada (`is_deleted = true`) de libros en el catálogo. | HU-08 |

### 3.1. Reglas de Negocio Transversales (Referencia Rápida)

| Código | Regla de Negocio |
| :---: | :--- |
| **RN-01** | Todo libro debe contar con un código **ISBN** único en el catálogo (`UNIQUE`). |
| **RN-02** | Todo autor debe contar con un identificador normalizado único (**ISNI** u **ORCID** de 16 caracteres). |
| **RN-03** | Todo usuario prestatario debe contar con un número de documento de identidad único (`6–15` dígitos). |
| **RN-04** | Solo los usuarios con estado **Activo** (`activo = true`) pueden solicitar préstamos. |
| **RN-05** | No se permite eliminar un libro con préstamo activo; la eliminación permitida es **baja lógica** (`is_deleted = true`) conservando el historial. |

---

## 4. Backlog de Historias de Usuario

### 4.1. Historias Prioritarias para el MVP (Must Have — Sprint 1)

---

#### 🟢 HU-01: Registrar Libros
- **Como:** Bibliotecario.
- **Quiero:** Agregar un nuevo libro al catálogo indicando su título, autor registrado, año de publicación, ISBN y categoría temática (el ID interno lo asigna automáticamente el sistema).
- **Para:** Incorporarlo formalmente al inventario disponible para préstamo.
> **Nota de Alcance e Inventario (MVP):** Conforme al alcance del Sprint 1, cada registro de libro representa simultáneamente la obra y su único ejemplar físico en biblioteca (1 ISBN = 1 Ejemplar). La administración de múltiples copias físicas por ISBN se contempla para iteraciones futuras (HU-14).
- **Criterios de Aceptación (Gherkin):**
  - **CA-1 (Registro Exitoso):**  
    *Dado que* el bibliotecario ingresa los datos completos y válidos (título, autor existente, año de publicación entre 1000 y el año actual, ISBN-10/13 único y categoría válida),  
    *Cuando* confirma la operación de guardado,  
    *Entonces* el libro se almacena con ID autogenerado (`AUTO_INCREMENT`), estado inicial `"Disponible"` (`is_available = true`, `is_deleted = false`) y se emite el mensaje `"Libro registrado correctamente"`.
  - **CA-2 (Campos Obligatorios Incompletos):**  
    *Dado que* el bibliotecario intenta guardar un libro omitiendo cualquier campo requerido (título, autor, año, ISBN o categoría),  
    *Cuando* solicita el guardado,  
    *Entonces* el sistema rechaza la transacción y muestra el mensaje `"Campo obligatorio"`.
  - **CA-3 (ISBN Duplicado - RN-01):**  
    *Dado que* el bibliotecario ingresa un código ISBN que ya pertenece a otro libro en el catálogo,  
    *Cuando* confirma el registro,  
    *Entonces* el sistema bloquea el almacenamiento y muestra la alerta `"Registro ISBN existente"`.

---

#### 🟢 HU-02: Registrar Autores
- **Como:** Bibliotecario.
- **Quiero:** Registrar a un autor con su código identificador normalizado (ORCID o ISNI de 16 caracteres), su nombre completo y su nacionalidad.
- **Para:** Asociarlo fidedignamente a las obras del catálogo bibliográfico.
- **Criterios de Aceptación (Gherkin):**
  - **CA-1 (Registro Exitoso):**  
    *Dado que* el bibliotecario ingresa un identificador válido no registrado, el nombre completo y la nacionalidad del autor,  
    *Cuando* confirma el registro,  
    *Entonces* el sistema almacena al autor en la lista general y muestra `"Autor registrado correctamente"`.
  - **CA-2 (Identificación Insuficiente):**  
    *Dado que* el bibliotecario intenta registrar un autor dejando el identificador o el nombre en blanco,  
    *Cuando* presiona confirmar,  
    *Entonces* el sistema detiene el proceso y muestra `"Identificación mínima insuficiente"`.
  - **CA-3 (Identificador Duplicado - RN-02):**  
    *Dado que* el bibliotecario ingresa un código de autor ya existente en el sistema,  
    *Cuando* intenta guardar,  
    *Entonces* el sistema impide la duplicación y emite `"Este identificador ya se encuentra registrado para otro autor"`.

---

#### 🟢 HU-03: Registrar Usuarios
- **Como:** Bibliotecario.
- **Quiero:** Dar de alta a un usuario registrando su número de documento de identidad, nombre completo y número de teléfono.
- **Para:** Habilitarlo en el sistema para que pueda solicitar préstamos bibliotecarios.
- **Criterios de Aceptación (Gherkin):**
  - **CA-1 (Registro Exitoso):**  
    *Dado que* el bibliotecario introduce un documento no registrado, nombre y teléfono válidos,  
    *Cuando* confirma la creación del usuario,  
    *Entonces* el sistema lo guarda con el estado `"Activo"` (`activo = true`) y notifica `"Usuario registrado exitosamente"`.
  - **CA-2 (Campos Vacíos):**  
    *Dado que* se omite cualquiera de los datos del usuario,  
    *Cuando* se intenta guardar,  
    *Entonces* el sistema emite la alerta `"Campo obligatorio"`.
  - **CA-3 (Documento Duplicado - RN-03):**  
    *Dado que* el documento de identidad ingresado ya se encuentra asignado a otro usuario registrado,  
    *Cuando* se procesa el alta,  
    *Entonces* el sistema bloquea el guardado y muestra `"Este documento ya se encuentra registrado"`.
  - **CA-4 (Habilitación e Inhabilitación de Usuario - RN-04):**  
    *Dado que* un usuario está registrado en el sistema,  
    *Cuando* el bibliotecario cambia su estado entre `"Activo"` (`activo = true`) e `"Inactivo"` (`activo = false`),  
    *Entonces* el sistema actualiza su estado para habilitar o restringir la solicitud de nuevos préstamos.

---

#### 🟢 HU-04: Consultar Disponibilidad de Libros
- **Como:** Bibliotecario.
- **Quiero:** Verificar el estado de disponibilidad física de un libro mediante su ID o título.
- **Para:** Conocer al instante si el ejemplar puede prestarse de inmediato.
- **Criterios de Aceptación (Gherkin):**
  - **CA-1 (Ejemplar en Anaquel):**  
    *Dado que* el bibliotecario consulta un libro cuyo estado es `disponible == true`,  
    *Cuando* el sistema procesa la consulta,  
    *Entonces* muestra el estado `"Disponible"` junto con los detalles del ejemplar.
  - **CA-2 (Ejemplar en Préstamo):**  
    *Dado que* el libro consultado se encuentra actualmente prestado (`disponible == false`),  
    *Cuando* se evalúa su estado,  
    *Entonces* el sistema muestra `"No disponible (En Préstamo)"` e indica la fecha límite de devolución esperada.
  - **CA-3 (Libro No Existente):**  
    *Dado que* se ingresa un código o título que no existe en el catálogo,  
    *Cuando* se efectúa la búsqueda,  
    *Entonces* el sistema devuelve el mensaje `"Libro no encontrado en el inventario"`.

---

#### 🟢 HU-05: Prestar Libros
- **Como:** Bibliotecario.
- **Quiero:** Generar un préstamo asignando un libro disponible a un usuario activo, definiendo los días de plazo.
- **Para:** Formalizar la salida del material y garantizar la fecha límite de retorno.
- **Criterios de Aceptación (Gherkin):**
  - **CA-1 (Préstamo Exitoso):**  
    *Dado que* el bibliotecario selecciona a un usuario con estado `"Activo"` y un libro con estado `"Disponible"`,  
    *Cuando* se confirman los días de préstamo,  
    *Entonces* el estado del libro cambia a `"No disponible"` (`false`), se genera un registro de préstamo con fecha límite y se notifica `"Préstamo registrado exitosamente"`.
  - **CA-2 (Usuario Inactivo o Inhabilitado - RN-04):**  
    *Dado que* el usuario seleccionado figura inactivo en el sistema (`activo == false`),  
    *Cuando* se intenta generar el préstamo,  
    *Entonces* el sistema rechaza la solicitud y emite `"Usuario no habilitado para préstamos. Estado actual: INACTIVO"`.
  - **CA-3 (Libro No Disponible):**  
    *Dado que* el libro seleccionado ya figura como prestado,  
    *Cuando* se solicita el préstamo,  
    *Entonces* el sistema impide la operación con el mensaje `"El libro seleccionado no cuenta con existencias disponibles para préstamo"`.

---

#### 🟢 HU-06: Registrar Devoluciones
- **Como:** Bibliotecario.
- **Quiero:** Registrar el reintegro físico de un libro prestado mediante el ID del préstamo o del libro.
- **Para:** Liberar el ejemplar devolviéndolo a disponibilidad general.
- **Criterios de Aceptación (Gherkin):**
  - **CA-1 (Devolución a Tiempo):**  
    *Dado que* existe un préstamo activo para el ejemplar y la devolución se efectúa en o antes de la fecha límite,  
    *Cuando* el bibliotecario registra la devolución,  
    *Entonces* el préstamo pasa a estado `"Devuelto"`, el libro vuelve a estar `"Disponible"` y se muestra `"Devolución registrada a tiempo"`.
  - **CA-2 (Devolución con Retraso):**  
    *Dado que* la fecha de devolución es posterior a la fecha límite acordada,  
    *Cuando* se asienta el reintegro,  
    *Entonces* el libro se libera a `"Disponible"`, el préstamo se cierra con estado `"OVERDUE"` y el sistema emite la advertencia `"Devolución registrada con retraso"`.
  - **CA-3 (Préstamo Inexistente):**  
    *Dado que* se ingresa un identificador de préstamo no registrado o ya finalizado,  
    *Cuando* se intenta procesar,  
    *Entonces* el sistema indica `"No existe un préstamo activo para este libro"`.

---

#### 🟢 HU-07: Buscar Libros
- **Como:** Bibliotecario.
- **Quiero:** Buscar libros ingresando texto coincidente con el título, nombre de autor o ISBN.
- **Para:** Localizar rápidamente la información de un ejemplar sin recorrer manualmente el catálogo.
- **Criterios de Aceptación (Gherkin):**
  - **CA-1 (Búsqueda con Coincidencias):**  
    *Dado que* existen libros activos (`is_deleted = false`) cuyo título, nombre de autor o ISBN contienen el texto ingresado,  
    *Cuando* se ejecuta la búsqueda,  
    *Entonces* el sistema lista en consola todos los registros coincidentes.
  - **CA-2 (Sin Coincidencias):**  
    *Dado que* ningún registro del catálogo coincide con el criterio ingresado,  
    *Cuando* culmina la búsqueda,  
    *Entonces* el sistema presenta el mensaje `"No encontrado"`.

---

#### 🟢 HU-08: Editar y Eliminar Registros
- **Como:** Bibliotecario.
- **Quiero:** Modificar los datos de un libro o darlo de baja del sistema cuando esté deteriorado o extraviado.
- **Para:** Mantener la información del catálogo veraz y depurada.
- **Criterios de Aceptación (Gherkin):**
  - **CA-1 (Modificación Exitosa):**  
    *Dado que* el bibliotecario ingresa el ID de un libro existente y suministra los nuevos valores,  
    *Cuando* confirma la actualización,  
    *Entonces* el sistema guarda los cambios y muestra `"Libro actualizado correctamente"`.
  - **CA-2 (Baja Lógica de Ejemplar):**  
    *Dado que* el libro a dar de baja cuenta con estado `"Disponible"` (`is_available == true` y sin préstamos activos),  
    *Cuando* el bibliotecario confirma la baja del ejemplar,  
    *Entonces* el libro se marca internamente como inactivo (`is_deleted = true`), desaparece del catálogo activo y se muestra `"Libro dado de baja del catálogo exitosamente"`. El historial de préstamos del ejemplar se conserva para auditoría.
  - **CA-3 (Bloqueo de Eliminación por Préstamo Activo - RN-05):**  
    *Dado que* el libro que se pretende eliminar se encuentra en calidad de `"No disponible"` (prestado en curso),  
    *Cuando* se intenta ejecutar la eliminación,  
    *Entonces* el sistema deniega estrictamente la acción y muestra `"No se puede eliminar un libro que tiene un préstamo activo"`.
  - **CA-4 (Campo Obligatorio Vacío al Editar):**  
    *Dado que* el bibliotecario está editando un libro y borra un campo obligatorio (por ejemplo, el título),  
    *Cuando* intenta guardar los cambios,  
    *Entonces* el sistema rechaza la actualización y muestra `"Campo obligatorio"`.

---

### 4.2. Historias Complementarias Fuera del Alcance del MVP (Sprints Futuros)

| Código | Prioridad MoSCoW | Historia de Usuario | Justificación de Postergación |
| :---: | :---: | :--- | :--- |
| **HU-09** | **Should Have (Incluida en MVP)** | **Ver Listado de Préstamos Activos:** Pantalla consolidadora de todos los préstamos vigentes ordenados por proximidad a vencer. | Se incorpora en el Menú Opción 9 (Reportes y Alertas de Vencimiento) para dar visibilidad operativa al bibliotecario. |
| **HU-10** | **Could Have** | **Penalizaciones por Retraso:** Imposición formal de multas o bloqueos automáticos en el perfil del usuario ante entregas tardías. | Requiere un módulo de auditoría de usuarios y reglas de cobro que exceden la complejidad del MVP. |
| **HU-11** | **Won't Have** | **Notificaciones Automáticas por Email:** Envío de recordatorios previos al vencimiento. | Requiere integración con servidor SMTP e infraestructura de red externa. |
| **HU-12** | **Won't Have** | **Sistema de Autenticación Multirrol (Login):** Control de acceso por credenciales para administradores, bibliotecarios y lectores. | El MVP asume operación local centralizada por un único bibliotecario de turno. |
| **HU-13** | **Won't Have** | **Lectura Óptica de Códigos de Barras:** Escaneo por hardware de códigos en libros y carnés. | Depende de hardware periférico externo incompatible con las restricciones de desarrollo en consola básica. |
| **HU-14** | **Won't Have** | **Gestión de Múltiples Ejemplares por ISBN:** Registro de varias copias físicas de una misma obra, cada una con su propio estado de disponibilidad. | El MVP fija la relación 1 ISBN = 1 ejemplar; manejar varias copias exige separar obra y ejemplar en el modelo de datos. |

### 4.3. Detalle de las Historias Complementarias (HU-09 a HU-14)

---

#### 🟡 HU-09: Ver Listado de Préstamos Activos (Should Have)
- **Como:** Bibliotecario.
- **Quiero:** Ver una pantalla con todos los libros que actualmente están fuera de la biblioteca y quién los tiene.
- **Para:** Llevar un control general sin tener que revisar usuario por usuario.
- **Criterios de Aceptación (Gherkin):**
  - **CA-1 (Visualización Correcta):**  
    *Dado que* existen préstamos en curso,  
    *Cuando* el bibliotecario entra al módulo de préstamos,  
    *Entonces* el sistema muestra una tabla con el título del libro, el nombre del usuario, la fecha de préstamo y la fecha límite de devolución.
  - **CA-2 (Lista Vacía):**  
    *Dado que* todos los libros están disponibles,  
    *Cuando* el bibliotecario entra al módulo de préstamos,  
    *Entonces* el sistema muestra el mensaje `"No hay préstamos activos en este momento"`.
  - **CA-3 (Orden por Vencimiento):**  
    *Dado que* hay varios préstamos activos,  
    *Cuando* se muestra el listado,  
    *Entonces* el sistema los ordena automáticamente, primero los que tienen la fecha límite más próxima a vencer.

---

#### 🟠 HU-10: Penalizaciones por Retraso (Could Have)
- **Como:** Bibliotecario.
- **Quiero:** Marcar a un usuario con una falta o multa si devuelve un libro después de la fecha límite.
- **Para:** Llevar un historial del buen o mal comportamiento de los usuarios.
- **Criterios de Aceptación (Gherkin):**
  - **CA-1 (Asignación de Penalización):**  
    *Dado que* un usuario devuelve un libro después de la fecha límite,  
    *Cuando* se registra la devolución,  
    *Entonces* el sistema suma una falta al perfil del usuario y muestra `"Devolución registrada con retraso. Penalización aplicada"`.
  - **CA-2 (Devolución a Tiempo):**  
    *Dado que* el usuario devuelve el libro en o antes de la fecha límite,  
    *Cuando* se registra la devolución,  
    *Entonces* el libro queda disponible sin alterar el contador de faltas.
  - **CA-3 (Historial Visible):**  
    *Dado que* el bibliotecario revisa a un usuario específico,  
    *Cuando* entra a su perfil,  
    *Entonces* el sistema muestra un contador con el total de penalizaciones.

---

#### 🔴 HU-11: Notificaciones Automáticas por Email (Won't Have)
- **Como:** Bibliotecario.
- **Quiero:** Que el sistema envíe un correo electrónico automático a los usuarios cuando se acerque su fecha de devolución.
- **Para:** Reducir la cantidad de préstamos atrasados.

#### 🔴 HU-12: Sistema de Autenticación Multirrol (Won't Have)
- **Como:** Administrador del sistema.
- **Quiero:** Un módulo de autenticación con contraseñas y distintos roles (Bibliotecario, Lector).
- **Para:** Proteger la información y restringir los accesos según el cargo.

#### 🔴 HU-13: Lectura Óptica de Códigos de Barras (Won't Have)
- **Como:** Bibliotecario.
- **Quiero:** Escanear el código de barras físico del libro y del carné del usuario.
- **Para:** Registrar los préstamos y devoluciones de forma instantánea, sin digitar datos.

#### 🔴 HU-14: Gestión de Múltiples Ejemplares por ISBN (Won't Have)
- **Como:** Bibliotecario.
- **Quiero:** Registrar varias copias físicas de una misma obra (mismo ISBN), cada una con su propio estado de disponibilidad.
- **Para:** Prestar una copia aunque otra del mismo título ya esté prestada.

---

## 5. Matriz de Priorización MoSCoW

| Prioridad | Historias Incluidas | Estado en MVP (Sprint 1) | Justificación Técnica de Selección |
| :---: | :---: | :---: | :--- |
| **Must Have** | HU-01 a HU-08 | **SÍ (100% Requerido)** | Constituyen el núcleo funcional indivisible del sistema: garantizan la creación de datos maestros (libros, autores, usuarios), el control de salidas y entradas (préstamos y devoluciones) y la integridad referencial en base de datos. Sin ellas el negocio no puede operar. |
| **Should Have** | HU-09 | **SÍ (Incluida en Menú Opción 9)** | Reportería rápida y alertas de préstamos activos/vencidos para monitoreo preventivo del bibliotecario. |
| **Could Have** | HU-10 | **NO** | Control de sanciones disciplinarias complementario; el registro transaccional ya deja constancia del retraso en HU-06. |
| **Won't Have** | HU-11 a HU-14 | **NO** | Componentes con dependencias de red, seguridad multisesión, hardware periférico y copias múltiples por ISBN, fuera de la arquitectura inicial. |

---

## 6. Especificación de la Interfaz de Consola (Manual de Usuario del Menú CLI)

El sistema presenta una navegación jerárquica limpia, orientada a eventos mediante teclado, cubriendo la totalidad de historias del MVP (HU-01 a HU-08):

```text
==================================================
        SISTEMA DE BIBLIOTECA DIGITAL (MVP)
==================================================
1. Registrar nuevo libro
2. Registrar nuevo autor
3. Registrar nuevo usuario prestatario
4. Buscar libro por ID
5. Buscar libros por Título, Autor o ISBN
6. Modificar libro existente
7. Dar de baja libro del catálogo (Baja lógica)
8. Gestión de Préstamos y Devoluciones
9. Módulo de reportes rápidos
0. Salir del sistema
==================================================
Seleccione una opción: 
```

- **Opción 1 (HU-01):** Solicita `Título, Identificador o búsqueda de Autor, Año de Publicación, ISBN y Categoría` (el `ID` lo asigna el sistema vía `AUTO_INCREMENT`). Asigna `is_available = true` y `is_deleted = false`.
- **Opción 2 (HU-02):** Solicita `Identificador normalizado (ISNI/ORCID), Nombre completo y Nacionalidad`. Registra al autor en el catálogo maestro.
- **Opción 3 (HU-03):** Solicita `Documento de identidad, Nombre completo y Teléfono`. Da de alta al prestatario con estado inicial `activo = true`, y permite consultar o cambiar su estado (habilitar/inhabilitar según `RN-04`).
- **Opción 4 (HU-04):** Solicita el ID numérico o título y muestra la ficha completa del ejemplar junto a los datos del autor asociado y su estado de disponibilidad (incluyendo fecha límite si está prestado).
- **Opción 5 (HU-07):** Búsqueda abierta por coincidencia parcial de texto en título, nombre del autor o código ISBN.
- **Opción 6 (HU-08):** Permite modificar título, autor o categoría manteniendo inalterados el ID base y el ISBN.
- **Opción 7 (HU-08):** Solicita ID del libro. Valida que cuente con estado "Disponible" (`is_available = true` y sin préstamos activos) y ejecuta la **baja lógica** (`is_deleted = true`), conservando el historial transaccional para auditoría.
- **Opción 8 (HU-05 / HU-06):** Despliega el submenú transaccional directo: `1. Realizar Préstamo | 2. Registrar Devolución | 3. Consultar Disponibilidad | 0. Volver`.
- **Opción 9 (HU-09):** Despliega submenú de reportes: `1. Listado General Activo | 2. Sólo Disponibles | 3. Préstamos en Curso y Vencidos | 0. Volver`.
- **Opción 0:** Cierra ordenadamente la aplicación liberando la conexión a base de datos y recursos de consola.
