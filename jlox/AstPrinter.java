class AstPrinter implements Expr.ExprVisitor<String> {
    public String print(Expr expr) {
        return expr.accept(this);
    }

    public String visitBinary(Expr.Binary expr) {
        return parenthesize(expr.op.lexeme, expr.left, expr.right);
    }

    public String visitUnary(Expr.Unary expr) {
        return parenthesize(expr.op.lexeme, expr.expr);
    }

    public String visitGrouping(Expr.Grouping expr) {
        return parenthesize("group", expr.expr);
    }

    public String visitLiteral(Expr.Literal expr) {
        if (expr.lit == null)
            return "nil";
        return expr.lit.toString();
    }

    private String parenthesize(String op, Expr... exprs) {
        StringBuilder res = new StringBuilder(String.format("( %s", op));

        for (Expr expr : exprs)
            res.append(String.format(" %s", expr.accept(this)));
        res.append(" )");

        return res.toString();
    }
}
