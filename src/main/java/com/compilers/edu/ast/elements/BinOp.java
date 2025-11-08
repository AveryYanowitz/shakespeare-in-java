package com.compilers.edu.ast.elements;

import com.compilers.edu.ShakespeareParser.Binary_opContext;
import com.compilers.edu.ShakespeareParser.DivisionExpressionContext;
import com.compilers.edu.ShakespeareParser.MinusExpressionContext;
import com.compilers.edu.ShakespeareParser.ModuloExpressionContext;
import com.compilers.edu.ShakespeareParser.ProductExpressionContext;
import com.compilers.edu.ShakespeareParser.SumExpressionContext;

public enum BinOp {
    TIMES,
    DIVIDE,
    MOD,
    PLUS,
    MINUS;

    public static BinOp convertBinary(Binary_opContext arithm) {
        return switch(arithm) {
            case ProductExpressionContext _ -> TIMES;
            case DivisionExpressionContext _ -> DIVIDE;
            case ModuloExpressionContext _ -> MOD;
            case SumExpressionContext _ -> PLUS;
            case MinusExpressionContext _ -> MINUS;
            default -> {
                String name = arithm.getClass().getSimpleName();
                throw new IllegalArgumentException("Context "+name+" is not a binary operator");
            }
        };
    }

}
