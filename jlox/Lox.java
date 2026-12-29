import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;

import java.nio.charset.Charset;
import java.nio.file.Paths;
import java.nio.file.Files;

import java.util.List;

public class Lox {
    static boolean hadError = false;

    public static void main(String[] args) throws IOException {
        if (args.length > 1) {
            System.err.println("Usage: jlox [file name]");
            System.exit(64);
        } else if (args.length == 1) {
            runFile(args[0]);
        }
        else
            runPrompt();
    }  

    private static void runFile(String fileName) throws IOException {
        byte[] bytes = Files.readAllBytes(Paths.get(fileName)); 
        run(new String(bytes, Charset.defaultCharset()));
        if (hadError)
            System.exit(65);
    }

    private static void runPrompt() throws IOException {
        InputStreamReader inStream = new InputStreamReader(System.in);
        BufferedReader inReader = new BufferedReader(inStream);

        while (true) {
            hadError = false;
            System.out.print("$ ");
            String input = inReader.readLine();
            if (input == null)
                break;
            run(input);
        }
    }

    private static void run(String source) {
        Lexer lex = new Lexer(source);

        for (Token t : lex.dumpTokens()) {
            System.out.println(t);
        }
    }

    private static void report(int line, String where, String message) {
        System.err.printf("at line %d | Error %s: %s", line, where, message);
        hadError = true;
    }

    static void error(int line, String message) {
        report(line, "", message);
    }
}
