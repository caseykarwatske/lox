.PHONY: jlox
jlox: jlox/Lox.java jlox/TokenType.java jlox/Token.java jlox/Lexer.java
	javac -d build jlox/Lox.java jlox/TokenType.java jlox/Token.java jlox/Lexer.java
