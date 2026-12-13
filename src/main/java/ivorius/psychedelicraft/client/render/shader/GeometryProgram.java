package ivorius.psychedelicraft.client.render.shader;

import org.joml.Matrix4f;
import org.lwjgl.opengl.GL20;
import org.lwjgl.system.MemoryStack;

import java.util.HashMap;
import java.util.Map;

/** Uniform locations owned by one renderer program. Set values only while it is bound. */
public final class GeometryProgram implements GeometryEffects.UniformValues {
    private final int program;
    private final Map<String, Integer> locations = new HashMap<>();

    public GeometryProgram(int program) {
        this.program = program;
    }

    private int location(String name) {
        Integer cached = locations.get(name);
        if (cached != null) return cached;
        int location = GL20.glGetUniformLocation(program, name);
        locations.put(name, location);
        return location;
    }

    boolean hasGeometry() {
        return hasUniform("PS_Enabled");
    }

    boolean hasUniform(String name) {
        return location(name) >= 0;
    }

    @Override
    public void set(String name, float value) {
        int location = location(name);
        if (location >= 0) GL20.glUniform1f(location, value);
    }

    @Override
    public void set(String name, float x, float y, float z) {
        int location = location(name);
        if (location >= 0) GL20.glUniform3f(location, x, y, z);
    }

    @Override
    public void set(String name, float x, float y, float z, float w) {
        int location = location(name);
        if (location >= 0) GL20.glUniform4f(location, x, y, z, w);
    }

    void setMatrix(String name, Matrix4f value) {
        int location = location(name);
        if (location < 0) return;
        try (var stack = MemoryStack.stackPush()) {
            GL20.glUniformMatrix4fv(location, false, value.get(stack.mallocFloat(16)));
        }
    }
}
