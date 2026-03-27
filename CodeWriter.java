import java.io.*;

public class CodeWriter {

    private BufferedWriter writer;
    private int labelCounter = 0;
    private String fileName;
    private String currentFunction = "";

    public CodeWriter(File outputFile) throws IOException {
        writer = new BufferedWriter(new FileWriter(outputFile));
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public void writeArithmetic(String command) throws IOException {
        switch (command) {
            case "add": binary("M=D+M"); break;
            case "sub": binary("M=M-D"); break;
            case "and": binary("M=D&M"); break;
            case "or":  binary("M=D|M"); break;
            case "neg": unary("M=-M"); break;
            case "not": unary("M=!M"); break;
            case "eq": compare("JEQ"); break;
            case "gt": compare("JGT"); break;
            case "lt": compare("JLT"); break;
        }
    }

    private void binary(String operation) throws IOException {
        writer.write("@SP\nAM=M-1\nD=M\nA=A-1\n" + operation + "\n");
    }

    private void unary(String operation) throws IOException {
        writer.write("@SP\nA=M-1\n" + operation + "\n");
    }

    private void compare(String jump) throws IOException {
        String labelTrue = "TRUE_" + labelCounter;
        String labelEnd = "END_" + labelCounter;
        labelCounter++;

        writer.write(
            "@SP\nAM=M-1\nD=M\nA=A-1\nD=M-D\n@" + labelTrue + "\nD;" + jump + "\n" +
            "@SP\nA=M-1\nM=0\n@" + labelEnd + "\n0;JMP\n" +
            "(" + labelTrue + ")\n@SP\nA=M-1\nM=-1\n" +
            "(" + labelEnd + ")\n"
        );
    }

    public void writePushPop(CommandType type, String segment, int index) throws IOException {

        if (type == CommandType.C_PUSH) {

            if (segment.equals("constant")) {
                writer.write("@" + index + "\nD=A\n");
            }

            else if (segment.equals("local")) {
                writer.write("@LCL\nD=M\n@" + index + "\nA=D+A\nD=M\n");
            }

            else if (segment.equals("argument")) {
                writer.write("@ARG\nD=M\n@" + index + "\nA=D+A\nD=M\n");
            }

            else if (segment.equals("this")) {
                writer.write("@THIS\nD=M\n@" + index + "\nA=D+A\nD=M\n");
            }

            else if (segment.equals("that")) {
                writer.write("@THAT\nD=M\n@" + index + "\nA=D+A\nD=M\n");
            }

            else if (segment.equals("temp")) {
                writer.write("@" + (5 + index) + "\nD=M\n");
            }

            else if (segment.equals("pointer")) {
                if (index == 0) writer.write("@THIS\nD=M\n");
                else writer.write("@THAT\nD=M\n");
            }

            else if (segment.equals("static")) {
                writer.write("@" + fileName + "." + index + "\nD=M\n");
            }

            writer.write("@SP\nA=M\nM=D\n@SP\nM=M+1\n");
        }

        else if (type == CommandType.C_POP) {

            if (segment.equals("local")) {
                writer.write("@LCL\nD=M\n@" + index + "\nD=D+A\n@R13\nM=D\n");
            }

            else if (segment.equals("argument")) {
                writer.write("@ARG\nD=M\n@" + index + "\nD=D+A\n@R13\nM=D\n");
            }

            else if (segment.equals("this")) {
                writer.write("@THIS\nD=M\n@" + index + "\nD=D+A\n@R13\nM=D\n");
            }

            else if (segment.equals("that")) {
                writer.write("@THAT\nD=M\n@" + index + "\nD=D+A\n@R13\nM=D\n");
            }

            else if (segment.equals("temp")) {
                writer.write("@SP\nAM=M-1\nD=M\n@" + (5 + index) + "\nM=D\n");
                return;
            }

            else if (segment.equals("pointer")) {
                writer.write("@SP\nAM=M-1\nD=M\n");
                if (index == 0) writer.write("@THIS\nM=D\n");
                else writer.write("@THAT\nM=D\n");
                return;
            }

            else if (segment.equals("static")) {
                writer.write("@SP\nAM=M-1\nD=M\n@" + fileName + "." + index + "\nM=D\n");
                return;
            }

            writer.write("@SP\nAM=M-1\nD=M\n@R13\nA=M\nM=D\n");
        }
    }

    public void writeLabel(String label) throws IOException {
        String fullLabel= "";
        if(currentFunction.isEmpty()){
            fullLabel = label;
        }
        else{
            fullLabel = currentFunction + "$" + label;
        }
        writer.write("(" + fullLabel + ")\n");
    }

    public void writeGoto(String label) throws IOException {
        String fullLabel= "";
        if(currentFunction.isEmpty()){
            fullLabel = label;
        }
        else{
            fullLabel = currentFunction + "$" + label;
        }
        writer.write("@" + fullLabel + "\n0;JMP\n");
    }

    public void writeIf(String label) throws IOException {
        String fullLabel= "";
        if(currentFunction.isEmpty()){
            fullLabel = label;
        }
        else{
            fullLabel = currentFunction + "$" + label;
        }
        writer.write("@SP\nAM=M-1\nD=M\n@" + fullLabel + "\nD;JNE\n");
    }

    public void writeFunction(String functionName, int nVars) throws IOException {
        currentFunction = functionName;
        writer.write("(" + functionName + ")\n");

        for (int i = 0; i < nVars; i++) {
            writer.write("@0\nD=A\n@SP\nA=M\nM=D\n@SP\nM=M+1\n");
        }
    }

    public void writeCall(String functionName, int nArgs) throws IOException {

        String returnLabel = "RETURN_" + labelCounter++;

        writer.write("@" + returnLabel + "\nD=A\n@SP\nA=M\nM=D\n@SP\nM=M+1\n");

        writer.write("@LCL\nD=M\n@SP\nA=M\nM=D\n@SP\nM=M+1\n");
        writer.write("@ARG\nD=M\n@SP\nA=M\nM=D\n@SP\nM=M+1\n");
        writer.write("@THIS\nD=M\n@SP\nA=M\nM=D\n@SP\nM=M+1\n");
        writer.write("@THAT\nD=M\n@SP\nA=M\nM=D\n@SP\nM=M+1\n");

        writer.write("@SP\nD=M\n@" + (nArgs + 5) + "\nD=D-A\n@ARG\nM=D\n");
        writer.write("@SP\nD=M\n@LCL\nM=D\n");

        writer.write("@" + functionName + "\n0;JMP\n");
        writer.write("(" + returnLabel + ")\n");
    }

    public void writeReturn() throws IOException {

        writer.write(
            "@LCL\nD=M\n@R13\nM=D\n" +
            "@5\nA=D-A\nD=M\n@R14\nM=D\n" +
            "@SP\nAM=M-1\nD=M\n@ARG\nA=M\nM=D\n" +
            "@ARG\nD=M+1\n@SP\nM=D\n" +
            "@R13\nAM=M-1\nD=M\n@THAT\nM=D\n" +
            "@R13\nAM=M-1\nD=M\n@THIS\nM=D\n" +
            "@R13\nAM=M-1\nD=M\n@ARG\nM=D\n" +
            "@R13\nAM=M-1\nD=M\n@LCL\nM=D\n" +
            "@R14\nA=M\n0;JMP\n"
        );
    }

    public void writeInit() throws IOException {
        writer.write("@256\nD=A\n@SP\nM=D\n");
        writeCall("Sys.init", 0);
    }

    public void close() throws IOException {
        writer.close();
    }
}