import java.util.List;
import java.util.ArrayList;

class Parser {
    private final List<Token> tokens;
    private int curr = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public List<Stmt> parse() {
        try {
            return program();
        } catch (ParseException e) {
            return null;
        }
    }

    private List<Stmt> program() {
        List<Stmt> stmts = new ArrayList<>();

        while (peek().type != TokenType.EOF)
            stmts.add(declaration());

        return stmts; 
    }

    private Stmt declaration() {
        if (match(TokenType.VAR))
            return varDeclaration();

        return stmt();
    }

    private Stmt varDeclaration() {
        consume(TokenType.ID, "Identifier expected");

        Token name = previous();

        Expr rhs = null;
        if (match(TokenType.EQUAL))
            rhs = expr();

        consume(TokenType.SEMI, "Expected ';' after declaration");

        return new Stmt.Declaration(name, rhs);
    }

    private Stmt stmt() {
        if (match(TokenType.PRINT))
            return printStmt();
        return expressionStmt();
    }

    private Stmt printStmt() {
        Expr expr = expr();
        consume(TokenType.SEMI, "Expected ';' after statement");
        return new Stmt.Print(expr);
    }

    private Stmt expressionStmt() {
        Expr expr = expr();
        consume(TokenType.SEMI, "Expected ';' after statement");
        return new Stmt.Expression(expr);
    }

    private Expr expr() {
        return assignment();
    }

    private Expr assignment() {
        Expr expr = equality();

        if (match(TokenType.EQUAL)) {
            Token equals = previous();
            Expr value = assignment();

            if (expr instanceof Expr.Access)
                return new Expr.Assignment(((Expr.Access)expr).name, value);

            error(equals, "Invalid assignment");
        }

        return expr;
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

        while (match(TokenType.GREATER, TokenType.LESS, TokenType.GREATER_EQUAL, TokenType.LESS_EQUAL)) {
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
            consume(TokenType.RPAREN, "Expected ')'");
            return new Expr.Grouping(expr);
        }

        if (match(TokenType.ID))
            return new Expr.Access(previous());

        throw error(peek(), "Expected expression");
    }

    private Token peek() {
        if (curr >= tokens.size())
            return null;
        return tokens.get(curr);
    }

    private boolean check(TokenType type) {
        if (curr >= tokens.size())
            return false;
        return tokens.get(curr).type == type;
    }

    private Token consume(TokenType type, String message) {
        if (check(type)) {
            curr++;
            return previous();
        }

        throw error(peek(), message);
    }

    private boolean match(TokenType... types) {
        if (curr >= tokens.size())
            return false;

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

    private void synchronize() {
        curr++;

        while (curr < tokens.size()) {
            if (previous().type == TokenType.SEMI)
                return;

            switch (peek().type) {
                case TokenType.VAR:
                case TokenType.FUN:
                case TokenType.CLASS:
                case TokenType.IF:
                case TokenType.FOR:
                case TokenType.WHILE:
                case TokenType.PRINT:
                case TokenType.RETURN:
                    return;
                default:
                    break;
            }

            curr++;
        }
    }

    private ParseException error(Token token, String message) {
        Lox.error(token.line, message);
        return new ParseException();
    }

    private static class ParseException extends RuntimeException {}
}
