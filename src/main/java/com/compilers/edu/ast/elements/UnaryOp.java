package com.compilers.edu.ast.elements;

import com.compilers.edu.ShakespeareParser.CallExpressionContext;
import com.compilers.edu.ShakespeareParser.CubeExpressionContext;
import com.compilers.edu.ShakespeareParser.RootExpressionContext;
import com.compilers.edu.ShakespeareParser.SquareExpressionContext;
import com.compilers.edu.ShakespeareParser.ThriceExpressionContext;
import com.compilers.edu.ShakespeareParser.TwiceExpressionContext;
import com.compilers.edu.ShakespeareParser.Unary_opContext;
import com.compilers.edu.exceptions.InvalidElementException;

public enum UnaryOp {
    SQUARE,
    CUBE,
    TWICE,
    THRICE,
    ROOT,
    SPAWN;

    public static UnaryOp convertUnary(Unary_opContext arithm, long loc) {
        return switch(arithm) {
            case SquareExpressionContext _ -> SQUARE;
            case CubeExpressionContext _ -> CUBE;
            case RootExpressionContext _ -> ROOT;
            case TwiceExpressionContext _ -> TWICE;
            case ThriceExpressionContext _ -> THRICE;
            case CallExpressionContext _ -> SPAWN;
            default -> {
                throw new InvalidElementException(arithm.getText(), UnaryOp.class, loc);
            }
        };
    }

    /*             
 */


}
