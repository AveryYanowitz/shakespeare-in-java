parser grammar ShakespeareParser;

options {
	tokenVocab=ShakespeareLexer;
}

play  : title dramatis_personae act+ EOF ;
title : comment STMT_END				 ;

// Dramatis Personae
dramatis_personae : character_decl+     		;
character_decl	  : words (COMMA comment)? STMT_END 	;

// Acts and Scenes
act 	   : act_decl   scene+  ;
scene 	   : scene_decl line+   ;

act_decl   : ACT   ROMAN_NUMERAL (COLON comment)? STMT_END ;
scene_decl : SCENE ROMAN_NUMERAL (COLON comment)? STMT_END ;

// Lines
line : LBRACK ENTER words (AND words)? RBRACK   # EnterLine
	 | LBRACK EXIT words RBRACK 			    # ExitLine
	 | LBRACK EXEUNT RBRACK	   	    		    # ExeuntLine
	 | LBRACK CURTAINS RBRACK	   	    		# CurtainsLine
	 | LBRACK EXIT_PURSUED integer RBRACK		# ExitPursuedLine
	 | words COLON (sentence STMT_END)+	    	# DialogueLine
	;

// Sentences
sentence  : INT_IN  								     # IntegerInputSentence
		  | CHAR_IN 							      	 # CharInputSentence
		  | INT_OUT  							   	     # IntegerOutputSentence
		  | CHAR_OUT 								     # CharOutputSentence

		  | REMEMBER comment 						     # PushSentence
		  | RECALL comment   						     # PopSentence
		  | GOTO TO ACT ROMAN_NUMERAL   				 # GotoActSentence
	      | GOTO TO SCENE ROMAN_NUMERAL 				 # GotoSceneSentence
		  | GET_THEE args? TO ACT ROMAN_NUMERAL	 		 # GetTheeActSentence
		  | GET_THEE args? TO SCENE ROMAN_NUMERAL	     # GetTheeSceneSentence
		  | SEND_FORTH integer 							 # PushArgumentSentence
		  | COPULA integer NOT? (AS WORD AS)? integer    # EqualityTestSentence
		  | COPULA integer NOT? MORE_? WORD THAN integer # ComparisonTestSentence
		  | iff COMMA sentence 		  			     	 # IfSentence
		  | person (COPULA (AS WORD AS)?)? integer       # VarAssignmentSentence
		  ;

iff		  : IFSO  # IfSoExpression
		  | IFNOT # IfNotExpression
		  ;

// Expressions
integer   : ZERO      					     			# ZeroExpression
		  | binary_op integer AND integer    			# BinaryOpExpression
		  | unary_op integer			     			# UnaryOpExpression
		  | person					 	     			# PersonExpression
		  | words						     		    # ConstantExpression
		  | ORDINAL ENSEMBLE_MEMBER 					# EnsembleExpression
		  | THE SPAWN OF ACT ROMAN_NUMERAL args?        # ActExpression
		  | THE SPAWN OF SCENE ROMAN_NUMERAL args? 		# SceneExpression
		  ;

args : AND words ;

unary_op  : THE SQUARE OF  		      	   # SquareExpression
		  | THE CUBE OF    		      	   # CubeExpression
		  | THE ROOT OF    		      	   # RootExpression
		  | TWICE         		      	   # TwiceExpression
		  | THRICE         		     	   # ThriceExpression
		  ;

binary_op : THE PROD OF   		     	   # ProductExpression
		  | THE DIV (OF | BETWEEN)    	   # DivisionExpression
		  | THE MOD OF    		      	   # ModuloExpression
		  | THE SUM OF    		      	   # SumExpression
		  | THE DIFF (OF | BETWEEN)   	   # MinusExpression
		  ;

// Tiny pieces
person  : FIRST_P  # FirstPerson
	    | SECOND_P # SecondPerson
        ;

words   : (WORD | THE | ORDINAL | OF)+?  ;
comment : (~(STMT_END))+? ;