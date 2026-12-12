import java.io.*;
import java.nio.file.*;
import net.fabricmc.loader.impl.lib.classtweaker.api.visitor.ClassTweakerVisitor;
import net.fabricmc.loader.impl.lib.classtweaker.reader.ClassTweakerReaderImpl;

public class CheckAw {
    public static void main(String[] args) throws Exception {
        byte[] data = Files.readAllBytes(Path.of(args[0]));
        ClassTweakerReaderImpl reader = new ClassTweakerReaderImpl(new ClassTweakerVisitor() {});
        reader.read(data, "official");
        System.out.println("AccessWidener OK");
    }
}
