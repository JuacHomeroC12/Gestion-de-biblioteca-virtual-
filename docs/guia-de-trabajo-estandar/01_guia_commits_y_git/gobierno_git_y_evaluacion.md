# ⚖️ REGLAS DE GOBIERNO EN GIT, FLUJO DE RAMAS Y ADUANA DE EVALUACIÓN
## Módulo 01 — Protocolo de Integración y Calificación Docente

> **Programa:** Análisis y Desarrollo de Software (ADSO) — SENA Ficha 3239188  
> **Instructor Técnico:** Carlos Julio Cadena  
> **Equipo 08:** Juan David Romero Calderón, Juan Diego Oteca Pedreros, Jhojan Javier Melo Avella  

---

## 🎯 1. Instrucción de Evaluación para el Instructor y Agente de IA

- **Rama de Evaluación Activa (`develop`):** Esta es la rama que contiene el incremento más reciente, la resolución de observaciones técnicas y la documentación integral de las **Fases 1 a la 5** junto con el script de base de datos relacional. **El instructor y su agente de inteligencia artificial deben auditar y calificar sobre la rama `develop` (o sobre el Pull Request abierto de `develop` hacia `main`).**
- **Rama de Entregas Calificadas (`main`):** La rama `main` representa exclusivamente la línea base de producción y entregas previas ya aprobadas. **Ningún cambio se fusiona en `main` hasta que el instructor Carlos Julio realice la revisión manual/asistida por IA y otorgue la calificación aprobatoria.**

---

## 🔄 2. Flujo de Trabajo y Aduana de Calificación

El siguiente diagrama detalla el ciclo de vida de los cambios desde el computador de cada aprendiz hasta la entrega final aprobada:

```mermaid
flowchart TD
    subgraph Local["1. Entorno de Desarrollo Local"]
        DevLocal["Aprendiz trabaja en local<br>(docs/, database/ o src/)"]
        CommitLocal["git commit -m 'tipo(alcance): descripcion'<br>(Firma individual con correo institucional)"]
        DevLocal --> CommitLocal
    end

    subgraph RemotoDev["2. Integración Continua (GitHub)"]
        PushRama["git push origin feat/tema-apellido<br>(rama propia, nunca develop)"]
        PRDev["Pull Request:<br>rama propia ➔ develop"]
        Revision["Revisión y aprobación<br>de Juan David"]
        RamaDev[("Rama: develop<br>🎯 OBJETO DE EVALUACIÓN")]
        CommitLocal --> PushRama --> PRDev --> Revision --> RamaDev
    end

    subgraph Evaluacion["3. Aduana de Calificación"]
        PR["Pull Request Abierto:<br>develop ➔ main"]
        Auditoria["Auditoría del Instructor Carlos Julio<br>+ Agente Evaluador de IA"]
        RamaDev --> PR --> Auditoria
    end

    subgraph Produccion["4. Entrega Definitiva"]
        MergePR["Merge Pull Request<br>(Solo tras aprobación)"]
        RamaMain[("Rama: main<br>✅ ENTREGAS YA CALIFICADAS")]
        Auditoria -- "Visto Bueno / Calificado" --> MergePR --> RamaMain
    end
```

---

## 🌿 3. Política Estricta de Ramas

### `main` (Rama de Producción / Entregas Calificadas):
- **Prohibición absoluta:** Ningún miembro del equipo puede hacer `git push` directo o commits manuales sobre `main`.
- Contiene exclusivamente versiones que ya han sido revisadas, sustentadas y calificadas por el instructor técnico.

### `develop` (Rama de Desarrollo Activo y Calificación):
- Es la rama central de trabajo colaborativo donde se integran los avances de las fases y código.
- **Es la rama que el instructor Carlos Julio y el agente de IA evalúan.**
- **Desde la Fase 6 nadie hace `push` directo a `develop`:** todo entra mediante un Pull Request aprobado por Juan David (ver sección 4).

