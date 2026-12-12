import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;

public class CheckMixinTargets {
    public static void main(String[] args) throws Exception {
        Path modJar = Path.of(args[0]);
        Path mcJar = Path.of(args[1]);
        Set<String> mcClasses = new HashSet<>();
        try (ZipFile z = new ZipFile(mcJar.toFile())) {
            var en = z.entries();
            while (en.hasMoreElements()) {
                String n = en.nextElement().getName();
                if (n.endsWith(".class")) mcClasses.add(n.substring(0, n.length() - 6));
            }
        }
        int ok = 0, bad = 0;
        try (ZipFile z = new ZipFile(modJar.toFile())) {
            var en = z.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                String n = e.getName();
                if (!n.startsWith("cn/ussshenzhou/madparticle/mixin/") || !n.endsWith(".class")) continue;
                List<String> targets = new ArrayList<>();
                new ClassReader(z.getInputStream(e).readAllBytes()).accept(new ClassVisitor(Opcodes.ASM9) {
                    @Override
                    public AnnotationVisitor visitAnnotation(String desc, boolean visible) {
                        if (!desc.equals("Lorg/spongepowered/asm/mixin/Mixin;")) return null;
                        return new AnnotationVisitor(Opcodes.ASM9) {
                            @Override
                            public AnnotationVisitor visitArray(String name) {
                                if (!name.equals("value") && !name.equals("targets")) return null;
                                return new AnnotationVisitor(Opcodes.ASM9) {
                                    @Override
                                    public void visit(String ignored, Object v) {
                                        if (v instanceof Type t) targets.add(t.getInternalName());
                                        else if (v instanceof String s) targets.add(s.replace('.', '/'));
                                    }
                                };
                            }
                            @Override
                            public void visit(String name, Object v) {
                                if ((name.equals("value") || name.equals("targets"))) {
                                    if (v instanceof Type t) targets.add(t.getInternalName());
                                    else if (v instanceof String s) targets.add(s.replace('.', '/'));
                                }
                            }
                        };
                    }
                }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                if (targets.isEmpty()) {
                    System.out.println("NO_TARGET " + n);
                    bad++;
                    continue;
                }
                for (String t : targets) {
                    boolean found = mcClasses.contains(t) || mcClasses.contains(t.replace('$','.'));
                    System.out.println((found ? "OK   " : "MISS ") + n + " -> " + t);
                    if (found) ok++; else bad++;
                }
            }
        }
        System.out.println("summary ok=" + ok + " bad=" + bad);
    }
}
