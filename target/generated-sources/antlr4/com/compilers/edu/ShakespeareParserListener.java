// Generated from com/compilers/edu/ShakespeareParser.g4 by ANTLR 4.13.2
package com.compilers.edu;

    import java.util.Set;
    import com.compilers.edu.util.FileToString;

import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link ShakespeareParser}.
 */
public interface ShakespeareParserListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link ShakespeareParser#program}.
	 * @param ctx the parse tree
	 */
	void enterProgram(ShakespeareParser.ProgramContext ctx);
	/**
	 * Exit a parse tree produced by {@link ShakespeareParser#program}.
	 * @param ctx the parse tree
	 */
	void exitProgram(ShakespeareParser.ProgramContext ctx);
}