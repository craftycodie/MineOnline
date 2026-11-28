package gg.codie.mineonline.patches.lwjgl;

import gg.codie.common.utils.OSUtils;
import gg.codie.mineonline.Settings;
import net.bytebuddy.ByteBuddy;
import net.bytebuddy.asm.Advice;
import net.bytebuddy.dynamic.loading.ClassReloadingStrategy;
import net.bytebuddy.matcher.ElementMatchers;

import java.nio.ByteBuffer;

public class LWJGLGL11Patch {
    public static void init() {
        try {
            LWJGLGL11GLOrthoAdvice.guiScale = Settings.singleton.getGUIScale().getIntValue();

            new ByteBuddy()
                    .redefine(LWJGLGL11Patch.class.getClassLoader().loadClass("org.lwjgl.opengl.GL11"))
                    .visit(Advice.to(LWJGLGL11GLOrthoAdvice.class).on(ElementMatchers.named("glOrtho")))
                    .visit(Advice.to(LWJGLGL11GLTexSubImageAdvice.class).on(ElementMatchers.named("glTexSubImage2D").and(ElementMatchers.takesArguments(
                            int.class, int.class, int.class, int.class, int.class, int.class, int.class, int.class, ByteBuffer.class
                    ))))
                    .visit(Advice.to(LWJGLGL11GLViewportAdvice.class).on(ElementMatchers.named("glViewport")))
                    .visit(Advice.to(LWJGLGL11GLReadPixelsAdvice.class).on(ElementMatchers.named("glReadPixels")))
                    .visit(Advice.to(LWJGLGL11GLLineWidthAdvice.class).on(ElementMatchers.named("glLineWidth")))
                    .make()
                    .load(Class.forName("org.lwjgl.opengl.GL11").getClassLoader(), ClassReloadingStrategy.fromInstalledAgent());

            // Supersampling relies on the viewport and read pixels hooks above.
            // M1 already reads and redraws the frame in M1Fix, so leave it out there.
            Supersampling.patched = !OSUtils.isM1System();
            Supersampling.userEnabled = Settings.singleton.getSupersampling();
        } catch (ClassNotFoundException ex) {
            ex.printStackTrace();
        }
    }
}
