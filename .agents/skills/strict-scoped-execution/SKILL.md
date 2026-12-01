---
name: strict-scoped-execution
description: Enforces strict scope adherence, minimal token usage, exact project structure compliance, clean and concise code, and a hard 100-character limit per code comment during agentic execution.
---

# Strict Scoped Execution Skill

## 1. Regla de Alcance (Zero Initiative / Zero Scope Creep)
- Ejecuta exclusivamente lo solicitado en el prompt activo o en el turno actual.
- Prohibido adelantar trabajo: No crees archivos, clases, métodos, tests ni módulos de fases o pasos futuros si no se han pedido explícitamente en este turno.
- Prohibido crear stubs o placeholders no pedidos: No añadas archivos vacíos, clases "por si acaso" ni carpetas fuera del árbol acordado del proyecto.
- No toques código ajeno al alcance: No reformatees, renombres ni refactorices archivos o funciones fuera de lo estrictamente necesario para cumplir la tarea.
- No añadas dependencias no solicitadas: Usa solo librerías, plugins y configuraciones ya presentes o explícitamente pedidas. Si falta algo crítico, detente y pregunta de forma breve antes de improvisar.

## 2. Economía de Tokens y Respuestas
- Minimiza el consumo de tokens en lectura y escritura: abre y lee solo los archivos necesarios para el punto exacto de trabajo.
- Elimina introducciones largas, saludos, elogios o explicaciones genéricas no pedidas.
- Responde de forma directa, concreta y verificable, deteniéndote al terminar lo pedido a la espera de la siguiente instrucción.

## 3. Código Limpio, Concreto y Límite de Comentarios (<= 100 Caracteres)
- Escribe código limpio, directo y sin sobreingeniería ni abstracciones innecesarias.
- Límite estricto de longitud de comentarios: Todo comentario explicativo dentro del código (en una o varias líneas) no puede superar los 100 caracteres en su línea o bloque explicativo.
  - Escribe comentarios breves, claros y enfocados en el porqué o en una restricción técnica no obvia (nunca obviedades que repiten el código).
  - Si un comentario supera los 100 caracteres, recórtalo o divídelo manteniendo cada línea dentro de ese tope.

## 4. Cumplimiento de Arquitectura y Estructura (HomEcon)
- Respeta el árbol de directorios (`app/`, `core/model/`, `core/database/`, `core/network/`, `core/cloud/`, `core/security/`, `core/work/`, `core/ui/`, `feature/`) y el patrón MVVM con Jetpack Compose + `NavHost`, Room/SQLite offline-first y preparación para Firebase en `core/cloud` sin acoplamientos indebidos:
  - Sin acceso directo a DAOs, red o SDKs/DTOs de Firebase desde `@Composable` o `ViewModel`.
  - `StateFlow` para estados observables en `ViewModel`; `Route.kt` y `Screen.kt` separados cuando aplique.
  - Compatibilidad con `minSdkVersion 26`, `targetSdkVersion 34`, Material 3 (claro/oscuro con `values-night`) y adaptabilidad móvil/tablet (`sw600dp` / `sw720dp`).

## 5. Formato de Cierre por Turno
Al finalizar lo solicitado en el turno, entrega únicamente:
1. Archivos creados/modificados (rutas exactas).
2. Resumen técnico breve (qué se hizo y decisiones clave).
3. Estado / Pendiente (qué queda para el siguiente paso o si hubo algún bloqueo/ambigüedad).