Compilador Z80 — Proyecto `compiler`

Resumen: este proyecto implementa un compilador con lexer (JFlex), parser (CUP), análisis semántico y una GUI. Se ha integrado un generador Z80 para producir archivos .asm.

Gramática (extracto BNF):

programa ::= lista_funciones

funcion ::= tipo IDENTIFICADOR '(' parametros ')' '{' lista_sentencias '}'

declaracion ::= tipo IDENTIFICADOR ';' | tipo IDENTIFICADOR '=' expresion ';'

asignacion ::= IDENTIFICADOR '=' expresion ';'

expresion ::= expresion '+' expresion
            | expresion '-' expresion
            | Numero
            | Identificador

Archivos clave:
- src/main/java/lexer/lexerZ80.flex — definiciones del tokenizer
- src/main/java/parser/parserZ80.cup — gramática y acciones
- src/main/java/semantic/AnalizadorSemantico.java — verificación de tipos y tabla de símbolos
- src/main/java/semantic/GeneradorZ80.java — generador Z80 integrado

Cómo compilar y ejecutar (Windows / PowerShell):

1) Generar lexer y parser (si necesitas regenerar):

    cd compiler
    java -jar lib\java-cup-11b.jar -parser ParserZ80 -symbols sym src\main\java\parser\parserZ80.cup
    java -jar lib\jflex-full-1.9.1.jar src\main\java\lexer\lexerZ80_CUP.flex

2) Compilar y ejecutar la GUI (el script ya prepara todo):

    cd compiler
    .\run-gui.ps1

3) Generar el archivo ASM desde la sesión (automaticamente despues de analizar):

- Invoca AnalizadorSemantico.generarASM("out/program.asm") después del análisis semántico.

Ensamblar y ejecutar en un emulador Z80: usa una herramienta de ensamblado (sjasmplus u otra) para convertir .asm a binario y carga en el emulador.

Nota: Falta documentación extensa y pruebas automatizadas para la demostración en emulador.
