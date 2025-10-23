parser grammar ShakespeareParser;

options {
	tokenVocab=ShakespeareLexer;
}

title: .*? DOT NAME EOF;

