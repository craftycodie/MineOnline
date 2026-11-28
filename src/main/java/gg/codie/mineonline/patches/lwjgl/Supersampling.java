package gg.codie.mineonline.patches.lwjgl;

import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GLContext;

import static org.lwjgl.opengl.EXTFramebufferBlit.*;
import static org.lwjgl.opengl.EXTFramebufferObject.*;

/**
 * 2x2 supersampling anti-aliasing.
 *
 * The game renders into an offscreen framebuffer twice the window's width and height.
 * Before each buffer swap, the framebuffer is scaled down into the window with linear filtering.
 *
 * MSAA is not used because old Minecraft packs block textures into one atlas and uses alpha test.
 * MSAA shades edge pixels at the pixel center, which can sample a transparent neighbouring tile,
 * so alpha test discards the pixel and the sky shows through block seams as dots.
 * Supersampling shades every sample, so it has no such problem.
 *
 * Hooks:
 * - Display.create: init()
 * - Display.update: resolve() before the swap, bind() after it.
 * - GL11.glViewport: scaleViewport() scales full-window viewports.
 * - GL11.glReadPixels: resolve() first so reads see the window-sized image, bind() after.
 * - GL11.glLineWidth: scaled so lines keep their on-screen width.
 */
public class Supersampling {
    public static final int SCALE = 2;

    // Set when the GL11 patch is applied. Without it viewports are not scaled, so supersampling must stay off.
    public static boolean patched = false;

    // The player's setting. The options menu can change it while the game runs; bind() applies it.
    public static boolean userEnabled = false;

    private static boolean active = false;
    private static int framebuffer = 0;
    private static int colorRenderbuffer = 0;
    private static int depthRenderbuffer = 0;

    // Window size the framebuffer is allocated for. 0 when nothing valid is allocated.
    private static int width = 0;
    private static int height = 0;

    // Last window size an allocation failed for, so it is not retried every frame.
    private static int failedWidth = -1;
    private static int failedHeight = -1;

    public static boolean isActive() {
        return active;
    }

    // True when the GPU and the patches allow supersampling in this game.
    public static boolean isSupported() {
        return framebuffer != 0;
    }

    // Call after Display.create, with the context current.
    public static void init() {
        if (!patched)
            return;

        try {
            ContextCapabilities caps = GLContext.getCapabilities();
            if (!caps.GL_EXT_framebuffer_object || !caps.GL_EXT_framebuffer_blit) {
                System.out.println("Supersampling unavailable: GL_EXT_framebuffer_object or GL_EXT_framebuffer_blit not supported.");
                return;
            }

            framebuffer = glGenFramebuffersEXT();
            colorRenderbuffer = glGenRenderbuffersEXT();
            depthRenderbuffer = glGenRenderbuffersEXT();

            bind();
        } catch (Throwable ex) {
            ex.printStackTrace();
            framebuffer = 0;
            active = false;
        }
    }

    private static boolean allocate(int windowWidth, int windowHeight) {
        windowWidth = Math.max(windowWidth, 1);
        windowHeight = Math.max(windowHeight, 1);

        int maxSize = GL11.glGetInteger(GL_MAX_RENDERBUFFER_SIZE_EXT);
        if (windowWidth * SCALE > maxSize || windowHeight * SCALE > maxSize) {
            System.out.println("Supersampling disabled at " + windowWidth + "x" + windowHeight + ": larger than GL_MAX_RENDERBUFFER_SIZE " + maxSize);
            width = 0;
            height = 0;
            return false;
        }

        glBindFramebufferEXT(GL_FRAMEBUFFER_EXT, framebuffer);

        glBindRenderbufferEXT(GL_RENDERBUFFER_EXT, colorRenderbuffer);
        glRenderbufferStorageEXT(GL_RENDERBUFFER_EXT, GL11.GL_RGBA8, windowWidth * SCALE, windowHeight * SCALE);
        glFramebufferRenderbufferEXT(GL_FRAMEBUFFER_EXT, GL_COLOR_ATTACHMENT0_EXT, GL_RENDERBUFFER_EXT, colorRenderbuffer);

        glBindRenderbufferEXT(GL_RENDERBUFFER_EXT, depthRenderbuffer);
        glRenderbufferStorageEXT(GL_RENDERBUFFER_EXT, GL14.GL_DEPTH_COMPONENT24, windowWidth * SCALE, windowHeight * SCALE);
        glFramebufferRenderbufferEXT(GL_FRAMEBUFFER_EXT, GL_DEPTH_ATTACHMENT_EXT, GL_RENDERBUFFER_EXT, depthRenderbuffer);

        glBindRenderbufferEXT(GL_RENDERBUFFER_EXT, 0);

        int status = glCheckFramebufferStatusEXT(GL_FRAMEBUFFER_EXT);
        glBindFramebufferEXT(GL_FRAMEBUFFER_EXT, 0);

        if (status != GL_FRAMEBUFFER_COMPLETE_EXT) {
            System.out.println("Supersampling disabled at " + windowWidth + "x" + windowHeight + ": framebuffer incomplete, status 0x" + Integer.toHexString(status));
            width = 0;
            height = 0;
            return false;
        }

        width = windowWidth;
        height = windowHeight;
        return true;
    }

    // Copy the supersampled image into the window's back buffer. Leaves the window framebuffer bound.
    public static void resolve() {
        if (!active)
            return;

        boolean scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        if (scissor)
            GL11.glDisable(GL11.GL_SCISSOR_TEST);

        glBindFramebufferEXT(GL_READ_FRAMEBUFFER_EXT, framebuffer);
        glBindFramebufferEXT(GL_DRAW_FRAMEBUFFER_EXT, 0);
        glBlitFramebufferEXT(0, 0, width * SCALE, height * SCALE, 0, 0, width, height, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_LINEAR);
        glBindFramebufferEXT(GL_FRAMEBUFFER_EXT, 0);

        if (scissor)
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
    }

    // Bind the supersampled framebuffer for the next frame, or the window framebuffer when supersampling is off.
    // Reallocates the framebuffer when the window size changed.
    public static void bind() {
        if (framebuffer == 0)
            return;

        if (!userEnabled) {
            setActive(false);
            return;
        }

        int windowWidth = Display.getWidth();
        int windowHeight = Display.getHeight();

        if (windowWidth != width || windowHeight != height) {
            if (windowWidth == failedWidth && windowHeight == failedHeight) {
                setActive(false);
                return;
            }

            if (!allocate(windowWidth, windowHeight)) {
                failedWidth = windowWidth;
                failedHeight = windowHeight;
                setActive(false);
                return;
            }

            failedWidth = -1;
            failedHeight = -1;
        }

        setActive(true);
        glBindFramebufferEXT(GL_FRAMEBUFFER_EXT, framebuffer);
    }

    private static void setActive(boolean newActive) {
        if (active != newActive)
            System.out.println("Supersampling " + (newActive ? "enabled: " + SCALE + "x" + SCALE : "disabled"));
        active = newActive;
        if (!active)
            glBindFramebufferEXT(GL_FRAMEBUFFER_EXT, 0);
    }

    // Full-window viewports are scaled up to cover the framebuffer.
    // Small viewports are left alone: the main menu panorama renders into a 256x256 viewport and copies
    // those pixels into a texture with glCopyTexSubImage2D, which must read the same unscaled region.
    public static boolean shouldScaleViewport(int viewportWidth, int viewportHeight) {
        if (!active)
            return false;
        return (viewportWidth == Display.getWidth() && viewportHeight == Display.getHeight())
                || viewportWidth > 256 || viewportHeight > 256;
    }
}
