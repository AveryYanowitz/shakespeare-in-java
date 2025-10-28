parser grammar ShakespeareParser;

options {
	tokenVocab=ShakespeareLexer;
}

program: title dramatis_personae act+ EOF;

title: phrase eos ;

// Dramatis Personae
dramatis_personae : character_decl+     # DramatisPersonae      ;
character_decl	  : NAME COMMA phrase eos 	# CharacterDeclaration  ;

// Acts and Scenes
act 	   : act_decl scene+ 						 ;
scene 	   : scene_decl (stage_direction | line)+    ;

act_decl   : ACT ROMAN_NUMERAL (COLON phrase)? eos   ;
scene_decl : SCENE ROMAN_NUMERAL (COLON phrase)? eos ;

// Stage Directions
stage_direction : LBRACK ENTER names RBRACK # EnterStatement 
				| LBRACK EXIT NAME RBRACK 		# ExitStatement
				| LBRACK EXEUNT RBRACK	   	    # ExeuntStatement
				;

/* I thought about making this recursive, 
but I think AST-building will be easier 
if I can use .name() to get a flat list of the names */
names : NAME
		  | NAME AND NAME
		  | (NAME COMMA)+ NAME COMMA AND NAME // oxford comma ftw
		  ;

// Lines
line : NAME COLON ((statement eos) | question)+ ;

// Statements
statement : INT_IN  # IntegerInputStatement
		  | CHAR_IN # CharInputStatement
		  | INT_OUT  # IntegerOutputStatement
		  | CHAR_OUT # CharOutputStatement
		  | REMEMBER phrase # PushStatement
		  | RECALL phrase   # PopStatement
		  | GOTO ACT ROMAN_NUMERAL   # GotoActStatement
	      |	GOTO SCENE ROMAN_NUMERAL # GotoSceneStatement
		  | IFSO COMMA statement #IfSoStatement
		  | IFNOT COMMA statement #IfNotStatement
		  | SECOND_P (COPULA (equality_exp)?)? integer # VarAssignmentStatement
		  ;

question  : COPULA person comparison person QMARK   # PersonToPersonComparison
	      | COPULA person comparison integer QMARK  # PersonToIntComparison
		  | COPULA integer comparison person QMARK  # IntToPersonComparison
		  | COPULA integer comparison integer QMARK # IntToIntComparison
		  ;

comparison : equality_exp 	  # EqualityExpression	
		   | MORE_? WORD THAN # AtLeastExpression 
		   ;

equality_exp : AS WORD AS ;

// Arithmetic Expressions
integer : arithmetic integer AND integer # ArithmeticExpression
		| person					 	 # PersonExpression
		| phrase						 # ConstantExpression
		;

arithmetic : op=(SQUARE | CUBE | ROOT) # ExponentialExpression	
		   | op=(PROD | DIV | MOD)     # MultiplicativeExpression 
		   | op=(SUM | DIFF) 		   # AdditiveExpression 		
		   ;

// Tiny pieces
phrase	: ~(DOT | EXCLAIM)+? ;

person : FIRST_P  # FirstPerson
	   | SECOND_P # SecondPerson
	   | NAME	  # ThirdPerson
       ; 
eos : DOT | EXCLAIM # EndOfSentence ;