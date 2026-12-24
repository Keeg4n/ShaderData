package shaderdata.source;

import java.util.Collections;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.player.EntityPlayer;

/** Bosses only: a source for any mob or block would turn a shader pack into a radar. */
final class BossSources {
    private static final float RANGE = 64F;

    private BossSources() {
    }

    static void register(SourceCatalog catalog) {
        catalog.add("boss.near", arguments -> {
            Set<String> ids = optionalList(arguments);
            return player -> {
                EntityLivingBase boss = nearest(player, ids);
                return boss == null ? 0F : 1F - player.getDistanceToEntity(boss) / RANGE;
            };
        });
        catalog.add("boss.health", arguments -> {
            Set<String> ids = optionalList(arguments);
            return player -> {
                EntityLivingBase boss = nearest(player, ids);
                return boss == null ? 0F : boss.getHealth() / boss.getMaxHealth();
            };
        });
    }

    private static Set<String> optionalList(String arguments) {
        return arguments.isEmpty() ? Collections.<String>emptySet() : SourceCatalog.list(arguments);
    }

    /** @param ids entity ids like "TwilightForest.Naga", empty for any boss */
    private static EntityLivingBase nearest(EntityPlayer player, Set<String> ids) {
        EntityLivingBase nearest = null;
        float distance = RANGE;
        for (Object entry : player.worldObj.loadedEntityList) {
            if (!(entry instanceof IBossDisplayData) || !(entry instanceof EntityLivingBase)) continue;
            Entity boss = (Entity) entry;
            float away = player.getDistanceToEntity(boss);
            if (away < distance && (ids.isEmpty() || ids.contains(EntityList.getEntityString(boss)))) {
                nearest = (EntityLivingBase) boss;
                distance = away;
            }
        }
        return nearest;
    }
}
