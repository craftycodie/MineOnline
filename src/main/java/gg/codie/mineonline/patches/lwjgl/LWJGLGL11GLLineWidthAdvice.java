package gg.codie.mineonline.patches.lwjgl;

import net.bytebuddy.asm.Advice;

// Keeps lines (such as the block outline) the same on-screen width when supersampling.
public class LWJGLGL11GLLineWidthAdvice {
    @Advice.OnMethodEnter
    static void intercept(@Advice.Argument(value = 0, readOnly = false) float width) {
        if (Supersampling.isActive())
            width *= Supersampling.SCALE;
    }
}
