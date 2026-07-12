<p align="center">
<img src="docs/images/banner.png" width="100%">
</p>

<h1 align="center">
SnakeLang Compiler
</h1>

<p align="center">

Compilador desarrollado en Java que implementa el proceso completo de compilación para el lenguaje SnakeLang, desde el análisis léxico hasta la generación de código ensamblador Z80 compatible con WinAPE.

</p>

---

## 📑 Contenido

- [📖 Descripción](#-descripción)
- [🎯 Objetivos](#-objetivos)
- [✨ Características principales](#-características-principales)
- [🏗 Arquitectura del compilador](#-arquitectura-del-compilador)
- [⚙ Tecnologías utilizadas](#-tecnologías-utilizadas)
- [📂 Estructura del proyecto](#-estructura-del-proyecto)
- [🔄 Flujo de compilación](#-flujo-de-compilación)
- [💻 Ejemplo de compilación](#-ejemplo-de-compilación)
- [📊 Resultados obtenidos](#-resultados-obtenidos)
- [🧪 Casos de prueba](#-casos-de-prueba)
- [👥 Integrantes](#-integrantes-del-equipo)
- [🚀 Trabajos futuros](#-trabajos-futuros)
- [📄 Licencia](#-licencia)

---

# 🚀 Instalación y ejecución

## Requisitos

Antes de ejecutar el proyecto es necesario tener instalado:

- Java JDK 17 o superior
- Apache Maven
- Git (opcional)
- WinAPE (opcional, para probar el código ensamblador generado)

---

## Clonar el repositorio

```bash
git clone https://github.com/miltoncoaquira/CompiladorZ80.git
```

---

## Acceder al proyecto

```bash
cd CompiladorZ80/compiler
```

---

## Compilar el proyecto

```bash
mvn clean install
```

---

## Ejecutar la interfaz gráfica

En PowerShell:

```powershell
.\run-gui.ps1
```

O directamente desde Visual Studio Code ejecutando el script `run-gui.ps1`.

---

# 🚀 Guía rápida de uso

Una vez iniciada la aplicación, el proceso de compilación se realiza siguiendo los siguientes pasos:

1. Escribir el programa en SnakeLang en el editor.
2. Presionar el botón **Analizar**.
3. Revisar los tokens generados por el analizador léxico.
4. Verificar el análisis sintáctico y semántico.
5. Consultar el Código Intermedio (TAC) generado.
6. Generar automáticamente el archivo `program.asm`.
7. Abrir el archivo `.asm` en WinAPE para ensamblarlo y ejecutarlo.

---

# 📖 Descripción

SnakeLang Compiler es un compilador desarrollado completamente en Java cuyo propósito es traducir programas escritos en el lenguaje **SnakeLang** hacia código ensamblador del procesador **Z80**.

El proyecto implementa las principales etapas de compilación utilizadas por los compiladores modernos:

- Análisis Léxico
- Análisis Sintáctico
- Construcción del Árbol de Sintaxis Abstracta (AST)
- Análisis Semántico
- Generación de Código Intermedio (TAC)
- Generación de Código Ensamblador Z80

El código ensamblador generado puede ensamblarse y ejecutarse mediante el emulador **WinAPE**, permitiendo comprobar el correcto funcionamiento del proceso completo de compilación.

---

# 🎯 Objetivos

## Objetivo General

Diseñar e implementar un compilador completo para el lenguaje SnakeLang, capaz de validar programas fuente y generar código ensamblador Z80 ejecutable.

## Objetivos Específicos

- Diseñar la gramática del lenguaje.
- Implementar el análisis léxico utilizando JFlex.
- Implementar el análisis sintáctico mediante Java CUP.
- Construir el Árbol de Sintaxis Abstracta (AST).
- Desarrollar un analizador semántico basado en tabla de símbolos.
- Implementar la generación de código intermedio (TAC).
- Traducir el código intermedio hacia lenguaje ensamblador Z80.
- Ejecutar el código generado utilizando WinAPE.

---

# ✨ Características principales

| Característica | Estado |
|:----------------|:------:|
| ✅ Análisis Léxico (JFlex) | ✔️ |
| ✅ Análisis Sintáctico (Java CUP) | ✔️ |
| ✅ Árbol de Sintaxis Abstracta (AST) | ✔️ |
| ✅ Tabla de Símbolos | ✔️ |
| ✅ Análisis Semántico | ✔️ |
| ✅ Verificación de Tipos | ✔️ |
| ✅ Control de Scope | ✔️ |
| ✅ Verificación de Variables | ✔️ |
| ✅ Verificación de Funciones | ✔️ |
| ✅ Código Inalcanzable | ✔️ |
| ✅ Generación de Código Intermedio (TAC) | ✔️ |
| ✅ Generación de Código Ensamblador Z80 | ✔️ |
| ✅ Compatibilidad con WinAPE | ✔️ |
| ✅ Interfaz gráfica (Swing) | ✔️ |

---

# 🏗 Arquitectura del compilador

El compilador sigue una arquitectura clásica basada en múltiples etapas, donde la salida de cada fase constituye la entrada de la siguiente.

```text
               Código SnakeLang
                       │
                       ▼
          ┌─────────────────────┐
          │  Análisis Léxico    │
          └─────────────────────┘
                       │
                       ▼
          ┌─────────────────────┐
          │ Análisis Sintáctico │
          └─────────────────────┘
                       │
                       ▼
          ┌─────────────────────┐
          │        AST          │
          └─────────────────────┘
                       │
                       ▼
          ┌─────────────────────┐
          │ Análisis Semántico  │
          └─────────────────────┘
                       │
                       ▼
          ┌─────────────────────┐
          │ Código Intermedio   │
          │       (TAC)         │
          └─────────────────────┘
                       │
                       ▼
          ┌─────────────────────┐
          │ Backend Z80         │
          └─────────────────────┘
                       │
                       ▼
             Código Ensamblador
                       │
                       ▼
                  WinAPE Z80
```

Cada una de estas etapas fue implementada de manera modular para facilitar el mantenimiento, la escalabilidad y futuras mejoras del compilador.

---

# ⚙ Tecnologías utilizadas

| Tecnología | Uso dentro del proyecto |
|------------|-------------------------|
| Java 17 | Desarrollo del compilador |
| Maven | Gestión del proyecto y dependencias |
| JFlex | Generación del analizador léxico |
| Java CUP | Generación del analizador sintáctico |
| Swing | Desarrollo de la interfaz gráfica |
| Git | Control de versiones |
| GitHub | Gestión del repositorio |
| WinAPE | Ensamblado y ejecución del código Z80 |
| Z80 Assembly | Lenguaje objetivo generado |

---

# 📂 Estructura del proyecto

La organización del proyecto fue diseñada siguiendo una arquitectura modular, donde cada paquete representa una etapa específica del proceso de compilación.

```text
compiler/
│
├── src/
│   └── main/
│       └── java/
│
│           ├── ast/
│           │     Árbol de Sintaxis Abstracta (AST)
│           │
│           ├── ir/
│           │     Generación del Código Intermedio (TAC)
│           │
│           ├── lexer/
│           │     Analizador Léxico (JFlex)
│           │
│           ├── parser/
│           │     Analizador Sintáctico (Java CUP)
│           │
│           ├── semantic/
│           │     Tabla de Símbolos, AST y Backend Z80
│           │
│           └── prueba/
│                 Interfaz gráfica del compilador
│
├── lib/
│
├── pom.xml
│
└── README.md
```

### Descripción de los módulos

| Módulo | Responsabilidad |
|---------|-----------------|
| **lexer** | Convierte el código fuente en una secuencia de tokens. |
| **parser** | Analiza la estructura gramatical del programa y valida la sintaxis. |
| **ast** | Construye el Árbol de Sintaxis Abstracta utilizado por las siguientes etapas del compilador. |
| **semantic** | Realiza la validación semántica, administra la tabla de símbolos y genera el código ensamblador Z80. |
| **ir** | Genera el Código Intermedio (Three Address Code - TAC). |
| **prueba** | Contiene la interfaz gráfica desarrollada con Java Swing. |

---

# 🔄 Flujo de compilación

Durante el proceso de compilación, un programa escrito en SnakeLang atraviesa múltiples etapas hasta convertirse en código ensamblador Z80.

```text
Programa SnakeLang
        │
        ▼
Análisis Léxico
        │
        ▼
Lista de Tokens
        │
        ▼
Análisis Sintáctico
        │
        ▼
Árbol de Sintaxis Abstracta (AST)
        │
        ▼
Análisis Semántico
        │
        ▼
Tabla de Símbolos
        │
        ▼
Código Intermedio (TAC)
        │
        ▼
Backend Z80
        │
        ▼
Código Ensamblador (.asm)
        │
        ▼
WinAPE
```

Cada fase transforma la información producida por la etapa anterior hasta obtener un programa completamente traducido al lenguaje ensamblador del procesador Z80.

---

# 💻 Ejemplo de compilación

## Programa SnakeLang

```c
void main(){

    bool a = true;
    bool b = !a;

    print(b);

}
```

---

## Código Intermedio (TAC)

```text
func_main:

alloc a

t1 = true

a = t1

alloc b

t2 = !a

b = t2

param b

t3 = call print,1
```

---

## Código Ensamblador Z80

```asm
ORG &7530

JP func_main

func_main:

LD A,1
LD (tmp_1),A

LD A,(tmp_1)
LD (var_a),A

LD A,(var_a)

XOR 1

LD (tmp_2),A

LD A,(tmp_2)

LD (var_b),A

LD A,(var_b)

CALL func_print

RET
```

Este ejemplo ilustra el proceso completo de traducción realizado por SnakeLang Compiler, desde el código fuente hasta el ensamblador Z80 compatible con WinAPE.

---

# 📸 Resultados obtenidos

A continuación se presentan algunas capturas del funcionamiento del compilador desarrollado.

## Interfaz principal

<p align="center">
<img src="docs/images/compiler_gui.png" width="900">
</p>

---

## Análisis léxico

<p align="center">
<img src="docs/images/compiler_gui(Lexico).png" width="900">
</p>

---

## Análisis sintáctico-semántico

<p align="center">
<img src="docs/images/compiler_gui(Sintactico-Semantico).png" width="900">
</p>

---

## Código Intermedio (TAC)

<p align="center">
<img src="docs/images/compiler_gui(Codigo intermedio (TAC))).png" width="900">
</p>

---

## Código ensamblador ejecutado en WinAPE

<p align="center">
<img src="docs/images/compiler_gui(WinAPE).png" width="900">
</p>

---

# 📊 Resultados obtenidos

Durante el desarrollo del proyecto se logró implementar satisfactoriamente todas las fases principales de un compilador moderno.

Los resultados obtenidos demuestran el correcto funcionamiento de cada módulo desarrollado.

| Etapa | Resultado |
|--------|-----------|
| Análisis Léxico | Se identifican correctamente los tokens del lenguaje. |
| Análisis Sintáctico | Se valida la gramática mediante Java CUP. |
| AST | Se construye el Árbol de Sintaxis Abstracta correctamente. |
| Análisis Semántico | Se detectan errores de tipos, variables, funciones y código inalcanzable. |
| Código Intermedio | Se genera código TAC para cada programa válido. |
| Backend Z80 | Se traduce el TAC hacia lenguaje ensamblador Z80. |
| WinAPE | El código ensamblador puede ensamblarse sin errores y ejecutarse en el emulador. |

Estos resultados permitieron validar que el compilador implementa correctamente el flujo completo de compilación, desde el código fuente hasta el código ensamblador ejecutable.

---

# 🧪 Casos de prueba

Durante el desarrollo del proyecto se realizaron múltiples pruebas para validar el correcto funcionamiento de cada etapa del compilador.

Entre las principales pruebas implementadas se encuentran:

- Declaración de variables.
- Declaración de constantes.
- Asignaciones.
- Expresiones aritméticas.
- Expresiones lógicas.
- Operadores relacionales.
- Sentencias `if`.
- Sentencias `if-else`.
- Ciclos `while`.
- Funciones.
- Llamadas a funciones.
- Sentencias `return`.
- Detección de variables no declaradas.
- Detección de funciones inexistentes.
- Validación de tipos.
- Detección de código inalcanzable.
- Generación de Código Intermedio (TAC).
- Traducción a código ensamblador Z80.

---

# 🚀 Trabajos futuros

Aunque el compilador implementa satisfactoriamente las etapas principales del proceso de compilación, existen diversas mejoras que podrían incorporarse en futuras versiones.

Entre las principales se encuentran:

- Optimización del Código Intermedio (TAC).
- Optimización del código ensamblador generado.
- Incorporación de arreglos y matrices.
- Inclusión de estructuras (`struct`).
- Manejo de memoria dinámica.
- Biblioteca gráfica para el procesador Z80.
- Funciones gráficas como `pixel()`, `line()`, `rectangle()` y `circle()`.
- Incorporación de nuevas instrucciones del procesador Z80.
- Optimización automática de expresiones.
- Soporte para múltiples archivos fuente.

---

# 👥 Integrantes del equipo

El desarrollo de **SnakeLang Compiler** fue realizado de manera colaborativa, distribuyendo las distintas etapas del compilador entre los integrantes del equipo. Cada miembro asumió la responsabilidad principal de uno o más módulos, los cuales posteriormente fueron integrados para obtener la versión final del proyecto (**Release v1.0**).

| Integrante | Responsabilidad principal |
|------------|---------------------------|
| **Álvaro Melendez** | Diseño del lenguaje SnakeLang, definición de la gramática, especificación de tokens y coordinación de la arquitectura general del compilador. |
| **Johan Reyes** | Desarrollo del analizador léxico mediante **JFlex**, reconocimiento de tokens y validación de expresiones léxicas. |
| **Yandira Lopez** | Desarrollo del analizador sintáctico mediante **Java CUP**, implementación de la gramática y recuperación de errores sintácticos. |
| **Milton Coaquira** | Implementación del Árbol de Sintaxis Abstracta (**AST**), generación del Código Intermedio (**Three Address Code - TAC**) y diseño de los visitantes del AST. |
| **Kevin Rivera** | Desarrollo de la tabla de símbolos, control de ámbitos (*scope*), validaciones semánticas y verificación de tipos, variables y funciones. |
| **Jose Arizaga** | Desarrollo del backend del compilador, traducción de TAC a código ensamblador **Z80**, pruebas de ensamblado e integración con el emulador **WinAPE**. |
| **Michael Orosco** | Desarrollo de la interfaz gráfica (**Java Swing**), integración de todos los módulos, pruebas funcionales, control de versiones con **Git/GitHub** y documentación técnica del proyecto. |

El resultado de esta distribución permitió implementar un compilador funcional capaz de realizar el proceso completo de compilación, iniciando desde el análisis léxico del código fuente, pasando por las etapas sintáctica y semántica, la generación de código intermedio (TAC) y finalizando con la producción de código ensamblador Z80 compatible con el emulador WinAPE.

---

# 📄 Licencia

Este proyecto fue desarrollado con fines académicos para el curso de **Lenguajes y Compiladores**.

Su distribución y reutilización con fines educativos está permitida siempre que se cite la fuente correspondiente.

© 2026 — SnakeLang Compiler

---

<div align="center">

Desarrollado para el curso de **Lenguajes y Compiladores**

Universidad Nacional Mayor de San Marcos

Versión **Release v1.0**

2026

</div>