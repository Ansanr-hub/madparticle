import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;

/** 校验 @At(target="Lowner;method(desc)ret") 指向的方法是否在 MC jar 中存在。 */
public class CheckInjectors {
    static Map<String, byte[]> mcClasses = new HashMap<>();

    public static void main(String[] args) throws Exception {
        try (ZipFile z = new ZipFile(args[1])) {
            var en = z.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                if (e.getName().endsWith(".class")) mcClasses.put(e.getName().substring(0, e.getName().length() - 6), z.getInputStream(e).readAllBytes());
            }
        }
        int ok = 0, bad = 0;
        try (ZipFile z = new ZipFile(args[0])) {
            var en = z.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                String n = e.getName();
                if (!n.startsWith("cn/ussshenzhou/madparticle/mixin/") || !n.endsWith(".class")) continue;
                List<String> targets = new ArrayList<>();
                new ClassReader(z.getInputStream(e).readAllBytes()).accept(new ClassVisitor(Opcodes.ASM9) {
                    @Override public AnnotationVisitor visitAnnotation(String d, boolean vis) {
                        if (!d.equals("Lorg/spongepowered/asm/mixin/Mixin;")) return null;
                        return targetsVisitor(targets);
                    }
                    @Override public MethodVisitor visitMethod(int a, String name, String desc, String sig, String[] ex) {
                        return new MethodVisitor(Opcodes.ASM9) {
                            @Override public AnnotationVisitor visitAnnotation(String d, boolean vis) {
                                if (!d.startsWith("Lorg/spongepowered/asm/mixin/inject/") &&
                                    !d.startsWith("Lorg/spongepowered/asm/mixin/injection/") &&
                                    !d.startsWith("Lcom/llamalad7/mixinextras/")) return null;
                                return injectorVisitor(targets);
                            }
                        };
                    }
                }, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                // 收集所有 At(target=...) 引用
                List<String> refs = new ArrayList<>();
                new ClassReader(z.getInputStream(e).readAllBytes()).accept(new ClassVisitor(Opcodes.ASM9) {
                    @Override public MethodVisitor visitMethod(int a, String name, String desc, String sig, String[] ex) {
                        return new MethodVisitor(Opcodes.ASM9) {
                            @Override public AnnotationVisitor visitAnnotation(String d, boolean vis) {
                                return injectorVisitor(refs);
                            }
                        };
                    }
                }, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                for (String ref : refs) {
                    boolean found = checkRef(ref);
                    System.out.println((found ? "OK   " : "MISS ") + n + " -> " + ref);
                    if (found) ok++; else bad++;
                }
            }
        }
        System.out.println("summary ok=" + ok + " bad=" + bad);
    }

    static AnnotationVisitor targetsVisitor(List<String> targets) {
        return new AnnotationVisitor(Opcodes.ASM9) {
            @Override public AnnotationVisitor visitArray(String name) {
                if (!name.equals("value") && !name.equals("targets")) return null;
                return new AnnotationVisitor(Opcodes.ASM9) {
                    @Override public void visit(String k, Object v) {
                        if (v instanceof Type t) targets.add(t.getInternalName());
                        else if (v instanceof String s) targets.add(s.replace('.', '/'));
                    }
                };
            }
            @Override public void visit(String name, Object v) {
                if (name.equals("targets") && v instanceof String s) targets.add(s.replace('.', '/'));
            }
        };
    }

    static AnnotationVisitor injectorVisitor(List<String> out) {
        return new AnnotationVisitor(Opcodes.ASM9) {
            @Override public AnnotationVisitor visitAnnotation(String name, String d) {
                if (!name.equals("at")) return null;
                return atCollector(out);
            }
            @Override public AnnotationVisitor visitArray(String name) {
                if (!name.equals("at")) return null;
                return new AnnotationVisitor(Opcodes.ASM9) {
                    @Override public AnnotationVisitor visitAnnotation(String k, String d) { return atCollector(out); }
                };
            }
        };
    }

    static AnnotationVisitor atCollector(List<String> out) {
        return new AnnotationVisitor(Opcodes.ASM9) {
            @Override public void visit(String name, Object v) {
                if (name.equals("target") && v instanceof String s) out.add(s);
            }
        };
    }

    static boolean checkRef(String ref) {
        int p = ref.indexOf(';');
        if (!ref.startsWith("L") || p < 0) return true; // 非方法引用，跳过
        String owner = ref.substring(1, p);
        if (owner.startsWith("java/") || owner.startsWith("javax/") || owner.startsWith("jdk/")
                || owner.startsWith("com/google/") || owner.startsWith("org/")) return true;
        String rest = ref.substring(p + 1);
        int q = rest.indexOf('(');
        if (q < 0) return true;
        String name = rest.substring(0, q);
        String desc = rest.substring(q);
        byte[] bytes = mcClasses.get(owner);
        if (bytes == null) return false;
        final boolean[] found = {false};
        new ClassReader(bytes).accept(new ClassVisitor(Opcodes.ASM9) {
            @Override public MethodVisitor visitMethod(int a, String m, String d, String s, String[] ex) {
                if (m.equals(name) && d.equals(desc)) found[0] = true;
                return null;
            }
        }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        return found[0];
    }
}
