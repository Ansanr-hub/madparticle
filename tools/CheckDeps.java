import java.nio.file.*;
import java.util.*;
import java.util.jar.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;

/** 扫描 jar 里所有 class 引用的类，报告运行 classpath 中缺失的引用。 */
public class CheckDeps {
    public static void main(String[] args) throws Exception {
        Path modJar = Path.of(args[0]);
        String cp = Files.readString(Path.of(args[1])).trim();

        Set<String> available = new HashSet<>();
        for (String p : cp.split(";")) {
            if (p.isBlank()) continue;
            Path path = Path.of(p);
            if (!Files.exists(path)) continue;
            try (ZipFile z = new ZipFile(path.toFile())) {
                var en = z.entries();
                while (en.hasMoreElements()) {
                    String n = en.nextElement().getName();
                    if (n.endsWith(".class")) available.add(n.substring(0, n.length() - 6));
                }
            } catch (Exception ignored) {
            }
        }
        try (ZipFile z = new ZipFile(modJar.toFile())) {
            var en = z.entries();
            while (en.hasMoreElements()) {
                String n = en.nextElement().getName();
                if (n.endsWith(".class")) available.add(n.substring(0, n.length() - 6));
            }
        }

        Map<String, Set<String>> missing = new HashMap<>();
        try (ZipFile z = new ZipFile(modJar.toFile())) {
            var en = z.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                String n = e.getName();
                if (!n.endsWith(".class")) continue;
                Set<String> refs = new HashSet<>();
                Remapper remapper = new Remapper() {
                    @Override
                    public String map(String internalName) {
                        refs.add(internalName);
                        return internalName;
                    }
                };
                new ClassReader(z.getInputStream(e).readAllBytes()).accept(
                        new ClassRemapper(new ClassWriter(0), remapper),
                        ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                for (String r : refs) {
                    if (r.startsWith("[") || r.startsWith("java/") || r.startsWith("javax/")
                            || r.startsWith("jdk/") || r.startsWith("sun/") || r.startsWith("com/sun/")) continue;
                    if (!available.contains(r)) {
                        missing.computeIfAbsent(r, k -> new HashSet<>()).add(n.substring(0, n.length() - 6));
                    }
                }
            }
        }
        System.out.println("missing classes: " + missing.size());
        missing.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue().size(), a.getValue().size()))
                .forEach(e -> {
                    System.out.println(e.getKey() + "  <- " + e.getValue().size() + " classes");
                    e.getValue().stream().sorted().limit(4).forEach(c -> System.out.println("    " + c));
                });
    }
}
