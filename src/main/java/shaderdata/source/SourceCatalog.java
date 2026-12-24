package shaderdata.source;

import cpw.mods.fml.common.Loader;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/** All sources by the names used in data.txt. */
public final class SourceCatalog {
    private final Map<String, Function<String, Source>> factories = new HashMap<>();

    private SourceCatalog() {
    }

    public static SourceCatalog create() {
        SourceCatalog catalog = new SourceCatalog();
        catalog.addPlain("present", player -> 1F);
        catalog.add("mod", id -> constant(Loader.isModLoaded(id)));
        WorldSources.register(catalog);
        BiomeSources.register(catalog);
        PlayerSources.register(catalog);
        ProgressSources.register(catalog);
        BossSources.register(catalog);
        ModDataSources.register(catalog);
        if (Loader.isModLoaded("Baubles")) BaublesSources.register(catalog);
        if (Loader.isModLoaded("Thaumcraft")) ThaumcraftSources.register(catalog);
        return catalog;
    }

    public Source create(String name, String arguments) {
        Function<String, Source> factory = factories.get(name);
        if (factory == null) throw new IllegalArgumentException("unknown source \"" + name + "\"");
        return factory.apply(arguments);
    }

    /** A source with arguments. */
    void add(String name, Function<String, Source> factory) {
        factories.put(name, factory);
    }

    /** A source without arguments. */
    void addPlain(String name, Source source) {
        factories.put(name, arguments -> source);
    }

    static Set<String> list(String arguments) {
        Set<String> items = new LinkedHashSet<>();
        for (String item : arguments.split(",")) {
            if (!item.trim().isEmpty()) items.add(item.trim());
        }
        if (items.isEmpty()) throw new IllegalArgumentException("the source needs arguments");
        return items;
    }

    static float flag(boolean value) {
        return value ? 1F : 0F;
    }

    private static Source constant(boolean value) {
        return player -> flag(value);
    }
}
