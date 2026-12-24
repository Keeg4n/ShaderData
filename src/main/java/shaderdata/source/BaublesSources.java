package shaderdata.source;

import baubles.api.BaublesApi;
import java.util.Set;
import net.minecraft.inventory.IInventory;

/** Worn baubles. The class is loaded only together with Baubles. */
final class BaublesSources {
    private BaublesSources() {
    }

    static void register(SourceCatalog catalog) {
        catalog.add("bauble", arguments -> {
            Set<String> items = SourceCatalog.list(arguments);
            return player -> {
                IInventory baubles = BaublesApi.getBaubles(player);
                int worn = 0;
                for (int slot = 0; slot < baubles.getSizeInventory(); slot++) {
                    if (PlayerSources.isAny(baubles.getStackInSlot(slot), items)) worn++;
                }
                return worn;
            };
        });
    }
}
