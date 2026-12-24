package shaderdata.source;

import java.util.Set;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.lib.research.PlayerKnowledge;
import thaumcraft.common.lib.research.ResearchManager;

/** Warp and research. The class is loaded only together with Thaumcraft. */
final class ThaumcraftSources {
    private ThaumcraftSources() {
    }

    static void register(SourceCatalog catalog) {
        catalog.addPlain("warp", player -> knowledge().getWarpTotal(player.getCommandSenderName()));
        catalog.addPlain("warp.temporary", player -> knowledge().getWarpTemp(player.getCommandSenderName()));
        catalog.add("research", ThaumcraftSources::research);
    }

    private static Source research(String arguments) {
        Set<String> keys = SourceCatalog.list(arguments);
        return player -> {
            int complete = 0;
            for (String key : keys) {
                if (ResearchManager.isResearchComplete(player.getCommandSenderName(), key)) complete++;
            }
            return (float) complete / keys.size();
        };
    }

    private static PlayerKnowledge knowledge() {
        return Thaumcraft.proxy.getPlayerKnowledge();
    }
}
