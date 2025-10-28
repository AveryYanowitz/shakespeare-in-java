lexer grammar ShakespeareLexer;

@header {
    import java.util.Set;
    import com.compilers.edu.util.FileToString;
}
@members { 
    FileToString fts = new FileToString("allchars.txt");
    Set<String> validNames = fts.getLineSetOrNone();
}

tokens {NAME}

// Control Flow
ACT              : A'ct'    -> pushMode(NUMERAL)  ;
SCENE            : S'cene'  -> pushMode(NUMERAL)  ;
ENTER            : E N T E R                      ; // these 3 can be in
EXIT             : E X I T                        ; // caps or lower-case,
EXEUNT           : E X E U N T                    ; // stylistically
GOTO             : ORDER ' ' ADVANCE ' to'    ;

fragment ORDER   : L'et us' | W'e shall' | W'e must' ;
fragment ADVANCE : R'eturn' | P'roceed'              ;

// Stacks
REMEMBER : R'emember';
RECALL : R'ecall';

// Input-Output
INT_IN   : LISTEN ' ' HEART ;
CHAR_IN  : OPEN ' ' MIND    ;
INT_OUT  : OPEN ' ' HEART   ;
CHAR_OUT : SPEAK ' ' MIND   ;

fragment LISTEN : 'Listen to'                  ;
fragment OPEN   : 'Open'                       ;
fragment SPEAK  : 'Speak'                      ;
fragment HEART  : ('your' | 'thy') ' ' 'heart' ;
fragment MIND   : ('your' | 'thy') ' ' 'mind'  ;

// Mathematics
SUM    : T'he sum of'          ;
DIFF   : T'he difference ' 
            ('of' | 'between') ;

PROD   : T'he product of'      ;
DIV    : T'he quotient of'     ;
MOD    : T'he remainder of'    ;

SQUARE : T'he square of'       ;
CUBE   : T'he cube of'         ;
ROOT   : T'he square root of'  ;

// Comparison
IFSO  : 'If so'  ;
IFNOT : 'If not' ;
AS    : 'as'     ;
THAN  : 'than'   ;
NOT   : 'not'    ;
AND   : 'and'    ;
MORE_  : 'more'   ;

// Grammatical particles
COPULA : A'm' | A're' | A'rt' | I's' | W'as' | W'ere' ;

FIRST_P   : I | M'y' | M'e' ;
SECOND_P  : Y'ou' | Y'our' | Y'ourself'
          | T'hou' | T'hee' | T'hy' | T'hine' | T'hyself'
          ;

// General text
ZERO      : N O T H I N G ;

WORD      : [a-zA-Z']+ {
    if (validNames.contains(getText())) {
        setType(NAME);
    }
};

LBRACK  : '['             ;
RBRACK  : ']'             ;
DOT     : '.'             ;
EXCLAIM : '!'             ;
COMMA   : ','             ;
COLON   : ':'             ;
QMARK   : '?'             ;

// Case-Insensitive Letters
fragment A : [aA] ;
fragment B : [bB] ;
fragment C : [cC] ;
fragment D : [dD] ;
fragment E : [eE] ;
fragment F : [fF] ;
fragment G : [gG] ;
fragment H : [hH] ;
fragment I : [iI] ;
fragment J : [jJ] ;
fragment K : [kK] ;
fragment L : [lL] ;
fragment M : [mM] ;
fragment N : [nN] ;
fragment O : [oO] ;
fragment P : [pP] ;
fragment Q : [qQ] ;
fragment R : [rR] ;
fragment S : [sS] ;
fragment T : [tT] ;
fragment U : [uU] ;
fragment V : [vV] ;
fragment W : [wW] ;
fragment X : [xX] ;
fragment Y : [yY] ;
fragment Z : [zZ] ;

// Ignore
WS   :	[ \n\r\t\f]+  -> skip ;
OTHER_PUNC : [;/\-—()] -> skip ;




// Roman Numerals
mode NUMERAL;

ROMAN_NUMERAL      : THOUS -> popMode     ;
NUMERAL_WS   :	[ \n\r\t\f]+  -> skip     ;

fragment THOUS     : MS | (MS? FIVEHUNDS) ;
fragment FIVEHUNDS : DS | (DS? HUNDS)     ;
fragment HUNDS     : CS | (CS? FIFTIES)   ;
fragment FIFTIES   : LS | (LS? TENS)      ;
fragment TENS      : XS | (XS? FIVES)     ;
fragment FIVES     : VS | (VS? ONES)      ;
fragment ONES      : IS                   ;

fragment MS        : 'M'+ | 'M'* NINEHUND ;
fragment DS        : 'D'+ | 'D'* FOURHUND ;
fragment CS        : 'C'+ | 'C'* NINETY   ;
fragment LS        : 'L'+ | 'L'* FORTY    ;
fragment XS        : 'X'+ | 'X'* NINE     ;
fragment VS        : 'V'+ | 'V'* FOUR     ;
fragment IS        : 'I'+                 ;

fragment NINEHUND  : 'CM'                 ;
fragment FOURHUND  : 'CD'                 ;
fragment NINETY    : 'XC'                 ;
fragment FORTY     : 'XL'                 ;
fragment NINE      : 'IX'                 ;
fragment FOUR      : 'IV'                 ;
