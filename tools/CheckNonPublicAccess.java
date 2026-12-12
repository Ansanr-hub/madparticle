import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;

/** 找出移植代码里对 MC 非 public 成员的引用，人工排查运行时 IllegalAccessError。 */
public class CheckNonPublicAccess {
    static class CInfo {
        String superName;
        Map<String, Integer> fields = new HashMap<>();
        Map<String, Integer> methods = new HashMap<>();
    }
    static Map<String, CInfo> mc = new HashMap<>();

    static String fk(String o, String n, String d) { return o + "|" + n + "|" + d; }
    static String mk(String o, String n, String d) { return o + "|" + n + "|" + d; }
    static boolean pub(int a) { return (a & Opcodes.ACC_PUBLIC) != 0; }

    static void loadMc(Path jar) throws Exception {
        try (ZipFile z = new ZipFile(jar.toFile())) {
            var en = z.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                if (!e.getName().endsWith(".class")) continue;
                CInfo ci = new CInfo();
                new ClassReader(z.getInputStream(e).readAllBytes()).accept(new ClassVisitor(Opcodes.ASM9) {
                    @Override public void visit(int v, int a, String n, String s, String sup, String[] itf) { ci.superName = sup; }
                    @Override public FieldVisitor visitField(int a, String n, String d, String s, Object v) { ci.fields.put(fk("", n, d), a); return null; }
                    @Override public MethodVisitor visitMethod(int a, String n, String d, String s, String[] ex) { ci.methods.put(mk("", n, d), a); return null; }
                }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                mc.put(e.getName().substring(0, e.getName().length() - 6), ci);
            }
        }
    }

    static int access(String owner, boolean field, String name, String desc) {
        Set<String> seen = new HashSet<>();
        String o = owner;
        while (o != null && seen.add(o)) {
            CInfo ci = mc.get(o);
            if (ci == null) return -1;
            String key = (field ? fk("", name, desc) : mk("", name, desc));
            Integer a = field ? ci.fields.get(key) : ci.methods.get(key);
            if (a != null) return a;
            o = ci.superName;
        }
        return -1;
    }

    public static void main(String[] args) throws Exception {
        loadMc(Path.of(args[1]));
        Map<String, Set<String>> out = new TreeMap<>();
        try (ZipFile z = new ZipFile(args[0])) {
            var en = z.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                String cn = e.getName();
                if (!cn.endsWith(".class")) continue;
                String cls = cn.substring(0, cn.length() - 6);
                new ClassReader(z.getInputStream(e).readAllBytes()).accept(new ClassVisitor(Opcodes.ASM9) {
                    @Override public MethodVisitor visitMethod(int a, String n, String d, String s, String[] ex) {
                        return new MethodVisitor(Opcodes.ASM9) {
                            @Override public void visitFieldInsn(int op, String owner, String name, String desc) {
                                if (owner.startsWith("net/minecraft/") || owner.startsWith("com/mojang/")) {
                                    int acc = access(owner, true, name, desc);
                                    if (acc >= 0 && !pub(acc)) add(cls, "FIELD " + owner + "." + name + ":" + desc);
                                }
                            }
                            @Override public void visitMethodInsn(int op, String owner, String name, String desc, boolean itf) {
                                if (name.equals("<init>")) return;
                                if (owner.startsWith("net/minecraft/") || owner.startsWith("com/mojang/")) {
                                    int acc = access(owner, false, name, desc);
                                    if (acc >= 0 && !pub(acc)) add(cls, "METHOD " + owner + "." + name + desc);
                                }
                            }
                        };
                    }
                }, 0);
            }
        }
        int total = 0;
        for (var e : out.entrySet()) {
            System.out.println(e.getKey());
            for (String s : e.getValue()) { System.out.println("   " + s); total++; }
        }
        System.out.println("non-public MC member refs: " + total);
    }

    static void add(String cls, String ref) {
        out.computeIfAbsent(cls, k -> new TreeSet<>()).add(ref);
    }
    static Map<String, Set<String>> out = new TreeMap<>();
}
