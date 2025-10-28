parser grammar ShakespeareParser;

options {
	tokenVocab=ShakespeareLexer;
}

program: title dramatis_personae (exeunt | enter | exit) EOF;

title: .+? DOT ; 

// Dramatis Personae
dramatis_personae : character_decl+     # DramatisPersonae      ;
character_decl	  : NAME COMMA .+? DOT 	# CharacterDeclaration  ;

// Stage directions
exeunt : LBRACK EXEUNT RBRACK	  ;
exit   : LBRACK EXIT  NAME RBRACK ;
enter  : LBRACK ENTER NAME RBRACK ;
