package shaderdata.loader;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import shaderdata.ShaderData;

/** The only class that knows how ShadersModCore keeps its pack and programs. It only reads them. */
public final class ShaderLoader {
    private static final String SHADERS = "shadersmodcore.client.Shaders";
    private static final String PACK = "shadersmodcore.client.IShaderPack";

    private final Field initialized;
    private final Field programs;
    private final Field pack;
    private final Method open;

    private ShaderLoader() throws ReflectiveOperationException {
        Class<?> shaders = Class.forName(SHADERS);
        initialized = field(shaders, "isInitialized");
        programs = field(shaders, "programsID");
        pack = field(shaders, "shaderPack");
        open = Class.forName(PACK).getMethod("getResourceAsStream", String.class);
    }

    /** @return the installed loader, or null when there is none or its inside is different */
    public static ShaderLoader find() {
        try {
            return new ShaderLoader();
        } catch (ReflectiveOperationException e) {
            ShaderData.LOG.info("ShadersModCore is not available: {}", e.toString());
            return null;
        }
    }

    public boolean isReady() {
        return Boolean.TRUE.equals(get(initialized));
    }

    public int[] programs() {
        return (int[]) get(programs);
    }

    public Object pack() {
        return get(pack);
    }

    public InputStream open(String path) {
        Object current = pack();
        if (current == null) return null;
        try {
            return (InputStream) open.invoke(current, path);
        } catch (ReflectiveOperationException e) {
            ShaderData.LOG.error("Cannot open " + path + " of the shader pack", e);
            return null;
        }
    }

    private static Field field(Class<?> owner, String name) throws NoSuchFieldException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static Object get(Field field) {
        try {
            return field.get(null);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
