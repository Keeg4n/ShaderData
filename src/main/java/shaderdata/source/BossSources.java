package shaderdata.source;

import java.util.Collections;
import java.util.Set;
import java.util.function.ToDoubleBiFunction;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.player.EntityPlayer;

/** Bosses only: a source for any mob or block would turn a shader pack into a radar. */
public final class BossSources {
    private static final float RANGE = 64F;
    /** Many mods do not mark their bosses, so a pack may name one by id. Weaker mobs and those behind walls are refused. */
    private static final float UNMARKED_BOSS_HEALTH = 100F;
    /** The only boss of a progression chain in the pack that is both unmarked and weak. */
    private static final String KNIGHT_PHANTOM = "TwilightForest.Knight Phantom";

    private BossSources() {
    }

    static void register(SourceCatalog catalog) {
        catalog.add("boss.near", arguments -> source(arguments, (player, boss) -> 1F - player.getDistanceToEntity(boss) / RANGE));
        catalog.add("boss.health", arguments -> source(arguments, (player, boss) -> boss.getHealth() / boss.getMaxHealth()));
        catalog.add("boss.data", BossSources::data);
    }

    /** A synchronized number of the boss: "20" or "20 id, id". Mods keep phases and timers there. */
    private static Source data(String arguments) {
        String[] parts = arguments.split("\\s+", 2);
        int index = Integer.parseInt(parts[0]);
        return source(parts.length > 1 ? parts[1] : "", (player, boss) -> watched(boss, index));
    }

    private static Source source(String arguments, ToDoubleBiFunction<EntityPlayer, EntityLivingBase> value) {
        Set<String> ids = arguments.isEmpty() ? Collections.<String>emptySet() : SourceCatalog.list(arguments);
        return player -> {
            EntityLivingBase boss = nearest(player, ids);
            return boss == null ? 0F : (float) value.applyAsDouble(player, boss);
        };
    }

    /** @return the closest boss of the given ids, or of all marked bosses when there are no ids; null when there is none */
    public static EntityLivingBase nearest(EntityPlayer player, Set<String> ids) {
        EntityLivingBase nearest = null;
        float distance = RANGE;
        for (Object entry : player.worldObj.loadedEntityList) {
            if (!(entry instanceof EntityLivingBase) || !isWanted(player, (EntityLivingBase) entry, ids)) continue;
            float away = player.getDistanceToEntity((EntityLivingBase) entry);
            if (away < distance) {
                nearest = (EntityLivingBase) entry;
                distance = away;
            }
        }
        return nearest;
    }

    private static boolean isWanted(EntityPlayer player, EntityLivingBase entity, Set<String> ids) {
        if (ids.isEmpty()) return entity instanceof IBossDisplayData;
        String id = EntityList.getEntityString(entity);
        return id != null && ids.contains(id) && (entity instanceof IBossDisplayData || isUnmarkedBoss(entity, id) && player.canEntityBeSeen(entity));
    }

    private static boolean isUnmarkedBoss(EntityLivingBase entity, String id) {
        return entity.getMaxHealth() >= UNMARKED_BOSS_HEALTH || id.equals(KNIGHT_PHANTOM);
    }

    private static float watched(EntityLivingBase boss, int index) {
        for (Object entry : boss.getDataWatcher().getAllWatched()) {
            DataWatcher.WatchableObject watched = (DataWatcher.WatchableObject) entry;
            if (watched.getDataValueId() == index) return watched.getObject() instanceof Number ? ((Number) watched.getObject()).floatValue() : 0F;
        }
        return 0F;
    }
}
