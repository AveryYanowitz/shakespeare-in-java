package com.compilers.edu.ast.elements;

import com.compilers.edu.ShakespeareParser.CubeExpressionContext;
import com.compilers.edu.ShakespeareParser.RootExpressionContext;
import com.compilers.edu.ShakespeareParser.SquareExpressionContext;
import com.compilers.edu.ShakespeareParser.ThriceExpressionContext;
import com.compilers.edu.ShakespeareParser.TwiceExpressionContext;
import com.compilers.edu.ShakespeareParser.Unary_opContext;

public enum UnaryOp {
    SQUARE,
    CUBE,
    TWICE,
    THRICE,
    ROOT;

    public static UnaryOp convertUnary(Unary_opContext arithm) {
        return switch(arithm) {
            case SquareExpressionContext _ -> SQUARE;
            case CubeExpressionContext _ -> CUBE;
            case RootExpressionContext _ -> ROOT;
            case TwiceExpressionContext _ -> TWICE;
            case ThriceExpressionContext _ -> THRICE;
            default -> {
                String name = arithm.getClass().getSimpleName();
                throw new IllegalArgumentException("Context "+name+" is not a binary operator");
            }
        };
    }

    /*             
 */


}
