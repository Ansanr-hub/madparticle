import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;
import java.util.zip.*;
import org.objectweb.asm.*;

/** 把 NeoForge AT 规则应用到 MC jar，生成仅用于 javac 的宽权限 jar。 */
public class WidenMc {
    record Rule(boolean makePublic, boolean mutable, String owner, String name, String desc) {}

    public static void main(String[] args) throws Exception {
        Path input = Path.of(args[0]);
        Path at = Path.of(args[1]);
        Path output = Path.of(args[2]);

        List<Rule> rules = new ArrayList<>();
        for (String line : Files.readAllLines(at)) {
            String s = line.trim();
            if (s.isEmpty() || s.startsWith("#")) continue;
            String[] parts = s.split("\\s+");
            if (parts.length < 2) continue;
            boolean pub = parts[0].equals("public") || parts[0].equals("public-f");
            boolean mutable = parts[0].equals("public-f");
            if (!pub) continue;
            String owner = parts[1].replace('.', '/');
            String name = parts.length >= 3 ? parts[2] : "*";
            String desc = null;
            int paren = name.indexOf('(');
            if (paren >= 0) {
                desc = name.substring(paren);
                name = name.substring(0, paren);
            }
            for (int i = 3; i < parts.length; i++) {
                if (parts[i].startsWith("(") || parts[i].startsWith("L")) desc = parts[i];
            }
            rules.add(new Rule(pub, mutable, owner, name, desc));
        }

        Files.createDirectories(output.getParent());
        try (ZipFile zin = new ZipFile(input.toFile());
             ZipOutputStream zout = new ZipOutputStream(Files.newOutputStream(output))) {
            Enumeration<? extends ZipEntry> en = zin.entries();
            byte[] buf = new byte[8192];
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                byte[] data = zin.getInputStream(e).readAllBytes();
                String n = e.getName();
                if (n.endsWith(".class")) {
                    String internal = n.substring(0, n.length() - 6);
                    List<Rule> forClass = new ArrayList<>();
                    for (Rule r : rules) {
                        if (r.owner().equals(internal) || r.owner().startsWith(internal + "$")) forClass.add(r);
                    }
                    if (!forClass.isEmpty()) {
                        ClassReader cr = new ClassReader(data);
                        ClassWriter cw = new ClassWriter(0);
                        cr.accept(new ClassVisitor(Opcodes.ASM9, cw) {
                            @Override
                            public void visit(int v, int a, String name, String sig, String sup, String[] itf) {
                                int na = a;
                                for (Rule r : forClass) if (r.name().equals("*")) na = makePublic(na);
                                super.visit(v, na, name, sig, sup, itf);
                            }
                            @Override
                            public void visitInnerClass(String name, String outer, String inner, int a) {
                                int na = a;
                                for (Rule r : forClass) {
                                    if (r.owner().equals(name.replace('.', '/'))) na = makePublic(na);
                                }
                                super.visitInnerClass(name, outer, inner, na);
                            }
                            @Override
                            public FieldVisitor visitField(int a, String name, String d, String sig, Object value) {
                                int na = a;
                                for (Rule r : forClass) {
                                    if (r.name().equals(name) || r.name().equals("*")) {
                                        na = makePublic(na);
                                        if (r.mutable()) na &= ~Opcodes.ACC_FINAL;
                                    }
                                }
                                return super.visitField(na, name, d, sig, value);
                            }
                            @Override
                            public MethodVisitor visitMethod(int a, String name, String d, String sig, String[] ex) {
                                int na = a;
                                for (Rule r : forClass) {
                                    boolean matchName = r.name().equals(name) || r.name().equals("*");
                                    boolean matchDesc = r.desc() == null || r.desc().equals(d);
                                    if (matchName && matchDesc) na = makePublic(na);
                                }
                                return super.visitMethod(na, name, d, sig, ex);
                            }
                        }, 0);
                        data = cw.toByteArray();
                    }
                }
                ZipEntry out = new ZipEntry(n);
                zout.putNextEntry(out);
                zout.write(data);
                zout.closeEntry();
            }
        }
    }

    static int makePublic(int a) {
        a &= ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED);
        return a | Opcodes.ACC_PUBLIC;
    }
}
