parser grammar ShakespeareParser;

options {
	tokenVocab=ShakespeareLexer;
}

play: title dramatis_personae act+ EOF;

title: phrase SENTENCE_END ;

// Dramatis Personae
dramatis_personae : character_decl+     		;
character_decl	  : phrase COMMA phrase SENTENCE_END 	;

// Acts and Scenes
act 	   : act_decl   scene+  ;
scene 	   : scene_decl line+   ;

act_decl   : ACT ROMAN_NUMERAL (COLON phrase)? SENTENCE_END   ;
scene_decl : SCENE ROMAN_NUMERAL (COLON phrase)? SENTENCE_END ;


// Lines
line : LBRACK ENTER phrase (AND phrase)? RBRACK # EnterLine
	 | LBRACK EXIT phrase RBRACK 			    # ExitLine
	 | LBRACK EXEUNT RBRACK	   	    		    # ExeuntLine
	 | phrase COLON (sentence SENTENCE_END)+ 			# DialogueLine
	;

// Sentences
sentence  : INT_IN  								 # IntegerInputSentence
		   | CHAR_IN 								 # CharInputSentence
		   | INT_OUT  								 # IntegerOutputSentence
		   | CHAR_OUT 								 # CharOutputSentence

		   | REMEMBER phrase 						 		# PushSentence
		   | RECALL phrase   								# PopSentence
		   | GOTO ACT ROMAN_NUMERAL   						# GotoActSentence
	       | GOTO SCENE ROMAN_NUMERAL 					 	# GotoSceneSentence
		//    | COPULA integer AS WORD AS integer       		# EqualityTestSentence
		//    | COPULA integer MORE_? WORD THAN integer 		# AtLeastTestSentence
		//    | IFSO COMMA sentence 			 		 		# IfSoSentence
		//    | IFNOT COMMA sentence 			 		 		# IfNotSentence
		   | person (COPULA (AS WORD AS)?)? integer  		# VarAssignmentSentence
		   ;

// Arithmetic Expressions
integer    : binary_op integer AND integer # BinaryOpExpression
		   | unary_op integer			   # UnaryOpExpression
		   | person					 	   # PersonExpression
		   | phrase						   # ConstantExpression
		   ;

unary_op : SQUARE # SquareExpression
		 | CUBE   # CubeExpression
		 | ROOT   # RootExpression
		 ;

binary_op : PROD   # ProductExpression
		  | DIV    # DivisionExpression
		  | MOD    # ModuloExpression
		  | SUM    # SumExpression
		  | DIFF   # MinusExpression
		  ;

// Tiny pieces
person : FIRST_P  # FirstPerson
	   | SECOND_P # SecondPerson
       ; 

phrase : (~(SENTENCE_END))+? ;
