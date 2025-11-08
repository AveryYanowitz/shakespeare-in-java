package com.compilers.edu.ast.elements;

import com.compilers.edu.ShakespeareParser.ArithmeticContext;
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


    public static Operator convertOp(ArithmeticContext arithm) {
        return switch(arithm) {
            case SquareExpressionContext _ -> EXPONENT;
            case CubeExpressionContext _ -> EXPONENT;
            case RootExpressionContext _ -> EXPONENT;
            case ProductExpressionContext _ -> TIMES;
            case DivisionExpressionContext _ -> DIVIDE;
            case ModuloExpressionContext _ -> MOD;
            case SumExpressionContext _ -> PLUS;
            case MinusExpressionContext _ -> MINUS;
            default -> throw new IllegalArgumentException("Cannot process context "+arithm);
        };
    }

}
