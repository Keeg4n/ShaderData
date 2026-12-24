package shaderdata.source;

import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumSkyBlock;

/** Dimension, time, sky and light around the player. */
final class WorldSources {
    private static final float DAY = 24000F;
    private static final float FULL_LIGHT = 15F;

    private WorldSources() {
    }

    static void register(SourceCatalog catalog) {
        catalog.add("dimension", WorldSources::dimension);
        catalog.addPlain("time", player -> player.worldObj.getWorldTime() % (long) DAY / DAY);
        catalog.addPlain("sun.x", player -> -MathHelper.sin(sunAngle(player)));
        catalog.addPlain("sun.y", player -> MathHelper.cos(sunAngle(player)));
        catalog.addPlain("moonPhase", player -> player.worldObj.getMoonPhase());
        catalog.addPlain("rain", player -> player.worldObj.getRainStrength(1F));
        catalog.addPlain("thunder", player -> player.worldObj.getWeightedThunderStrength(1F));
        catalog.addPlain("light.sky", player -> light(player, EnumSkyBlock.Sky));
        catalog.addPlain("light.block", player -> light(player, EnumSkyBlock.Block));
    }

    private static Source dimension(String arguments) {
        if (arguments.isEmpty()) return player -> player.dimension;
        Set<String> ids = SourceCatalog.list(arguments);
        return player -> SourceCatalog.flag(ids.contains(Integer.toString(player.dimension)));
    }

    private static float sunAngle(EntityPlayer player) {
        return player.worldObj.getCelestialAngle(1F) * 2F * (float) Math.PI;
    }

    private static float light(EntityPlayer player, EnumSkyBlock kind) {
        int x = MathHelper.floor_double(player.posX);
        int y = MathHelper.floor_double(player.posY);
        int z = MathHelper.floor_double(player.posZ);
        return player.worldObj.getSavedLightValue(kind, x, y, z) / FULL_LIGHT;
    }
}
