class Token {
    final private TokenType type;
    final private String lexeme;
    final private int line;
    final private Object lit;

    public Token(TokenType type, String lexeme, int line, Object lit) {
        this.type = type;
        this.lexeme = lexeme;
        this.line = line;
        this.lit = lit;
    }

    public String toString() {
        return String.format("%s Token: %n\tLexeme: %s%n\tLine: %d%n", type.name(), lexeme, line);
    }
}
