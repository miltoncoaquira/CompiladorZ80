%%

%class LexerZ80
%public
%unicode
%standalone
%line
%column

%{
    private void token(String tipo) {
        System.out.println(
            "TOKEN: " + tipo +
            " | Lexema: " + yytext() +
            " | Fila: " + (yyline + 1) +
            " | Columna: " + (yycolumn + 1)
        );
    }
%}

/* Macros */
LETRA       = [a-zA-Z_]
DIGITO      = [0-9]
DIGITO_NZ   = [1-9]

ID          = {LETRA}({LETRA}|{DIGITO})*

/* Enteros */
ENTERO      = 0|{DIGITO_NZ}{DIGITO}*
ENTERO_ERR  = 0{DIGITO}+

/* Hexadecimal y binario estilo CPC/Z80 */
HEX         = \#[0-9a-fA-F]+
BINARIO     = %[01]+

/* Literales */
CADENA      = \"([^\"\\]|\\.)*\"
CARACTER    = \'([^\'\\]|\\.)\'

ESPACIO     = [ \t\r\n]+

/* Único comentario permitido: ;; comentario */
COMENTARIO  = ";;"[^\r\n]*

%%

/* Espacios y comentarios */
{ESPACIO}       { /* ignorar */ }
{COMENTARIO}    { /* ignorar */ }

/* Palabras reservadas de control */
"return"        { token("RETURN"); }
"if"            { token("IF"); }
"else"          { token("ELSE"); }
"while"         { token("WHILE"); }
"for"           { token("FOR"); }
"break"         { token("BREAK"); }
"continue"      { token("CONTINUE"); }

/* Constantes */
"const"         { token("CONST"); }

/* Tipos estilo C para Z80 / Amstrad CPC */
"u8"            { token("TIPO_U8"); }
"i8"            { token("TIPO_I8"); }
"u16"           { token("TIPO_U16"); }
"i16"           { token("TIPO_I16"); }
"bool"          { token("TIPO_BOOL"); }
"void"          { token("TIPO_VOID"); }
"char"          { token("TIPO_CHAR"); }

/* Booleanos */
"true"          { token("BOOL_TRUE"); }
"false"         { token("BOOL_FALSE"); }

/* Operadores relacionales */
"=="            { token("IGUALDAD"); }
"!="            { token("DIFERENTE"); }
"<="            { token("MENOR_IGUAL"); }
">="            { token("MAYOR_IGUAL"); }
"<"             { token("MENOR"); }
">"             { token("MAYOR"); }

/* Operadores lógicos */
"&&"            { token("AND_LOGICO"); }
"||"            { token("OR_LOGICO"); }
"!"             { token("NOT_LOGICO"); }

/* Asignaciones compuestas largas */
"<<="           { token("ASIG_DESPLAZA_IZQ"); }
">>="           { token("ASIG_DESPLAZA_DER"); }

/* Operadores de desplazamiento */
"<<"            { token("DESPLAZA_IZQ"); }
">>"            { token("DESPLAZA_DER"); }

/* Operadores aritméticos */
"++"            { token("INCREMENTO"); }
"--"            { token("DECREMENTO"); }
"+"             { token("SUMA"); }
"-"             { token("RESTA"); }
"*"             { token("MULTIPLICACION"); }
"/"             { token("DIVISION"); }
"%"             { token("MODULO"); }

/* Operadores bit a bit */
"&"             { token("AND_BIT"); }
"|"             { token("OR_BIT"); }
"^"             { token("XOR_BIT"); }
"~"             { token("NOT_BIT"); }

/* Asignaciones */
"+="            { token("ASIG_SUMA"); }
"-="            { token("ASIG_RESTA"); }
"*="            { token("ASIG_MULT"); }
"/="            { token("ASIG_DIV"); }
"%="            { token("ASIG_MOD"); }
"&="            { token("ASIG_AND_BIT"); }
"|="            { token("ASIG_OR_BIT"); }
"^="            { token("ASIG_XOR_BIT"); }
"="             { token("ASIGNACION"); }

/* Separadores */
"("             { token("PARENTESIS_ABRE"); }
")"             { token("PARENTESIS_CIERRA"); }
"{"             { token("LLAVE_ABRE"); }
"}"             { token("LLAVE_CIERRA"); }
"["             { token("CORCHETE_ABRE"); }
"]"             { token("CORCHETE_CIERRA"); }
";"             { token("PUNTO_COMA"); }
","             { token("COMA"); }
":"             { token("DOS_PUNTOS"); }

/* Errores específicos */
{ENTERO_ERR}    { token("ERROR_ENTERO_CERO_IZQ"); }
\"([^\"\\]|\\.)* { token("ERROR_CADENA_SIN_CERRAR"); }
\'([^\'\\]|\\.)* { token("ERROR_CARACTER_SIN_CERRAR"); }

/* Literales */
{HEX}           { token("NUM_HEX"); }
{BINARIO}       { token("NUM_BINARIO"); }
{ENTERO}        { token("NUM_ENTERO"); }
{CADENA}        { token("CADENA"); }
{CARACTER}      { token("CARACTER"); }

/* Identificadores */
{ID}            { token("IDENTIFICADOR"); }

/* Error léxico general */
.               { token("ERROR_LEXICO"); }