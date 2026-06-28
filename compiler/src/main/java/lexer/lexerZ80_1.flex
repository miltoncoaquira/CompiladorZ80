%%

%class LexerZ80_1
%public
%unicode
%standalone
%line
%column

%{
    private void token(String tipo) {
        System.out.printf(
            "Lexema: %-20s | Fila: %-4d | Columna: %-4d | Token: %-25s%n",
            yytext(),
            yyline + 1,
            yycolumn + 1,
            tipo
        );
    }
%}

LETRA       = [a-zA-Z_]
DIGITO      = [0-9]
DIGITO_NZ   = [1-9]

ID          = {LETRA}({LETRA}|{DIGITO})*

ENTERO      = 0|{DIGITO_NZ}{DIGITO}*
ENTERO_ERR  = 0{DIGITO}+

HEX         = \#[0-9a-fA-F]+
BINARIO     = %[01]+

CARACTER    = \'([^\'\\]|\\.)\'

ESPACIO     = [ \t\r\n]+
COMENTARIO  = ";;"[^\r\n]*

%%

{ESPACIO}       { }
{COMENTARIO}    { }

"return"        { token("RETURN"); }
"if"            { token("IF"); }
"else"          { token("ELSE"); }
"while"         { token("WHILE"); }

"const"         { token("CONST"); }

"u8"            { token("TIPO_U8"); }
"i8"            { token("TIPO_I8"); }
"u16"           { token("TIPO_U16"); }
"i16"           { token("TIPO_I16"); }
"bool"          { token("TIPO_BOOL"); }
"void"          { token("TIPO_VOID"); }
"char"          { token("TIPO_CHAR"); }

"true"          { token("BOOL_TRUE"); }
"false"         { token("BOOL_FALSE"); }

"=="            { token("IGUALDAD"); }
"!="            { token("DIFERENTE"); }
"<="            { token("MENOR_IGUAL"); }
">="            { token("MAYOR_IGUAL"); }
"<"             { token("MENOR"); }
">"             { token("MAYOR"); }

"&&"            { token("AND_LOGICO"); }
"||"            { token("OR_LOGICO"); }
"!"             { token("NOT_LOGICO"); }

"+="            { token("ASIG_SUMA"); }
"-="            { token("ASIG_RESTA"); }
"*="            { token("ASIG_MULT"); }
"/="            { token("ASIG_DIV"); }
"="             { token("ASIGNACION"); }

"+"             { token("SUMA"); }
"-"             { token("RESTA"); }
"*"             { token("MULTIPLICACION"); }
"/"             { token("DIVISION"); }
"%"             { token("MODULO"); }

"("             { token("PARENTESIS_ABRE"); }
")"             { token("PARENTESIS_CIERRA"); }
"{"             { token("LLAVE_ABRE"); }
"}"             { token("LLAVE_CIERRA"); }
";"             { token("PUNTO_COMA"); }
","             { token("COMA"); }
":"             { token("DOS_PUNTOS"); }

{ENTERO_ERR}    { token("ERROR_ENTERO_CERO_IZQ"); }
\'([^\'\\]|\\.)* { token("ERROR_CARACTER_SIN_CERRAR"); }

{HEX}           { token("NUM_HEX"); }
{BINARIO}       { token("NUM_BINARIO"); }
{ENTERO}        { token("NUM_ENTERO"); }
{CARACTER}      { token("CARACTER"); }

{ID}            { token("IDENTIFICADOR"); }

.               { token("ERROR_LEXICO"); }