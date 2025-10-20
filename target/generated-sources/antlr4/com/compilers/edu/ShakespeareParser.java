// Generated from com/compilers/edu/ShakespeareParser.g4 by ANTLR 4.13.2
package com.compilers.edu;

    import java.util.Set;
    import com.compilers.edu.util.FileToString;

import org.antlr.v4.runtime.atn.*;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.misc.*;
import org.antlr.v4.runtime.tree.*;
import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue", "this-escape"})
public class ShakespeareParser extends Parser {
	static { RuntimeMetaData.checkVersion("4.13.2", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		ACT=1, SCENE=2, ENTER=3, EXIT=4, EXEUNT=5, GOTO=6, REMEMBER=7, RECALL=8, 
		INT_IN=9, CHAR_IN=10, INT_OUT=11, CHAR_OUT=12, SUM=13, DIFF=14, PROD=15, 
		DIV=16, SQUARE=17, ROOT=18, CUBE=19, IFSO=20, AS=21, THAN=22, NOT=23, 
		ROMAN_NUMERAL=24, COPULA=25, FIRST_P=26, SECOND_P=27, WORD=28, LBRACK=29, 
		RBRACK=30, PUNC=31, COMMA=32, APO=33, COLON=34, QUESTION=35, WS=36;
	public static final int
		RULE_program = 0;
	private static String[] makeRuleNames() {
		return new String[] {
			"program"
		};
	}
	public static final String[] ruleNames = makeRuleNames();

	private static String[] makeLiteralNames() {
		return new String[] {
			null, "'Act'", "'Scene'", "'Enter'", "'Exit'", "'Exeunt'", null, null, 
			null, null, null, null, null, null, null, null, null, null, null, null, 
			"'If so,'", "'as'", "'than'", "'not'", null, null, null, null, null, 
			"'['", "']'", null, "','", "'''", "':'", "'?'"
		};
	}
	private static final String[] _LITERAL_NAMES = makeLiteralNames();
	private static String[] makeSymbolicNames() {
		return new String[] {
			null, "ACT", "SCENE", "ENTER", "EXIT", "EXEUNT", "GOTO", "REMEMBER", 
			"RECALL", "INT_IN", "CHAR_IN", "INT_OUT", "CHAR_OUT", "SUM", "DIFF", 
			"PROD", "DIV", "SQUARE", "ROOT", "CUBE", "IFSO", "AS", "THAN", "NOT", 
			"ROMAN_NUMERAL", "COPULA", "FIRST_P", "SECOND_P", "WORD", "LBRACK", "RBRACK", 
			"PUNC", "COMMA", "APO", "COLON", "QUESTION", "WS"
		};
	}
	private static final String[] _SYMBOLIC_NAMES = makeSymbolicNames();
	public static final Vocabulary VOCABULARY = new VocabularyImpl(_LITERAL_NAMES, _SYMBOLIC_NAMES);

	/**
	 * @deprecated Use {@link #VOCABULARY} instead.
	 */
	@Deprecated
	public static final String[] tokenNames;
	static {
		tokenNames = new String[_SYMBOLIC_NAMES.length];
		for (int i = 0; i < tokenNames.length; i++) {
			tokenNames[i] = VOCABULARY.getLiteralName(i);
			if (tokenNames[i] == null) {
				tokenNames[i] = VOCABULARY.getSymbolicName(i);
			}

			if (tokenNames[i] == null) {
				tokenNames[i] = "<INVALID>";
			}
		}
	}

	@Override
	@Deprecated
	public String[] getTokenNames() {
		return tokenNames;
	}

	@Override

	public Vocabulary getVocabulary() {
		return VOCABULARY;
	}

	@Override
	public String getGrammarFileName() { return "ShakespeareParser.g4"; }

	@Override
	public String[] getRuleNames() { return ruleNames; }

	@Override
	public String getSerializedATN() { return _serializedATN; }

	@Override
	public ATN getATN() { return _ATN; }

	 
	    FileToString fts = new FileToString("allchars.txt");
	    Set<String> validNames = fts.getLineSetOrNone();

	public ShakespeareParser(TokenStream input) {
		super(input);
		_interp = new ParserATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ProgramContext extends ParserRuleContext {
		public TerminalNode GOTO() { return getToken(ShakespeareParser.GOTO, 0); }
		public ProgramContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_program; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ShakespeareParserListener ) ((ShakespeareParserListener)listener).enterProgram(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ShakespeareParserListener ) ((ShakespeareParserListener)listener).exitProgram(this);
		}
	}

	public final ProgramContext program() throws RecognitionException {
		ProgramContext _localctx = new ProgramContext(_ctx, getState());
		enterRule(_localctx, 0, RULE_program);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(2);
			match(GOTO);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	public static final String _serializedATN =
		"\u0004\u0001$\u0005\u0002\u0000\u0007\u0000\u0001\u0000\u0001\u0000\u0001"+
		"\u0000\u0000\u0000\u0001\u0000\u0000\u0000\u0003\u0000\u0002\u0001\u0000"+
		"\u0000\u0000\u0002\u0003\u0005\u0006\u0000\u0000\u0003\u0001\u0001\u0000"+
		"\u0000\u0000\u0000";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}