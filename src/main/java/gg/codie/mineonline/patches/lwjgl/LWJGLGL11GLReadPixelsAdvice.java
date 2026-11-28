package gg.codie.mineonline.patches.lwjgl;

import net.bytebuddy.asm.Advice;

// Screenshots read window-sized coordinates, so read from the scaled-down image in the window's back buffer.
public class LWJGLGL11GLReadPixelsAdvice {
    @Advice.OnMethodEnter
    static void enter() {
        Supersampling.resolve();
    }

    @Advice.OnMethodExit
    static void exit() {
        Supersampling.bind();
    }
}
