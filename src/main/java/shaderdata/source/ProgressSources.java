package shaderdata.source;

import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.stats.StatList;

/** Achievements and statistics of the player, the server sends them by itself. */
final class ProgressSources {
    private ProgressSources() {
    }

    static void register(SourceCatalog catalog) {
        catalog.add("achievement", ProgressSources::achievement);
        catalog.add("stat", id -> player -> {
            StatBase stat = StatList.func_151177_a(id);
            return stat == null ? 0F : writer().writeStat(stat);
        });
    }

    /** Share of the listed achievements that are unlocked: 0 or 1 for a single one. */
    private static Source achievement(String arguments) {
        Set<String> ids = SourceCatalog.list(arguments);
        return player -> {
            int unlocked = 0;
            for (String id : ids) {
                if (isUnlocked(id)) unlocked++;
            }
            return (float) unlocked / ids.size();
        };
    }

    private static boolean isUnlocked(String id) {
        StatBase stat = StatList.func_151177_a(id);
        return stat instanceof Achievement && writer().hasAchievementUnlocked((Achievement) stat);
    }

    private static StatFileWriter writer() {
        return Minecraft.getMinecraft().thePlayer.getStatFileWriter();
    }
}
