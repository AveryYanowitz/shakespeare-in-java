parser grammar ShakespeareParser;

options {
	tokenVocab=ShakespeareLexer;
}

program: title dramatis_personae act+ EOF;

title: phrase eos ;

// Dramatis Personae
dramatis_personae : character_decl+     		# DramatisPersonae      ;
character_decl	  : phrase COMMA phrase eos 	# CharacterDeclaration  ;

// Acts and Scenes
act 	   : act_decl scene+ 						 ;
scene 	   : scene_decl (stage_direction | line)+    ;

act_decl   : ACT ROMAN_NUMERAL (COLON phrase)? eos   ;
scene_decl : SCENE ROMAN_NUMERAL (COLON phrase)? eos ;

// Stage Directions
stage_direction : LBRACK ENTER phrase (AND phrase)? RBRACK # EnterStatement 
				| LBRACK EXIT phrase RBRACK 			   # ExitStatement
				| LBRACK EXEUNT RBRACK	   	    		   # ExeuntStatement
				;

// Lines
line : phrase COLON ((statement eos) | question)+ ;

// Statements
statement  : INT_IN  # IntegerInputStatement
		   | CHAR_IN # CharInputStatement
		   | INT_OUT  # IntegerOutputStatement
		   | CHAR_OUT # CharOutputStatement
		   | REMEMBER phrase # PushStatement
		   | RECALL phrase   # PopStatement
		   | GOTO ACT ROMAN_NUMERAL   # GotoActStatement
	       |	GOTO SCENE ROMAN_NUMERAL # GotoSceneStatement
		   | IFSO COMMA statement 			 #IfSoStatement
		   | IFNOT COMMA statement 			 #IfNotStatement
		   | person (COPULA (AS WORD AS)?)? integer # VarAssignmentStatement
		   ;

question   : COPULA person  comparison person QMARK  # PersonToPersonQuestion
	       | COPULA person  comparison integer QMARK # PersonToIntQuestion
  	 	   | COPULA integer comparison person QMARK  # IntToPersonQuestion
	 	   | COPULA integer comparison integer QMARK # IntToIntQuestion
	  	   ;

comparison : AS WORD AS 	  # EqualityExpression	
		   | MORE_? WORD THAN # AtLeastExpression 
		   ;

// Arithmetic Expressions
integer    : arithmetic integer AND integer # ArithmeticExpression
		   | person					 	    # PersonExpression
		   | phrase						 	# ConstantExpression
		   ;

arithmetic : op=(SQUARE | CUBE | ROOT) # ExponentialExpression	
		   | op=(PROD | DIV | MOD)     # MultiplicativeExpression 
		   | op=(SUM | DIFF) 		   # AdditiveExpression 		
		   ;

// Tiny pieces
person : FIRST_P  # FirstPerson
	   | SECOND_P # SecondPerson
	   | phrase	  # ThirdPerson
       ; 
phrase : ~(DOT | EXCLAIM)+? ;
eos    : DOT | EXCLAIM ;