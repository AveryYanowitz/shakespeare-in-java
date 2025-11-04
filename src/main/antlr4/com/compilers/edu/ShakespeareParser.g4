parser grammar ShakespeareParser;

@header {
    import java.util.Set;
	import java.util.HashSet;
    import com.compilers.edu.util.FileToString;
}
@members { 
    FileToString fts = new FileToString("allchars.txt");
    Set<String> validNames = fts.getLineSetOrNone();
	Set<String> declaredNames = new HashSet<>();

	public boolean foundDeclaredName() { 
		return declaredNames.contains(_input.LT(1).getText());
	}

	public boolean foundValidName() {
		return validNames.contains(_input.LT(1).getText());
	}

	public void declareName() {
		declaredNames.add(_input.LT(1).getText());
	}

}

options {
	tokenVocab=ShakespeareLexer;
}

program: title dramatis_personae act+ EOF
		| valid_name {declareName();} 
			declared_name EOF;

title: phrase eos ;

// Dramatis Personae
dramatis_personae : character_decl+       # DramatisPersonae           ;
character_decl	  : valid_name {declareName();} COMMA phrase eos # CharacterDeclaration ;

// Acts and Scenes
act 	   : act_decl scene+ 						 ;
scene 	   : scene_decl (stage_direction | line)+    ;

act_decl   : ACT ROMAN_NUMERAL (COLON phrase)? eos   ;
scene_decl : SCENE ROMAN_NUMERAL (COLON phrase)? eos ;

// Stage Directions
stage_direction : LBRACK ENTER declared_name (AND declared_name)? RBRACK # EnterStatement 
				| LBRACK EXIT declared_name RBRACK 		# ExitStatement
				| LBRACK EXEUNT RBRACK	   	    # ExeuntStatement
				;

// Lines
line : declared_name COLON ((statement eos) | question)+ ;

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
valid_name 		: {foundValidName()}? ~(DOT | EXCLAIM)+ ;

declared_name	: {foundDeclaredName()}? ~(DOT | EXCLAIM)+ ;

phrase	: ~(DOT | EXCLAIM)+?;

person : FIRST_P 		  # FirstPerson
	   | SECOND_P 		  # SecondPerson
	   | declared_name	  # ThirdPerson
       ; 
eos : DOT | EXCLAIM # EndOfSentence ;