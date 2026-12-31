import java.util.List;

class Parser {
    private final List<Token> tokens;
    private int curr = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    private Expr expr() {
        return equality();
    }

    private Expr equality() {
        Expr expr = comparison();

        while (match(TokenType.DEQUAL, TokenType.NEQUAL)) {
            Token op = previous();
            Expr right = comparison(); 
            expr = new Expr.Binary(expr, right, op);
        }
        
        return expr;
    }

    private Expr comparison() {
        Expr expr = term();

        while (match(TokenType.GREATER, TokenType.LESS, TokenType.GREATER_EQUAL, TokenType. LESS_EQUAL)) {
            Token op = previous();
            Expr right = term();
            expr = new Expr.Binary(expr, right, op);
        }
        
        return expr;
    }

    private Expr term() {
        Expr expr = factor();
        
        while (match(TokenType.PLUS, TokenType.MINUS)) {
            Token op = previous(); 
            Expr right = factor();
            expr = new Expr.Binary(expr, right, op);
        }

        return expr;
    }

    private Expr factor() {
        Expr expr = unary();

        while (match(TokenType.STAR, TokenType.SLASH)) {
            Token op = previous();
            Expr right = unary();
            expr = new Expr.Binary(expr, right, op);
        }

        return expr;
    }

    private Expr unary() {
        Expr expr;
        
        if (match(TokenType.NOT, TokenType.MINUS)) {
            Token op = previous();
            expr = new Expr.Unary(unary(), op);
        } else
            expr = primary();

        return expr;
    }

    private Expr primary() {
        if (match(TokenType.TRUE))
            return new Expr.Literal(true);
        if (match(TokenType.FALSE))
            return new Expr.Literal(false);
        if (match(TokenType.NIL))
            return new Expr.Literal(null);

        if (match(TokenType.NUM, TokenType.STRING))
            return new Expr.Literal(previous().lit);
        if (match(TokenType.LPAREN)) {
            Expr expr = expr();
            curr++;
            return new Expr.Grouping(expr);
        }

        return null;
    }

    private boolean match(TokenType... types) {
        Token currToken = tokens.get(curr);

        for (TokenType t : types) {
            if (currToken.type == t) {
                curr++;
                return true;
            }
        }

        return false;
    }

    private Token previous() {
        if (curr == 0)
            return null;
        return tokens.get(curr - 1);
    }
}
