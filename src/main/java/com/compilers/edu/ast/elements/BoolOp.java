package com.compilers.edu.ast.elements;

public enum BoolOp {
    EQ,
    NEQ,
    LT,
    GT,
    LTE,
    GTE
    ;

    public static BoolOp getOp(boolean lessThan, boolean negated) {
        if (lessThan) {
            if (negated) {
                return GTE; // "not less than" means >=
            }
            return LT;
        }
        if (negated) {
            return LTE; // "not greater than" means <=
        }
        return GT;
    }

}
