import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

class Lexer {
    private static Map<String, TokenType> reservedWords = new HashMap<>();

    static {
        reservedWords.put("and", TokenType.AND);
        reservedWords.put("or", TokenType.OR);
        reservedWords.put("for", TokenType.FOR);
        reservedWords.put("if", TokenType.IF);
        reservedWords.put("else", TokenType.ELSE);
        reservedWords.put("while", TokenType.WHILE);
        reservedWords.put("fun", TokenType.FUN);
        reservedWords.put("return", TokenType.RETURN);
        reservedWords.put("nil", TokenType.NIL);
        reservedWords.put("class", TokenType.CLASS);
        reservedWords.put("this", TokenType.THIS);
        reservedWords.put("super", TokenType.SUPER);
        reservedWords.put("true", TokenType.TRUE);
        reservedWords.put("false", TokenType.FALSE);
        reservedWords.put("var", TokenType.VAR);
        reservedWords.put("print", TokenType.PRINT);
    }

    private String source;

    private List<Token> tokens;

    int start = 0;
    int curr = 0;
    int line = 1;

    public Lexer(String source) {
        this.source = source;
        this.tokens = new ArrayList<>();
    }

    public Token nextToken() {
        if (curr >= source.length())
            return new Token(TokenType.EOF, "", line, null);

        int commentDepth = 0;
        while (curr < source.length()) {
            char c = source.charAt(curr++);
            switch (c) {
                case '(':
                    return new Token(TokenType.LPAREN, "(", line, null);
                case ')':
                    return new Token(TokenType.RPAREN, ")", line, null);
                case '{':
                    return new Token(TokenType.LBRACE, "{", line, null);
                case '}':
                    return new Token(TokenType.RBRACE, "}", line, null);
                case ',':
                    return new Token(TokenType.COMMA, ",", line, null);
                case '.':
                    return new Token(TokenType.DOT, ".", line, null);
                case ':':
                    return new Token(TokenType.COLON, ":", line, null);
                case ';':
                    return new Token(TokenType.SEMI, ";", line, null);
                case '?':
                    return new Token(TokenType.QUESTION, "?", line, null);
                case '+':
                    return new Token(TokenType.PLUS, "+", line, null);
                case '-':
                    return new Token(TokenType.MINUS, "-", line, null);
                case '<':
                    return match ('=') ? new Token(TokenType.LESS_EQUAL, "<=", line, null) : new Token(TokenType.LESS, "<", line, null);
                case '>':
                    return match('=') ? new Token(TokenType.GREATER_EQUAL, ">=", line, null) : new Token(TokenType.GREATER, ">", line, null);
                case '*':
                    return new Token(TokenType.STAR, "*", line, null);
                case '/':
                    if (match('/')) {
                        while (peek() != '\n' && peek() != '\0')
                            curr++;
                        break;
                    }
                    if (match('*')) {
                        commentDepth++;
                        while (curr < source.length() && commentDepth > 0) {
                            if (peek() == '*' && peek(1) == '/') {
                                commentDepth--;
                                curr += 2;
                            }
                            else if (peek() == '/' && peek(1) == '*') {
                                commentDepth++;
                                curr += 2;
                            }
                            else
                                curr++;
                        }
                        if (commentDepth != 0) {
                            Lox.error(line, "Unterminated comment");
                            return null;
                        }
                        break;
                    }
                    return new Token(TokenType.SLASH, "/", line, null);
                case '=':
                    return match('=') ? new Token(TokenType.DEQUAL, "==", line, null) : new Token(TokenType.EQUAL, "=", line, null);
                case '!':
                    return match('=') ? new Token(TokenType.NEQUAL, "!=", line, null) : new Token(TokenType.NOT, "!", line, null);
                case '"':
                    return string();
                case '\n':
                    line++;
                    break;
                case '\r':
                case '\t':
                case ' ':
                    break;
                default:
                    if (isDigit(c))
                        return num();
                    else if (isAlpha(c))
                        return id();
                    Lox.error(line, "Unexpected character");
                    return null;
            }
        }

        return null;
    }

    public List<Token> dumpTokens() {
        while (curr < source.length()) {
            Token t = nextToken();
            if (t != null)
                tokens.add(t);
        }

        tokens.add(new Token(TokenType.EOF, "", line, null));

        return tokens;
    }

    private char peek() {
        if (curr < source.length())
            return source.charAt(curr);
        return '\0';
    }

    private char peek(int lookahead) {
        if (curr + lookahead < source.length())
            return source.charAt(curr + lookahead);
        return '\0';
    }

    private boolean match(char c) {
        if (curr >= source.length() || source.charAt(curr) != c)
            return false;
        curr++;
        return true;
    }

    private Token string() {
        int start = curr;
        while (peek() != '"' && peek() != '\0') {
            if (peek() == '\n')
                line++;
            curr++;
        }
        if (peek() == '\0') {
            Lox.error(line, "Unterminated string");
            return null;
        }
        String lexeme = source.substring(start, curr++);
        return new Token(TokenType.STRING, lexeme, line, lexeme);
    }

    private Token num() {
        int start = curr - 1;

        while (isDigit(peek()))
            curr++;

        if (peek() == '.') {
            curr++;
            while (isDigit(peek()))
                curr++;
        }

        return new Token(TokenType.NUM, source.substring(start, curr), line, Double.parseDouble(source.substring(start, curr)));
    }

    private Token id() {
        int start = curr - 1;

        while (isAlphaNumeric(peek()))
            curr++;

        String lexeme = source.substring(start, curr);

        TokenType reservedWord = reservedWords.get(lexeme);
        if (reservedWord != null)
            return new Token(reservedWord, lexeme, line, null); 

        return new Token(TokenType.ID, lexeme, line, null);
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private boolean isAlpha(char c) {
        return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c == '_';
    }

    private boolean isAlphaNumeric(char c) {
        return isAlpha(c) || isDigit(c);
    }
}
