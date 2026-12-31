JFILES := jlox/Lox.java jlox/TokenType.java jlox/Token.java jlox/Lexer.java jlox/Parser.java jlox/Expr.java jlox/AstPrinter.java

.PHONY: jlox
jlox: $(JFILES)
	javac -d build $(JFILES)
