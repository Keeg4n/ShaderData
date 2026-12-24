package shaderdata.source;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

/** Biomes as the share of the land around the player, so that an effect grows while walking in. */
final class BiomeSources {
    private static final int RADIUS = 16;
    private static final int STEP = 4;

    private BiomeSources() {
    }

    static void register(SourceCatalog catalog) {
        catalog.add("biome", arguments -> {
            Set<String> names = SourceCatalog.list(arguments);
            return player -> share(player, biome -> names.contains(biome.biomeName));
        });
        catalog.add("biomeType", arguments -> {
            Set<BiomeDictionary.Type> types = types(arguments);
            return player -> share(player, biome -> hasAny(biome, types));
        });
        catalog.addPlain("temperature", player -> biomeAt(player, 0, 0).temperature);
        catalog.addPlain("rainfall", player -> biomeAt(player, 0, 0).rainfall);
    }

    private static float share(EntityPlayer player, Predicate<BiomeGenBase> wanted) {
        int matches = 0;
        int total = 0;
        for (int dx = -RADIUS; dx <= RADIUS; dx += STEP) {
            for (int dz = -RADIUS; dz <= RADIUS; dz += STEP) {
                total++;
                if (wanted.test(biomeAt(player, dx, dz))) matches++;
            }
        }
        return (float) matches / total;
    }

    private static BiomeGenBase biomeAt(EntityPlayer player, int dx, int dz) {
        return player.worldObj.getBiomeGenForCoords(MathHelper.floor_double(player.posX) + dx, MathHelper.floor_double(player.posZ) + dz);
    }

    private static Set<BiomeDictionary.Type> types(String arguments) {
        Set<BiomeDictionary.Type> types = new HashSet<>();
        for (String name : SourceCatalog.list(arguments)) types.add(BiomeDictionary.Type.valueOf(name.toUpperCase(Locale.ROOT)));
        return types;
    }

    private static boolean hasAny(BiomeGenBase biome, Set<BiomeDictionary.Type> types) {
        for (BiomeDictionary.Type type : types) {
            if (BiomeDictionary.isBiomeOfType(biome, type)) return true;
        }
        return false;
    }
}
