package com.compilers.edu.ast.elements;

public enum BoolOp {
    EQ,
    NEQ,
    LT,
    GT,
    LTE,
    GTE
    ;

    /**
     * Get the inequality operator that corresponds semantically to the given booleans.
     * @param lessThan Are you asking if something is less than?
     * @param negated Are you negating whether it's less than?
     * @return LT, GT, LTE, or GTE
     */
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
