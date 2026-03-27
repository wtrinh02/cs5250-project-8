import java.io.*;
import java.util.*;

public class VMTranslator {

    public static void main(String[] args) throws Exception {

        if (args.length == 0) {
            System.out.println("Usage: java VMTranslator <input>");
            return;
        }

        File input = new File(args[0]);

        if (!input.exists()) {
            System.out.println("Error: file or directory not found: " + args[0]);
            return;
        }

        File output;

        if (input.isDirectory()) {
            output = new File(input, input.getName() + ".asm");
        } else {
            output = new File(input.getAbsolutePath().replace(".vm", ".asm"));
        }

        CodeWriter codeWriter = new CodeWriter(output);

        try {

            if (input.isDirectory()) {

                File[] allFiles = input.listFiles();
                List<File> vmList = new ArrayList<>();
                if (allFiles != null) {
                    for (File f : allFiles) {
                        if (f.getName().endsWith(".vm")) {
                            vmList.add(f);
                        }
                    }
                }
                File[] files = vmList.toArray(new File[0]);

                if (files.length == 0) {
                    System.out.println("No .vm files found.");
                    return;
                }

                Arrays.sort(files);

                boolean hasSys = false;
                for (File f : files) {
                    if (f.getName().equals("Sys.vm")) {
                        hasSys = true;
                        break;
                    }
                }

                if (hasSys) {
                    codeWriter.writeInit();
                }

                for (File file : files) {
                    Parser parser = new Parser(file.getAbsolutePath());
                    codeWriter.setFileName(file.getName().replace(".vm", ""));
                    translateFile(parser, codeWriter);
                }

            } else {

                Parser parser = new Parser(input.getAbsolutePath());
                codeWriter.setFileName(input.getName().replace(".vm", ""));
                translateFile(parser, codeWriter);
            }

        } finally {
            codeWriter.close();
        }
    }

    private static void translateFile(Parser parser, CodeWriter codeWriter) throws Exception {
        while (parser.hasMoreCommands()) {
            parser.advance();
            CommandType type = parser.commandType();

            if (type == CommandType.C_ARITHMETIC) {
                codeWriter.writeArithmetic(parser.arg1());
            } else if (type == CommandType.C_PUSH || type == CommandType.C_POP) {
                codeWriter.writePushPop(type, parser.arg1(), Integer.parseInt(parser.arg2()));
            } else {
                switch (type) {
                    case C_LABEL:
                        codeWriter.writeLabel(parser.arg1());
                        break;
                    case C_GOTO:
                        codeWriter.writeGoto(parser.arg1());
                        break;
                    case C_IF:
                        codeWriter.writeIf(parser.arg1());
                        break;
                    case C_FUNCTION:
                        codeWriter.writeFunction(parser.arg1(), Integer.parseInt(parser.arg2()));
                        break;
                    case C_CALL:
                        codeWriter.writeCall(parser.arg1(), Integer.parseInt(parser.arg2()));
                        break;
                    case C_RETURN:
                        codeWriter.writeReturn();
                        break;
                }
            }
        }
    }
}