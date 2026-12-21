// Ported from Peanuts Native (GPL-3.0-or-later, see NOTICE.md): GpuGl's 1x1 pbuffer GLES probe,
// stripped of the launcher's Prefs/Readiness ties; the name shortening is Readiness.gpuName there.
package io.github.turnipdownloader;

import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.opengl.GLES20;
import android.util.Log;

/**
 * What this process can ask of the GPU without loading any Vulkan driver: GLES's renderer string
 * from a 1x1 pbuffer context ("Adreno (TM) 650"), asked once, off the main thread. The result is
 * cached for the process; every screen reads the same name.
 */
final class GpuProbe {
    private GpuProbe() {}

    private static volatile String name;

    /** The GPU's short name ("Adreno 650"), null until a probe has answered. */
    static String name() { return name; }

    /** This phone's GPU family ("6xx", "7xx", "8xx", "mali"), null when unknown (DriverMatch). */
    static String family() { return DriverMatch.family(name); }

    /** Asks GLES now. Call off the main thread. Returns (and caches) the short name, or null. */
    static String probe() {
        if (name != null) return name;
        String renderer = query();
        name = shortName(renderer);
        Log.i("turnip-downloader", "GLES renderer: " + renderer + " -> " + name);
        return name;
    }

    /** "Adreno (TM) 840" reads "Adreno 840"; null or blank: null. */
    static String shortName(String renderer) {
        if (renderer == null) return null;
        String s = renderer.replace("(TM)", "").replace("(R)", "").replaceAll("\\s+", " ").trim();
        return s.isEmpty() ? null : s;
    }

    /** The renderer of a 1x1 pbuffer context. The display stays initialized: the app may share it. */
    private static String query() {
        try {
            EGLDisplay d = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
            int[] v = new int[2];
            if (d == EGL14.EGL_NO_DISPLAY || !EGL14.eglInitialize(d, v, 0, v, 1)) return null;
            int[] attr = {EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT, EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT, EGL14.EGL_NONE};
            EGLConfig[] cf = new EGLConfig[1];
            int[] n = new int[1];
            if (!EGL14.eglChooseConfig(d, attr, 0, cf, 0, 1, n, 0) || n[0] < 1) return null;
            EGLContext ctx = EGL14.eglCreateContext(d, cf[0], EGL14.EGL_NO_CONTEXT, new int[] {EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE}, 0);
            if (ctx == EGL14.EGL_NO_CONTEXT) return null;
            EGLSurface s = EGL14.eglCreatePbufferSurface(d, cf[0], new int[] {EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE}, 0);
            String renderer = null;
            if (s != EGL14.EGL_NO_SURFACE && EGL14.eglMakeCurrent(d, s, s, ctx))
                renderer = GLES20.glGetString(GLES20.GL_RENDERER);
            EGL14.eglMakeCurrent(d, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
            if (s != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(d, s);
            EGL14.eglDestroyContext(d, ctx);
            return renderer;
        } catch (RuntimeException e) {
            Log.w("turnip-downloader", "GLES query: " + e);
            return null;
        }
    }
}
