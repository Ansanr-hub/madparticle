import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;

/** 检查移植类是否覆盖了 MC 的 final 方法（会导致 IncompatibleClassChangeError）。 */
public class CheckFinalOverrides {
    static class Info {
        String superName;
        Set<String> finalMethods = new HashSet<>();
    }

    static Map<String, Info> classes = new HashMap<>();

    static String key(String name, String desc) { return name + desc; }

    static void loadFromJar(Path jar) throws Exception {
        try (ZipFile z = new ZipFile(jar.toFile())) {
            var en = z.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                if (!e.getName().endsWith(".class")) continue;
                Info info = new Info();
                new ClassReader(z.getInputStream(e).readAllBytes()).accept(new ClassVisitor(Opcodes.ASM9) {
                    @Override public void visit(int v, int a, String n, String sig, String sup, String[] itf) {
                        info.superName = sup;
                    }
                    @Override public MethodVisitor visitMethod(int a, String n, String d, String s, String[] ex) {
                        if ((a & Opcodes.ACC_FINAL) != 0) info.finalMethods.add(key(n, d));
                        return null;
                    }
                }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                classes.put(e.getName().substring(0, e.getName().length() - 6), info);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        loadFromJar(Path.of(args[1])); // MC first
        Path modJar = Path.of(args[0]);
        Map<String, Info> mod = new HashMap<>();
        try (ZipFile z = new ZipFile(modJar.toFile())) {
            var en = z.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                if (!e.getName().endsWith(".class")) continue;
                Info info = new Info();
                Set<String> methods = new HashSet<>();
                new ClassReader(z.getInputStream(e).readAllBytes()).accept(new ClassVisitor(Opcodes.ASM9) {
                    @Override public void visit(int v, int a, String n, String sig, String sup, String[] itf) { info.superName = sup; }
                    @Override public MethodVisitor visitMethod(int a, String n, String d, String s, String[] ex) {
                        methods.add(key(n, d));
                        return null;
                    }
                }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                info.finalMethods.addAll(methods);
                mod.put(e.getName().substring(0, e.getName().length() - 6), info);
            }
        }
        int bad = 0;
        for (var entry : mod.entrySet()) {
            String name = entry.getKey();
            Info info = entry.getValue();
            Set<String> seen = new HashSet<>();
            String sup = info.superName;
            while (sup != null && seen.add(sup)) {
                Info parent = classes.get(sup);
                if (parent == null) break;
                for (String m : info.finalMethods) {
                    if (parent.finalMethods.contains(m)) {
                        System.out.println("FINAL OVERRIDE " + name + " -> " + sup + " : " + m);
                        bad++;
                    }
                }
                sup = parent.superName;
            }
        }
        System.out.println("final override conflicts: " + bad);
    }
}
