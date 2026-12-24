package shaderdata;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.client.ClientCommandHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import shaderdata.loader.ShaderLoader;
import shaderdata.source.SourceCatalog;

/** Hands game data to the uniforms of a shader pack. The pack itself lists what it needs in shaders/data.txt. */
@Mod(modid = ShaderData.MODID, name = "Shader Data", version = ShaderData.VERSION, acceptableRemoteVersions = "*")
public final class ShaderData {
    public static final String MODID = "shaderdata";
    public static final String VERSION = "1.0.0";
    public static final Logger LOG = LogManager.getLogger(MODID);

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        if (!event.getSide().isClient()) return;
        ShaderLoader loader = ShaderLoader.find();
        if (loader == null) {
            LOG.info("No supported shader loader, nothing to do");
            return;
        }
        DataFeed feed = new DataFeed(loader, new BindingParser(SourceCatalog.create()));
        FMLCommonHandler.instance().bus().register(feed);
        ClientCommandHandler.instance.registerCommand(new DataCommand(feed));
    }
}
