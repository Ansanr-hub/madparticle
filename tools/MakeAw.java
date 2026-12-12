import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;

/** 从 NeoForge AT + MC jar 生成 Fabric access widener（带描述符）。 */
public class MakeAw {
    record Rule(String action, String owner, String name, String desc) {}

    public static void main(String[] args) throws Exception {
        Path mc = Path.of(args[0]);
        Path at = Path.of(args[1]);
        Path out = Path.of(args[2]);
        List<Rule> rules = parseAt(at);
        List<String> lines = new ArrayList<>();
        lines.add("accessWidener\tv2\tofficial");
        try (ZipFile z = new ZipFile(mc.toFile())) {
            for (Rule r : rules) {
                String internal = r.owner().replace('.', '/');
                String entry = internal + ".class";
                ZipEntry e = z.getEntry(entry);
                if (e == null) continue;
                byte[] data = z.getInputStream(e).readAllBytes();
                ClassReader cr = new ClassReader(data);
                Set<String> emitted = new HashSet<>();
                cr.accept(new ClassVisitor(Opcodes.ASM9) {
                    @Override
                    public void visit(int v, int a, String name, String sig, String sup, String[] itf) {
                        if (r.name().equals("*")) emit(lines, emitted, "accessible\tclass\t" + internal);
                    }
                    @Override
                    public void visitInnerClass(String name, String outer, String inner, int a) {
                        if (name.replace('.', '/').equals(internal) && r.name().equals("*")) {
                            emit(lines, emitted, "accessible\tclass\t" + internal);
                        }
                    }
                    @Override
                    public FieldVisitor visitField(int a, String name, String d, String sig, Object value) {
                        if (match(r, name, d)) {
                            emit(lines, emitted, "accessible\tfield\t" + internal + "\t" + name + "\t" + d);
                            if (r.action().equals("mutable")) emit(lines, emitted, "mutable\tfield\t" + internal + "\t" + name + "\t" + d);
                        }
                        return null;
                    }
                    @Override
                    public MethodVisitor visitMethod(int a, String name, String d, String sig, String[] ex) {
                        if (match(r, name, d)) emit(lines, emitted, "accessible\tmethod\t" + internal + "\t" + name + "\t" + d);
                        return null;
                    }
                }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            }
        }
        Files.writeString(out, String.join("\n", lines) + "\n");
        System.out.println("AW rules: " + (lines.size() - 1));
    }

    static boolean match(Rule r, String name, String desc) {
        if (!r.name().equals("*") && !r.name().equals(name)) return false;
        return r.desc() == null || r.desc().equals(desc);
    }

    static void emit(List<String> lines, Set<String> seen, String s) {
        if (seen.add(s)) lines.add(s);
    }

    static List<Rule> parseAt(Path at) throws IOException {
        List<Rule> out = new ArrayList<>();
        for (String line : Files.readAllLines(at)) {
            String s = line.trim();
            if (s.isEmpty() || s.startsWith("#")) continue;
            String[] p = s.split("\\s+");
            if (p.length < 2) continue;
            if (!p[0].startsWith("public")) continue;
            String action = p[0].equals("public-f") ? "mutable" : "accessible";
            String owner = p[1].replace('.', '/');
            String name = p.length >= 3 ? p[2] : "*";
            String desc = null;
            int i = name.indexOf('(');
            if (i >= 0) { desc = name.substring(i); name = name.substring(0, i); }
            for (int j = 3; j < p.length; j++) if (p[j].startsWith("(") || p[j].startsWith("L")) desc = p[j];
            out.add(new Rule(action, owner, name, desc));
        }
        return out;
    }
}
