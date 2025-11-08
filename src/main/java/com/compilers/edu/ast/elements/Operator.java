package com.compilers.edu.ast.elements;

import org.antlr.v4.runtime.ParserRuleContext;

import com.compilers.edu.ShakespeareParser.CubeExpressionContext;
import com.compilers.edu.ShakespeareParser.DivisionExpressionContext;
import com.compilers.edu.ShakespeareParser.MinusExpressionContext;
import com.compilers.edu.ShakespeareParser.ModuloExpressionContext;
import com.compilers.edu.ShakespeareParser.ProductExpressionContext;
import com.compilers.edu.ShakespeareParser.RootExpressionContext;
import com.compilers.edu.ShakespeareParser.SquareExpressionContext;
import com.compilers.edu.ShakespeareParser.SumExpressionContext;

public enum Operator {
    EXPONENT,
    TIMES,
    DIVIDE,
    MOD,
    PLUS,
    MINUS;

    public static Operator convertOp(ParserRuleContext arithm) {
        return switch(arithm) {
            case SquareExpressionContext _ -> EXPONENT;
            case CubeExpressionContext _ -> EXPONENT;
            case RootExpressionContext _ -> EXPONENT;
            case ProductExpressionContext _ -> TIMES;
            case DivisionExpressionContext _ -> DIVIDE;
            case ModuloExpressionContext _ -> MOD;
            case SumExpressionContext _ -> PLUS;
            case MinusExpressionContext _ -> MINUS;
            default -> {
                String name = arithm.getClass().getSimpleName();
                throw new IllegalArgumentException("Context "+name+" is not an operator");
            }
        };
    }

}
