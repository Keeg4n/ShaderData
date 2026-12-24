package shaderdata.loader;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

/** Writes float uniforms. A program keeps them until it is linked again, so once before the frame is enough. */
public final class UniformWriter {
    private final Map<Integer, int[]> locations = new HashMap<>();

    /** Source of the value of a uniform by its index. */
    public interface Values {
        float get(int index);
    }

    /** Uniforms are looked up again after this: the loader may have linked new programs under old numbers. */
    public void forget() {
        locations.clear();
    }

    public void write(int[] programs, int count, IntFunction<String> names, Values values) {
        int active = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        for (int program : programs) {
            if (program == 0) continue;
            int[] found = locations.computeIfAbsent(program, id -> find(id, count, names));
            if (found.length > 0) write(program, found, values);
        }
        ARBShaderObjects.glUseProgramObjectARB(active);
    }

    private static void write(int program, int[] found, Values values) {
        ARBShaderObjects.glUseProgramObjectARB(program);
        for (int i = 0; i < found.length; i++) {
            if (found[i] >= 0) ARBShaderObjects.glUniform1fARB(found[i], values.get(i));
        }
    }

    /** @return the places of all uniforms, or an empty array when the program uses none of them */
    private static int[] find(int program, int count, IntFunction<String> names) {
        int[] found = new int[count];
        boolean any = false;
        for (int i = 0; i < count; i++) {
            found[i] = ARBShaderObjects.glGetUniformLocationARB(program, names.apply(i));
            any |= found[i] >= 0;
        }
        return any ? found : new int[0];
    }
}
