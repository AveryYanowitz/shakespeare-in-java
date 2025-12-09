lexer grammar ShakespeareLexer;

// Control Flow
ACT              : A C T      -> pushMode(NUMERAL) ;
SCENE            : S C E N E  -> pushMode(NUMERAL) ;
ENTER            : E N T E R                       ; // these 4 can be in
EXIT             : E X I T                         ; // caps or lower-case,
EXEUNT           : E X E U N T                     ; // but I recommend caps
CURTAINS         : C U R T A I N S                 ; // for aesthetics
EXIT_PURSUED     : EXIT COMMA ' ' P U R S U E D ' ' B Y ;
GOTO             : ORDER ' ' ADVANCE         ;
GET_THEE         : GET   ' ' SECOND_P        ;
SEND_FORTH       : ORDER ' send forth '            ;
TO               : T O ;

fragment ORDER   : L'et us' | W'e shall' | W'e must' ;
fragment ADVANCE : R'eturn' | P'roceed'              ;
fragment GET     : G'et'                             ;


// Stacks
REMEMBER : R'emember';
RECALL   : R'ecall'  ;

// Input-Output
INT_IN   : LISTEN_TO WS YOUR WS HEART ;
CHAR_IN  : OPEN WS YOUR WS MIND    ;
INT_OUT  : OPEN WS YOUR WS HEART   ;
CHAR_OUT : SPEAK WS YOUR WS MIND   ;

fragment LISTEN_TO : L I S T E N    WS    T O ;
fragment OPEN      : O P E N                  ;
fragment SPEAK     : S P E A K                ;
fragment YOUR      : (Y O U R) | (T H Y)      ;
fragment HEART     : H E A R T                ;
fragment MIND      : M I N D                  ;

// Mathematics
THE   : T H E;
OF : O F;
BETWEEN: B E T W E E N ;

SUM    : S U M ;
DIFF   : D I F F E R E N C E;

TWICE  : T W I C E;
THRICE : T H R I C E;
PROD   : P R O D U C T;
DIV    : Q U O T I E N T;
MOD    : R E M A I N D E R;

SQUARE : S Q U A R E;
CUBE   : C U B E;
ROOT   : S Q U A R E    WS    R O O T;
SPAWN  : S P A W N ;

// Comparison
IFSO  : I F    WS    S O   ;
IFNOT : I F    WS    N O T ;
AS    : A S                ;
THAN  : T H A N            ;
NOT   : N O T              ;
AND   : A N D              ;
MORE_ : M O R E            ;

// Grammatical particles
COPULA : (A M) | (A R E) | (A R T) | (I S) | (W A S) | (W E R E) ;

FIRST_P   : I | M Y S E L F | M E ;
SECOND_P  : Y O U | Y O U R S E L F
          | T H O U | T H E E | T H Y S E L F
          ;

// Ensemble members

ENSEMBLE_MEMBER   : ENSEMBLE WS MEMBER ;

ORDINAL : FIRST | SECOND | THIRD | FOURTH | FIFTH | SIXTH | SEVENTH | EIGHTH | NINTH | TENTH ;

fragment FIRST   : F I R S T     ;
fragment SECOND  : S E C O N D   ;
fragment THIRD   : T H I R D     ;
fragment FOURTH  : F O U R T H   ;
fragment FIFTH   : F I F T H     ;
fragment SIXTH   : S I X T H     ;
fragment SEVENTH : S E V E N T H ;
fragment EIGHTH  : E I G H T H   ;
fragment NINTH   : N I N T H     ;
fragment TENTH   : T E N T H     ;

fragment ENSEMBLE : E N S E M B L E ;
fragment MEMBER   : M E M B E R     ;

// General text
ZERO      : N O T H I N G      ;

WORD      : [a-zA-Z'()]+         ;

LBRACK  : '['                  ;
RBRACK  : ']'                  ;
STMT_END : '.' | '!' | '?'     ;
COMMA   : ','                  ;
COLON   : ':'                  ;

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

// Skippables
WS   :	[ \n\r\t\f]+  -> skip ;
OTHER_PUNC : [;/\-—–()] -> skip ; // yes, those are 3 different dashes

// Roman Numerals
mode NUMERAL;

ROMAN_NUMERAL      : THOUS -> popMode         ;
NUMERAL_WS         :	[ \n\r\t\f]+  -> skip ;

fragment THOUS     : MS | (MS? FIVEHUNDS)     ;
fragment FIVEHUNDS : DS | (DS? HUNDS)         ;
fragment HUNDS     : CS | (CS? FIFTIES)       ;
fragment FIFTIES   : LS | (LS? TENS)          ;
fragment TENS      : XS | (XS? FIVES)         ;
fragment FIVES     : VS | (VS? ONES)          ;
fragment ONES      : IS                       ;

fragment MS        : 'M'+ | 'M'* NINEHUND     ;
fragment DS        : 'D'+ | 'D'* FOURHUND     ;
fragment CS        : 'C'+ | 'C'* NINETY       ;
fragment LS        : 'L'+ | 'L'* FORTY        ;
fragment XS        : 'X'+ | 'X'* NINE         ;
fragment VS        : 'V'+ | 'V'* FOUR         ;
fragment IS        : 'I'+                     ;

fragment NINEHUND  : 'CM'                     ;
fragment FOURHUND  : 'CD'                     ;
fragment NINETY    : 'XC'                     ;
fragment FORTY     : 'XL'                     ;
fragment NINE      : 'IX'                     ;
fragment FOUR      : 'IV'                     ;
