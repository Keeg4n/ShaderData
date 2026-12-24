package shaderdata.source;

import java.util.Set;
import java.util.function.ToDoubleFunction;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;

/** State of the player and what the player holds and wears. */
final class PlayerSources {
    private static final float FULL_BAR = 20F;
    private static final float FULL_AIR = 300F;
    private static final float TICKS = 20F;

    private PlayerSources() {
    }

    static void register(SourceCatalog catalog) {
        catalog.addPlain("health", player -> player.getHealth() / player.getMaxHealth());
        catalog.addPlain("food", player -> player.getFoodStats().getFoodLevel() / FULL_BAR);
        catalog.addPlain("air", player -> player.getAir() / FULL_AIR);
        catalog.addPlain("armor", player -> player.getTotalArmorValue() / FULL_BAR);
        catalog.addPlain("level", player -> player.experienceLevel);
        catalog.addPlain("height", player -> (float) player.posY);
        catalog.addPlain("hurt", player -> player.maxHurtTime == 0 ? 0F : (float) player.hurtTime / player.maxHurtTime);
        catalog.addPlain("absorption", player -> player.getAbsorptionAmount() / FULL_BAR);
        catalog.addPlain("riding", player -> SourceCatalog.flag(player.isRiding()));
        catalog.addPlain("burning", player -> SourceCatalog.flag(player.isBurning()));
        catalog.addPlain("underwater", player -> SourceCatalog.flag(player.isInsideOfMaterial(Material.water)));
        catalog.addPlain("sneaking", player -> SourceCatalog.flag(player.isSneaking()));
        catalog.addPlain("sprinting", player -> SourceCatalog.flag(player.isSprinting()));
        catalog.addPlain("flying", player -> SourceCatalog.flag(player.capabilities.isFlying));
        catalog.add("effect", arguments -> strongest(arguments, effect -> effect.getAmplifier() + 1));
        catalog.add("effect.time", arguments -> strongest(arguments, effect -> effect.getDuration() / TICKS));
        catalog.add("held", PlayerSources::held);
        catalog.add("wearing", PlayerSources::wearing);
        catalog.add("standing", arguments -> blockAt(arguments, -0.2));
        catalog.add("inside", arguments -> blockAt(arguments, 0.1));
    }

    /** The highest value among the active effects of the list, 0 without them. Takes ids and names like "potion.poison". */
    private static Source strongest(String arguments, ToDoubleFunction<PotionEffect> value) {
        Set<String> wanted = SourceCatalog.list(arguments);
        return player -> {
            double highest = 0;
            for (Object entry : player.getActivePotionEffects()) {
                PotionEffect effect = (PotionEffect) entry;
                if (isWanted(effect, wanted)) highest = Math.max(highest, value.applyAsDouble(effect));
            }
            return (float) highest;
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

    /** Only the block the player touches, blocks around are not available on purpose. */
    private static Source blockAt(String arguments, double aboveFeet) {
        Set<String> blocks = SourceCatalog.list(arguments);
        return player -> {
            int x = MathHelper.floor_double(player.posX);
            int y = MathHelper.floor_double(player.boundingBox.minY + aboveFeet);
            int z = MathHelper.floor_double(player.posZ);
            return SourceCatalog.flag(blocks.contains(Block.blockRegistry.getNameForObject(player.worldObj.getBlock(x, y, z))));
        };
    }

    static boolean isAny(ItemStack stack, Set<String> items) {
        return stack != null && items.contains(Item.itemRegistry.getNameForObject(stack.getItem()));
    }
}
