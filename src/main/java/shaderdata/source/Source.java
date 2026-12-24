package shaderdata.source;

import net.minecraft.entity.player.EntityPlayer;

/** One number about the game as the local player's client knows it. */
public interface Source {
    float read(EntityPlayer player);
}
