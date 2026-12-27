package bedrockminer.bm.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class BmClient implements ClientModInitializer {

    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("bedrockminer", "category"));

    public static KeyMapping toggleMiner;

    @Override
    public void onInitializeClient() {
        toggleMiner = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.bedrockminer.toggle_miner",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_B,
                CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> Miner.onEndClientTick());
    }
}
