package lexer;

import java_cup.runtime.Symbol;
import parser.sym;

%%

%class LexerZ80
%public
%unicode
%cup
%line
%column

%{
    private java_cup.runtime.Symbol token(int tipo) {
        return new java_cup.runtime.Symbol(tipo, yyline, yycolumn, yytext());
    }

    private java_cup.runtime.Symbol token(int tipo, Object valor) {
        return new java_cup.runtime.Symbol(tipo, yyline, yycolumn, valor);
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

"return"        { return token(sym.RETURN); }
"if"            { return token(sym.IF); }
"else"          { return token(sym.ELSE); }
"while"         { return token(sym.WHILE); }

"const"         { return token(sym.CONST); }

"u8"            { return token(sym.TIPO_U8); }
"i8"            { return token(sym.TIPO_I8); }
"u16"           { return token(sym.TIPO_U16); }
"i16"           { return token(sym.TIPO_I16); }
"bool"          { return token(sym.TIPO_BOOL); }
"void"          { return token(sym.TIPO_VOID); }
"char"          { return token(sym.TIPO_CHAR); }

"true"          { return token(sym.BOOL_TRUE); }
"false"         { return token(sym.BOOL_FALSE); }

"=="            { return token(sym.IGUALDAD); }
"!="            { return token(sym.DIFERENTE); }
"<="            { return token(sym.MENOR_IGUAL); }
">="            { return token(sym.MAYOR_IGUAL); }
"<"             { return token(sym.MENOR); }
">"             { return token(sym.MAYOR); }

"&&"            { return token(sym.AND_LOGICO); }
"||"            { return token(sym.OR_LOGICO); }
"!"             { return token(sym.NOT_LOGICO); }

"+="            { return token(sym.ASIG_SUMA); }
"-="            { return token(sym.ASIG_RESTA); }
"*="            { return token(sym.ASIG_MULT); }
"/="            { return token(sym.ASIG_DIV); }
"="             { return token(sym.ASIGNACION); }

"+"             { return token(sym.SUMA); }
"-"             { return token(sym.RESTA); }
"*"             { return token(sym.MULTIPLICACION); }
"/"             { return token(sym.DIVISION); }
"%"             { return token(sym.MODULO); }

"("             { return token(sym.PARENTESIS_ABRE); }
")"             { return token(sym.PARENTESIS_CIERRA); }
"{"             { return token(sym.LLAVE_ABRE); }
"}"             { return token(sym.LLAVE_CIERRA); }
";"             { return token(sym.PUNTO_COMA); }
","             { return token(sym.COMA); }
":"             { return token(sym.DOS_PUNTOS); }

{ENTERO_ERR}    { return token(sym.ERROR_ENTERO_CERO_IZQ); }
\'([^\'\\]|\\.)* { return token(sym.ERROR_CARACTER_SIN_CERRAR); }

{HEX}           { return token(sym.NUM_HEX); }
{BINARIO}       { return token(sym.NUM_BINARIO); }
{ENTERO}        { return token(sym.NUM_ENTERO); }
{CARACTER}      { return token(sym.CARACTER); }

{ID}            { return token(sym.IDENTIFICADOR); }

.               { return token(sym.ERROR_LEXICO); }