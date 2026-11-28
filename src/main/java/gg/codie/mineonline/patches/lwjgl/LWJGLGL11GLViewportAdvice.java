package gg.codie.mineonline.patches.lwjgl;

import net.bytebuddy.asm.Advice;

// Scales full-window viewports up to the supersampled framebuffer size.
public class LWJGLGL11GLViewportAdvice {
    @Advice.OnMethodEnter
    static void intercept(@Advice.Argument(value = 0, readOnly = false) int x, @Advice.Argument(value = 1, readOnly = false) int y,
                          @Advice.Argument(value = 2, readOnly = false) int width, @Advice.Argument(value = 3, readOnly = false) int height) {
        if (Supersampling.shouldScaleViewport(width, height)) {
            x *= Supersampling.SCALE;
            y *= Supersampling.SCALE;
            width *= Supersampling.SCALE;
            height *= Supersampling.SCALE;
        }
    }
}
