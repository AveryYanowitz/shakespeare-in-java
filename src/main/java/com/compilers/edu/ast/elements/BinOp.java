package com.compilers.edu.ast.elements;

import com.compilers.edu.ShakespeareParser.Binary_opContext;
import com.compilers.edu.ShakespeareParser.DivisionExpressionContext;
import com.compilers.edu.ShakespeareParser.MinusExpressionContext;
import com.compilers.edu.ShakespeareParser.ModuloExpressionContext;
import com.compilers.edu.ShakespeareParser.ProductExpressionContext;
import com.compilers.edu.ShakespeareParser.SumExpressionContext;
import com.compilers.edu.exceptions.InvalidElementException;

public enum BinOp {
    TIMES,
    DIVIDE,
    MOD,
    PLUS,
    MINUS
    ;

    /**
     * Converts a concrete parse tree operation to an AST BinOp
     * @param arithm The ParserContext to convert
     * @param loc The location of the context (for exception handling)
     * @return The corresponding BinOp
     */
    public static BinOp convertBinary(Binary_opContext arithm, long loc) {
        return switch(arithm) {
            case ProductExpressionContext _ -> TIMES;
            case DivisionExpressionContext _ -> DIVIDE;
            case ModuloExpressionContext _ -> MOD;
            case SumExpressionContext _ -> PLUS;
            case MinusExpressionContext _ -> MINUS;
            default -> {
                throw new InvalidElementException(arithm.getText(), BinOp.class, loc);
            }
        };
    }

}
