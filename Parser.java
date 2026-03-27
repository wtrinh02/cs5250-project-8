import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;


public class Parser {

    private Set<String> ARITHMETIC_COMMANDS = new HashSet<>(Arrays.asList("add", "sub", "neg", "eq", "gt",  "lt", "and", "or",  "not"));
    
    private List<String> commands;
    private int index;
    private String currentCommand;

    public Parser(String inputFile) throws IOException{
        commands = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int commentIndex = line.indexOf("//");
                if (commentIndex >= 0) {
                    line = line.substring(0, commentIndex);
                }
                line = line.trim();
                if (!line.isEmpty()) {
                    commands.add(line);
                }
            }
        }
        index          = -1;
        currentCommand = null;
    }

    public boolean hasMoreCommands(){
        return index < commands.size() - 1;
    }

    public void advance(){
        index++;
        currentCommand = commands.get(index);
    }

    public CommandType commandType(){
        String commandType = currentCommand.split("\\s+")[0];
        if(ARITHMETIC_COMMANDS.contains(commandType)){
            return CommandType.C_ARITHMETIC;
        }
        if(commandType.equals("push")){
            return CommandType.C_PUSH;
        }
        if(commandType.equals("pop")){
            return CommandType.C_POP;
        }
        if(commandType.equals("label")){
            return CommandType.C_LABEL;
        }
        if(commandType.equals("goto")){
            return CommandType.C_GOTO;
        }
        if(commandType.equals("if-goto")){
            return CommandType.C_IF;
        }
        if(commandType.equals("function")){
            return CommandType.C_FUNCTION;
        }
        if(commandType.equals("call")){
            return CommandType.C_CALL;
        }
        if(commandType.equals("return")){
            return CommandType.C_RETURN;
        }
        return null;
    }

    public String arg1(){
        String[] parts = currentCommand.split("\\s+");
        if(commandType().equals(CommandType.C_ARITHMETIC)){
            return parts [0];
        }
        return parts[1];
    }

    public String arg2(){
        return currentCommand.split("\\s+")[2];
    }

}
