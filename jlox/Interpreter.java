import java.util.List;

class Interpreter implements Expr.ExprVisitor<Object>, Stmt.StmtVisitor<Void> {
    private final Environment env = new Environment();

    public void interpret(List<Stmt> program) {
        for (Stmt stmt : program) {
            try {
                execute(stmt);
            } catch (RuntimeError e) {
                Lox.runtimeError(e);
            }
        }
    }

    private void execute(Stmt stmt) {
        stmt.accept(this);
    }

    public Void visitDeclaration(Stmt.Declaration stmt) {
        Token name = stmt.name;
        Object value = null;
        if (stmt.value != null)
            value = evaluate(stmt.value);
        env.define(name.lexeme, value);

        return null;
    }

    public Void visitPrint(Stmt.Print stmt) {
        Object value = evaluate(stmt.expr);
        System.out.println(asString(value));

        return null;
    }

    public Void visitExpression(Stmt.Expression stmt) {
        Object value = evaluate(stmt.expr);

        return null;
    }

    private Object evaluate(Expr expr) {
        return expr.accept(this);
    }

    public Object visitBinary(Expr.Binary expr) {
        Object left = evaluate(expr.left);
        Object right = evaluate(expr.right);

        switch (expr.op.type) {
            case TokenType.MINUS:
                checkNumberOperands(expr.op, left, right);
                return (double)left - (double)right;
            case TokenType.STAR:
                checkNumberOperands(expr.op, left, right);
                return (double)left * (double)right;
            case TokenType.SLASH:
                checkNumberOperands(expr.op, left, right);
                return (double)left / (double)right;

            case TokenType.PLUS:
                if (left instanceof Double && right instanceof Double)
                    return (double)left + (double)right;
                if (left instanceof String && right instanceof String)
                    return (String)left + (String)right;

                throw new RuntimeError(expr.op, "Operand types must match");

            case TokenType.GREATER:
                checkNumberOperands(expr.op, left, right);
                return (double)left > (double)right;
            case TokenType.GREATER_EQUAL:
                checkNumberOperands(expr.op, left, right);
                return (double)left >= (double)right;
            case TokenType.LESS:
                checkNumberOperands(expr.op, left, right);
                return (double)left < (double)right;
            case TokenType.LESS_EQUAL:
                checkNumberOperands(expr.op, left, right);
                return (double)left <= (double)right;
            case TokenType.DEQUAL:
                return isEqual(left, right);
            case TokenType.NEQUAL:
                return !isEqual(left, right);
        }

        return null;
    }

    public Object visitUnary(Expr.Unary expr) {
        switch (expr.op.type) {
            case TokenType.MINUS:
                checkNumberOperand(expr.op, expr.expr);
                return -(double)evaluate(expr.expr);
            case TokenType.NOT:
                return !isTruthy(evaluate(expr.expr));
        }

        return null;
    }

    public Object visitGrouping(Expr.Grouping expr) {
        return evaluate(expr.expr);
    }

    public Object visitLiteral(Expr.Literal expr) {
        return expr.lit;
    }

    public Object visitAssignment(Expr.Assignment expr) {
        Object value = evaluate(expr.value);
        env.assign(expr.name, value);
        return value;
    }

    public Object visitAccess(Expr.Access expr) {
        return env.get(expr.name);
    }

    private boolean isTruthy(Object obj) {
        if (obj == null)
            return false;
        if (obj instanceof Boolean)
            return (boolean)obj;
        return true;
    }

    private boolean isEqual(Object left, Object right) {
        if (left == null && right == null)
            return true;
        if (left == null)
            return false;
        return left.equals(right);
    }

    private void checkNumberOperand(Token op, Object value) {
        if (value instanceof Double)
            return;
        throw new RuntimeError(op, "Operand must be of type Number");
    }

    private void checkNumberOperands(Token op, Object left, Object right) {
        if (left instanceof Double && right instanceof Double)      
            return;
        throw new RuntimeError(op, "Operands must be of type Number");
    }

    private String asString(Object obj) {
        if (obj == null)
            return "nil";

        if (obj instanceof Double) {
            String res = obj.toString();
            if (res.endsWith(".0"))
                return res.substring(0, res.length() - 2);
            return res;
        }

        return obj.toString();
    }
}
