import java.util.Map;
import java.util.HashMap;

class Environment {
    private final Map<String, Object> env = new HashMap<>(); 

    public void define(String name, Object value) {
        env.put(name, value); 
    }

    public void assign(Token name, Object value) {
        if (env.containsKey(name.lexeme)) 
            env.put(name.lexeme, value);
        else
            throw new RuntimeError(name, "Variable is not defined");
    }

    public Object get(Token name) {
        if (env.containsKey(name.lexeme))
            return env.get(name.lexeme);

        throw new RuntimeError(name, "Variable is not defined");
    }
}
