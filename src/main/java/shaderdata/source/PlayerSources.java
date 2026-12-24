package shaderdata.source;

import java.util.Set;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

/** State of the player and what the player holds and wears. */
final class PlayerSources {
    private static final float FULL_BAR = 20F;
    private static final float FULL_AIR = 300F;

    private PlayerSources() {
    }

    static void register(SourceCatalog catalog) {
        catalog.addPlain("health", player -> player.getHealth() / player.getMaxHealth());
        catalog.addPlain("food", player -> player.getFoodStats().getFoodLevel() / FULL_BAR);
        catalog.addPlain("air", player -> player.getAir() / FULL_AIR);
        catalog.addPlain("armor", player -> player.getTotalArmorValue() / FULL_BAR);
        catalog.addPlain("level", player -> player.experienceLevel);
        catalog.addPlain("height", player -> (float) player.posY);
        catalog.addPlain("burning", player -> SourceCatalog.flag(player.isBurning()));
        catalog.addPlain("underwater", player -> SourceCatalog.flag(player.isInsideOfMaterial(Material.water)));
        catalog.addPlain("sneaking", player -> SourceCatalog.flag(player.isSneaking()));
        catalog.addPlain("sprinting", player -> SourceCatalog.flag(player.isSprinting()));
        catalog.addPlain("flying", player -> SourceCatalog.flag(player.capabilities.isFlying));
        catalog.add("effect", PlayerSources::effect);
        catalog.add("held", PlayerSources::held);
        catalog.add("wearing", PlayerSources::wearing);
    }

    /** Level of the strongest of the effects, 0 without them. Takes ids and names like "potion.poison". */
    private static Source effect(String arguments) {
        Set<String> wanted = SourceCatalog.list(arguments);
        return player -> {
            int level = 0;
            for (Object entry : player.getActivePotionEffects()) {
                PotionEffect effect = (PotionEffect) entry;
                if (isWanted(effect, wanted)) level = Math.max(level, effect.getAmplifier() + 1);
            }
            return level;
        };
    }

    private static boolean isWanted(PotionEffect effect, Set<String> wanted) {
        int id = effect.getPotionID();
        return wanted.contains(Integer.toString(id)) || wanted.contains(Potion.potionTypes[id].getName());
    }

    private static Source held(String arguments) {
        Set<String> items = SourceCatalog.list(arguments);
        return player -> SourceCatalog.flag(isAny(player.getHeldItem(), items));
    }

    /** Number of worn armour pieces from the list. */
    private static Source wearing(String arguments) {
        Set<String> items = SourceCatalog.list(arguments);
        return player -> {
            int worn = 0;
            for (ItemStack stack : player.inventory.armorInventory) {
                if (isAny(stack, items)) worn++;
            }
            return worn;
        };
    }

    private static boolean isAny(ItemStack stack, Set<String> items) {
        return stack != null && items.contains(Item.itemRegistry.getNameForObject(stack.getItem()));
    }
}
