package shaderdata.source;

import java.lang.reflect.Field;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Numbers and flags other mods keep on the client. Fields are only read, no method of the mod is called.
 * The game itself, collections, worlds, entities and tiles are closed: through them a pack could watch what is around the player.
 */
final class ModDataSources {
    private static final Pattern PATH = Pattern.compile("([\\w.$]+):(\\w+(?:\\.\\w+)*)");

    private static final String[] CLOSED = {"java.", "javax.", "sun.", "net.minecraft.", "net.minecraftforge.", "cpw.mods.fml.", "com.mojang."};

    private ModDataSources() {
    }

    static void register(SourceCatalog catalog) {
        catalog.add("field", ModDataSources::staticField);
        catalog.add("player.data", ModDataSources::playerData);
    }

    /** "package.Class:staticField.field". */
    private static Source staticField(String arguments) {
        Matcher path = parse(arguments);
        String owner = path.group(1);
        if (isClosed(owner)) throw new IllegalArgumentException(owner + " is closed for shader packs");
        String[] names = path.group(2).split("\\.");
        return player -> number(follow(classOf(owner), null, names));
    }

    /** "properties:field.field" of the data a mod attached to the player. */
    private static Source playerData(String arguments) {
        Matcher path = parse(arguments);
        String id = path.group(1);
        String[] names = path.group(2).split("\\.");
        return player -> {
            Object properties = player.getExtendedProperties(id);
            return properties == null ? 0F : number(follow(properties.getClass(), properties, names));
        };
    }

    private static Matcher parse(String arguments) {
        Matcher path = PATH.matcher(arguments);
        if (!path.matches()) throw new IllegalArgumentException("expected \"owner:field\"");
        return path;
    }

    private static Class<?> classOf(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Object follow(Class<?> owner, Object start, String... names) {
        Class<?> type = owner;
        Object value = start;
        for (String name : names) {
            if (isClosed(type.getName()) || isPartOfWorld(value)) throw new IllegalStateException(type.getName() + " is closed for shader packs");
            value = read(find(type, name), value);
            if (value == null) return null;
            type = value.getClass();
        }
        return value;
    }

    private static boolean isClosed(String className) {
        for (String prefix : CLOSED) {
            if (className.startsWith(prefix)) return true;
        }
        return false;
    }

    private static boolean isPartOfWorld(Object value) {
        return value instanceof Entity || value instanceof TileEntity || value instanceof World;
    }

    private static Object read(Field field, Object owner) {
        try {
            field.setAccessible(true);
            return field.get(owner);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Field find(Class<?> type, String name) {
        for (Class<?> owner = type; owner != null && !isClosed(owner.getName()); owner = owner.getSuperclass()) {
            for (Field field : owner.getDeclaredFields()) {
                if (field.getName().equals(name)) return field;
            }
        }
        throw new IllegalStateException("no field " + name + " in " + type.getName());
    }

    private static float number(Object value) {
        return value instanceof Number ? ((Number) value).floatValue() : SourceCatalog.flag(Boolean.TRUE.equals(value));
    }
}
