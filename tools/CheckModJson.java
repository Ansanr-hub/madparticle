import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.fabricmc.loader.impl.metadata.ModMetadataParser;
import net.fabricmc.loader.impl.metadata.VersionOverrides;
import net.fabricmc.loader.impl.metadata.DependencyOverrides;

/** 用 Fabric Loader 自己的解析器校验 fabric.mod.json。 */
public class CheckModJson {
    public static void main(String[] args) throws Exception {
        try (ZipFile z = new ZipFile(args[0])) {
            ZipEntry e = z.getEntry("fabric.mod.json");
            try (InputStream in = z.getInputStream(e)) {
                var metadata = ModMetadataParser.parseMetadata(in, e.getName(),
                        List.of(), new VersionOverrides(),
                        new DependencyOverrides(Path.of(System.getProperty("java.io.tmpdir"))), false);
                System.out.println("metadata OK: " + metadata.getId() + " " + metadata.getVersion());
            }
        }
    }
}
