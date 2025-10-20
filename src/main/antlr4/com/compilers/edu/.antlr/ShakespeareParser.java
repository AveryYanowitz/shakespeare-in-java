// Generated from /Users/averyy/Desktop/Programming/Compilers/Conference Project/shakespeare-lang/src/main/antlr4/com/compilers/edu/ShakespeareParser.g4 by ANTLR 4.9.2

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

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast"})
public class ShakespeareParser extends Parser {
	static { RuntimeMetaData.checkVersion("4.9.2", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		ACT=1, SCENE=2, ENTER=3, EXIT=4, EXEUNT=5, GOTO=6, REMEMBER=7, RECALL=8, 
		INT_IN=9, CHAR_IN=10, INT_OUT=11, CHAR_OUT=12, COPULA=13, FIRST_P=14, 
		SECOND_P=15, SUM=16, DIFF=17, PROD=18, DIV=19, ROOT=20, SQUARE=21, CUBE=22, 
		IFSO=23, AS=24, THAN=25, NOT=26, SENTENCE=27, LBRACK=28, RBRACK=29, DECL=30, 
		COMMA=31, APO=32, COLON=33, QUESTION=34, ROMAN_NUMERAL=35, WS=36;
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
			null, null, null, null, null, null, null, null, "'sum'", "'difference'", 
			"'product'", "'quotient'", "'square root'", "'square'", "'cube'", "'If so,'", 
			"'as'", "'than'", "'not'", null, "'['", "']'", null, "','", "'''", "':'", 
			"'?'"
		};
	}
	private static final String[] _LITERAL_NAMES = makeLiteralNames();
	private static String[] makeSymbolicNames() {
		return new String[] {
			null, "ACT", "SCENE", "ENTER", "EXIT", "EXEUNT", "GOTO", "REMEMBER", 
			"RECALL", "INT_IN", "CHAR_IN", "INT_OUT", "CHAR_OUT", "COPULA", "FIRST_P", 
			"SECOND_P", "SUM", "DIFF", "PROD", "DIV", "ROOT", "SQUARE", "CUBE", "IFSO", 
			"AS", "THAN", "NOT", "SENTENCE", "LBRACK", "RBRACK", "DECL", "COMMA", 
			"APO", "COLON", "QUESTION", "ROMAN_NUMERAL", "WS"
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

	public static class ProgramContext extends ParserRuleContext {
		public TerminalNode GOTO() { return getToken(ShakespeareParser.GOTO, 0); }
		public ProgramContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_program; }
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
		"\3\u608b\ua72a\u8133\ub9ed\u417c\u3be7\u7786\u5964\3&\7\4\2\t\2\3\2\3"+
		"\2\3\2\2\2\3\2\2\2\2\5\2\4\3\2\2\2\4\5\7\b\2\2\5\3\3\2\2\2\2";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}