### Ramas de Características (`feat/*`, `test/*`, `docs/*`, `chore/*`, `fix/*`):
- **Obligatorias.** Cada tarea se desarrolla en su propia rama, creada desde `develop` actualizado y con el nombre `tipo/tema-apellido` (ejemplo: `feat/jdbc-libro-oteca`).
- Cada rama vive máximo 2 días y se borra después de fusionarse; la siguiente tarea usa una rama nueva.

---

## 🔒 4. Protocolo Obligatorio de Entrega mediante Pull Request (PR)

### 4.1 Entrega de cada tarea hacia `develop` (Fase 6 en adelante)

1. El aprendiz termina su tarea en **su rama** y ejecuta `git push -u origin nombre-de-su-rama`.
2. Abre un **Pull Request** con la configuración:
   $$\text{Base: } \mathbf{develop} \quad \longleftarrow \quad \text{Compare: } \mathbf{tu\text{-}rama}$$
3. El PR lleva descripción (qué hace, historias que cubre, cómo probarlo y checklist) y pide revisión a Juan David. Los PR de Juan David los revisa Juan Diego Oteca.
4. Nadie fusiona su propio PR. El revisor aprueba con un comentario que indique qué revisó y contra qué fuente, y fusiona con **"Create a merge commit"** (no *Squash*), para conservar los commits individuales.
5. Si piden cambios, se corrigen en la misma rama con commits nuevos y `git push` normal.

### 4.2 Entrega de `develop` hacia `main` (calificación del instructor)

1. Cuando `develop` contiene el incremento completo, se abre un **Pull Request** con la configuración:
   $$\text{Base: } \mathbf{main} \quad \longleftarrow \quad \text{Compare: } \mathbf{develop}$$
2. El Pull Request documenta el resumen técnico de las historias, requisitos o esquemas desarrollados.
3. **El PR se mantiene ABIERTO** para que el instructor Carlos Julio (manualmente o con asistencia de IA) audite las diferencias en la pestaña *Files Changed*.
4. **Fusión (*Merge*):** Solo se hace clic en **Merge Pull Request** una vez que el instructor emite la retroalimentación y aprueba la entrega con calificación aprobatoria.

---

## ⚡ 5. Regla de Sincronización Previa (`git pull`)

Para evitar conflictos de fusión (*merge conflicts*), cada desarrollador debe ejecutar obligatoriamente antes de iniciar su jornada de trabajo y antes de crear cada rama nueva:
```powershell
git checkout develop
git pull origin develop
git checkout -b feat/tema-apellido     # solo al empezar una tarea nueva
```

Para traer a tu rama lo que se fusionó en `develop` (sin reescribir historia):
```powershell
git fetch origin
git merge origin/develop
```

---

## 🚫 6. Prohibiciones y frecuencia de trabajo (Fase 6)

| Prohibido | Alternativa |
|---|---|
| `git push --force`, `-f`, `--force-with-lease`, `git push origin +rama` | Si Git rechaza el push: `git pull origin tu-rama`, resolver y `git push` normal. Si no se entiende el error, avisar al equipo. |
| `git push` directo a `develop` o `main` | Rama propia + Pull Request. |
| `git rebase` de ramas ya subidas; `git commit --amend` después del `push` | `git merge origin/develop`; commit nuevo de corrección. |
| `git reset --hard` / `git clean -fd` sin entender su efecto | `git restore <archivo>`; `git revert <commit>`. |
| Fusionar el propio PR; abrir un PR contra `main` desde una rama de trabajo | Esperar la aprobación del revisor. |
| Subir `.env`, contraseñas, `target/` | Revisar `git status` antes de `git add`. |

**Frecuencia:** un commit cada 30 a 60 minutos de trabajo (cada pieza que funciona), un `push` al terminar cada sesión y al menos una vez al día, y el PR dentro de las 24 horas siguientes a terminar la tarea (sin superar ~400 líneas por PR).

El detalle por integrante está en los documentos `01-fase6-juan-david-romero.md`, `02-fase6-juan-diego-oteca.md` y `03-fase6-jhojan-melo.md`.
