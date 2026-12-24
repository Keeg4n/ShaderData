package shaderdata;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import shaderdata.loader.ShaderLoader;
import shaderdata.loader.UniformWriter;

/** Samples the sources every tick and writes the values before every frame. */
public final class DataFeed {
    private static final String FILE = "/shaders/data.txt";
    private static final float NANOS = 1e9F;
    private static final float LONGEST_FRAME = 0.25F;

    private final ShaderLoader loader;
    private final BindingParser parser;
    private final UniformWriter writer = new UniformWriter();

    private Object pack;
    private List<Binding> bindings = Collections.emptyList();
    private long lastFrame = System.nanoTime();

    DataFeed(ShaderLoader loader, BindingParser parser) {
        this.loader = loader;
        this.parser = parser;
    }

    List<Binding> bindings() {
        return bindings;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        reloadIfPackChanged();
        writer.forget();
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null || player.worldObj == null) return;
        for (Binding binding : bindings) binding.sample(player);
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START || bindings.isEmpty()) return;
        long now = System.nanoTime();
        float seconds = Math.min(LONGEST_FRAME, (now - lastFrame) / NANOS);
        lastFrame = now;
        for (Binding binding : bindings) binding.advance(seconds);
        if (Minecraft.getMinecraft().theWorld != null && loader.isReady()) writer.write(loader.programs(), bindings.size(),
            i -> bindings.get(i).uniform, i -> bindings.get(i).value());
    }

    private void reloadIfPackChanged() {
        Object current = loader.pack();
        if (current == pack) return;
        pack = current;
        bindings = Collections.emptyList();
        try (InputStream in = loader.open(FILE)) {
            if (in != null) bindings = parser.parse(in);
        } catch (IOException e) {
            ShaderData.LOG.error("Cannot read data.txt of the shader pack", e);
        }
        ShaderData.LOG.info("The shader pack asks for {} values", bindings.size());
    }
}
