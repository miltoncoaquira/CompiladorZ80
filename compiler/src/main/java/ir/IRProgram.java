package ir;

import java.util.ArrayList;
import java.util.List;
import java.nio.file.*;
import java.io.IOException;

public class IRProgram {
    private final List<IRInstruction> instructions = new ArrayList<>();

    public void add(String op, String result, String arg1, String arg2) {
        instructions.add(new IRInstruction(op, result, arg1, arg2));
    }

    public void addLabel(String label) {
        instructions.add(IRInstruction.label(label));
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (IRInstruction i : instructions) {
            sb.append(i.toString()).append('\n');
        }
        return sb.toString();
    }

    public void writeTo(String path) throws IOException {
        Path p = Paths.get(path);
        if (p.getParent() != null) Files.createDirectories(p.getParent());
        Files.write(p, toString().getBytes());
    }

    public List<IRInstruction> getInstructions() {
        return instructions;
    }
}
