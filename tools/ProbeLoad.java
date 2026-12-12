import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.util.*;

public class ProbeLoad {
    public static void main(String[] args) throws Exception {
        String cp = Files.readString(Path.of(args[0])).trim();
        List<URL> urls = new ArrayList<>();
        for (String p : cp.split(";")) {
            if (!p.isBlank()) urls.add(Path.of(p).toUri().toURL());
        }
        try (URLClassLoader cl = new URLClassLoader(urls.toArray(URL[]::new), null)) {
            String[] classes = {
                "cn.ussshenzhou.madparticle.MadParticleFabric",
                "cn.ussshenzhou.madparticle.MadParticleFabricClient",
                "cn.ussshenzhou.madparticle.MadParticle",
                "cn.ussshenzhou.madparticle.command.MadParticleCommand",
                "cn.ussshenzhou.madparticle.command.inheritable.ModCommandArgumentRegistry",
                "cn.ussshenzhou.madparticle.item.ModItemsRegistry",
                "cn.ussshenzhou.madparticle.item.component.ModDataComponent",
                "cn.ussshenzhou.madparticle.particle.ModParticleTypeRegistry",
                "cn.ussshenzhou.madparticle.particle.CustomParticleRegistry",
                "cn.ussshenzhou.madparticle.particle.render.OitRenderer",
                "cn.ussshenzhou.madparticle.designer.gui.DesignerScreen",
                "cn.ussshenzhou.madparticle.mixin.AttributesMixin",
                "cn.ussshenzhou.madparticle.mixin.CommandsMixin",
                "cn.ussshenzhou.madparticle.mixin.LocalCoordinatesAccessor",
                "cn.ussshenzhou.madparticle.mixin.MultiPackResourceManagerMixin",
                "cn.ussshenzhou.madparticle.mixin.WorldCoordinatesAccessor",
                "cn.ussshenzhou.madparticle.mixin.AbstractCommandBlockEditScreenMixin",
                "cn.ussshenzhou.madparticle.mixin.ClientLevelMixin",
                "cn.ussshenzhou.madparticle.mixin.EditBoxAccessor",
                "cn.ussshenzhou.madparticle.mixin.ParticleEngineAccessor",
                "cn.ussshenzhou.madparticle.mixin.ParticleEngineMixin",
                "cn.ussshenzhou.madparticle.mixin.ParticleGroupMixin",
                "cn.ussshenzhou.madparticle.mixin.ParticleMixin",
                "cn.ussshenzhou.madparticle.mixin.RenderPipelineBuilderMixin",
                "cn.ussshenzhou.madparticle.mixin.SuspendedParticleMixin",
                "cn.ussshenzhou.madparticle.mixin.TextureManagerAccessor",
                "cn.ussshenzhou.madparticle.mixin.GlCommandEncoderMixin"
            };
            for (String name : classes) {
                try {
                    Class<?> c = Class.forName(name, true, cl);
                    System.out.println("OK   " + name);
                } catch (Throwable t) {
                    System.out.println("FAIL " + name + " -> " + t.getClass().getSimpleName() + ": " + t.getMessage());
                    Throwable c = t.getCause();
                    while (c != null) {
                        System.out.println("   caused by " + c.getClass().getName() + ": " + c.getMessage());
                        c = c.getCause();
                    }
                }
            }
        }
    }
}
