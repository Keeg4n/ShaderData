package shaderdata;

import java.util.Collections;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import shaderdata.source.BossSources;

/** /shaderdata shows the values the pack gets and the names to use here; /shaderdata achievements lists the ids. */
final class DataCommand extends CommandBase {
    private final DataFeed feed;

    DataCommand(DataFeed feed) {
        this.feed = feed;
    }

    @Override
    public String getCommandName() {
        return "shaderdata";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/shaderdata [achievements]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return true;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length > 0 && args[0].equals("achievements")) {
            for (Object entry : AchievementList.achievementList) {
                Achievement achievement = (Achievement) entry;
                say(sender, achievement.statId + " - " + achievement.func_150951_e().getUnformattedText());
            }
            return;
        }
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        int x = MathHelper.floor_double(player.posX);
        int z = MathHelper.floor_double(player.posZ);
        say(sender, "dimension " + player.dimension + ", biome " + player.worldObj.getBiomeGenForCoords(x, z).biomeName);
        ItemStack held = player.getHeldItem();
        if (held != null) say(sender, "held " + Item.itemRegistry.getNameForObject(held.getItem()));
        EntityLivingBase boss = BossSources.nearest(player, Collections.<String>emptySet());
        if (boss != null) say(sender, "boss " + EntityList.getEntityString(boss));
        for (Binding binding : feed.bindings()) say(sender, String.format(Locale.ROOT, "%s = %.3f", binding.uniform, binding.value()));
    }

    private static void say(ICommandSender sender, String text) {
        ShaderData.LOG.info(text);
        sender.addChatMessage(new ChatComponentText(text));
    }
}
