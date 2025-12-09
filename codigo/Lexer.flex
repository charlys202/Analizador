package codigo;

import java_cup.runtime.*;

%%

%class Lexer
%unicode
%line
%column
%cup

%{
    private Symbol symbol(int type) {
        return new Symbol(type, yyline, yycolumn);
    }
    
    private Symbol symbol(int type, Object value) {
        return new Symbol(type, yyline, yycolumn, value);
    }
%}

LineTerminator = \r|\n|\r\n
WhiteSpace = {LineTerminator} | [ \t\f]

/* Palabras reservadas */
INT = "int"
FLOAT = "float"
DOUBLE = "double"
CHAR = "char"
BOOLEAN = "boolean"
STRING = "String"
VOID = "void"
IF = "if"
ELSE = "else"
WHILE = "while"
FOR = "for"
DO = "do"
RETURN = "return"
MAIN = "main"
PUBLIC = "public"
STATIC = "static"
CLASS = "class"
NEW = "new"
TRUE = "true"
FALSE = "false"

/* Identificadores */
Identifier = [a-zA-Z_][a-zA-Z0-9_]*

/* Literales */
IntegerLiteral = [0-9]+
FloatLiteral = [0-9]+"."[0-9]+
StringLiteral = \"([^\"\\]|\\.)*\"
CharLiteral = \'([^\'\\]|\\.)\'

/* Operadores */
Assignment = "="
Addition = "+"
Subtraction = "-"
Multiplication = "*"
Division = "/"
Modulo = "%"

/* Operadores relacionales */
LessThan = "<"
GreaterThan = ">"
LessEqual = "<="
GreaterEqual = ">="
Equal = "=="
NotEqual = "!="

/* Operadores lógicos */
And = "&&"
Or = "\|\|"
Not = "!"

/* Delimitadores */
LeftParenthesis = "("
RightParenthesis = ")"
LeftBrace = "{"
RightBrace = "}"
LeftBracket = "["
RightBracket = "]"
Semicolon = ";"
Comma = ","

/* Comentarios */
Comment = {TraditionalComment} | {EndOfLineComment}
TraditionalComment = "/*" [^*] ~"*/" | "/*" "*"+ "/"
EndOfLineComment = "//" [^\r\n]*

%%

<YYINITIAL> {
    /* Palabras reservadas */
    {INT}               { return symbol(sym.INT); }
    {FLOAT}             { return symbol(sym.FLOAT); }
    {DOUBLE}            { return symbol(sym.DOUBLE); }
    {CHAR}              { return symbol(sym.CHAR); }
    {BOOLEAN}           { return symbol(sym.BOOLEAN); }
    {STRING}            { return symbol(sym.STRING); }
    {VOID}              { return symbol(sym.VOID); }
    {IF}                { return symbol(sym.IF); }
    {ELSE}              { return symbol(sym.ELSE); }
    {WHILE}             { return symbol(sym.WHILE); }
    {FOR}               { return symbol(sym.FOR); }
    {DO}                { return symbol(sym.DO); }
    {RETURN}            { return symbol(sym.RETURN); }
    {MAIN}              { return symbol(sym.MAIN); }
    {PUBLIC}            { return symbol(sym.PUBLIC); }
    {STATIC}            { return symbol(sym.STATIC); }
    {CLASS}             { return symbol(sym.CLASS); }
    {NEW}               { return symbol(sym.NEW); }
    {TRUE}              { return symbol(sym.TRUE); }
    {FALSE}             { return symbol(sym.FALSE); }
    
    /* Identificadores */
    {Identifier}        { return symbol(sym.IDENTIFIER, yytext()); }
    
    /* Literales */
    {IntegerLiteral}    { return symbol(sym.INTEGER_LITERAL, new Integer(yytext())); }
    {FloatLiteral}      { return symbol(sym.FLOAT_LITERAL, new Float(yytext())); }
    {StringLiteral}     { return symbol(sym.STRING_LITERAL, yytext().substring(1, yytext().length()-1)); }
    {CharLiteral}       { return symbol(sym.CHAR_LITERAL, yytext().charAt(1)); }
    
    /* Operadores */
    {Assignment}        { return symbol(sym.ASSIGNMENT); }
    {Addition}          { return symbol(sym.ADDITION); }
    {Subtraction}       { return symbol(sym.SUBTRACTION); }
    {Multiplication}    { return symbol(sym.MULTIPLICATION); }
    {Division}          { return symbol(sym.DIVISION); }
    {Modulo}            { return symbol(sym.MODULO); }
    
    /* Operadores relacionales */
    {LessThan}          { return symbol(sym.LESS_THAN); }
    {GreaterThan}       { return symbol(sym.GREATER_THAN); }
    {LessEqual}         { return symbol(sym.LESS_EQUAL); }
    {GreaterEqual}      { return symbol(sym.GREATER_EQUAL); }
    {Equal}             { return symbol(sym.EQUAL); }
    {NotEqual}          { return symbol(sym.NOT_EQUAL); }
    
    /* Operadores lógicos */
    {And}               { return symbol(sym.AND); }
    {Or}                { return symbol(sym.OR); }
    {Not}               { return symbol(sym.NOT); }
    
    /* Delimitadores */
    {LeftParenthesis}   { return symbol(sym.LEFT_PARENTHESIS); }
    {RightParenthesis}  { return symbol(sym.RIGHT_PARENTHESIS); }
    {LeftBrace}         { return symbol(sym.LEFT_BRACE); }
    {RightBrace}        { return symbol(sym.RIGHT_BRACE); }
    {LeftBracket}       { return symbol(sym.LEFT_BRACKET); }
    {RightBracket}      { return symbol(sym.RIGHT_BRACKET); }
    {Semicolon}         { return symbol(sym.SEMICOLON); }
    {Comma}             { return symbol(sym.COMMA); }
    
    /* Comentarios y espacios */
    {Comment}           { /* Ignorar comentarios */ }
    {WhiteSpace}        { /* Ignorar espacios */ }
}

/* Error fallback */
[^] { 
    System.err.println("Error léxico: Carácter no válido '" + yytext() + "' en línea " + (yyline+1) + ", columna " + (yycolumn+1));
}
