package de.jakob.autoeat.client;

import de.jakob.autoeat.AutoEat;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BedBlock;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.event.level.NoteBlockEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = AutoEat.MODID, value = Dist.CLIENT)
public class KeyEventHandler {

    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(ResourceLocation.fromNamespaceAndPath(AutoEat.MODID, "main"));

    public static KeyMapping toggleAutoEatKey;

    // Register Key Mappings and Category
    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);

        toggleAutoEatKey = new KeyMapping("key.autoeat.toggle", GLFW.GLFW_KEY_N, CATEGORY);

        event.register(toggleAutoEatKey);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if(toggleAutoEatKey != null && toggleAutoEatKey.consumeClick()) {
            ClientEatHandler.isAutoEatEnabled = !ClientEatHandler.isAutoEatEnabled;

            Component message = ClientEatHandler.isAutoEatEnabled ?
                    Component.translatable("autoeat.enabled").withColor(0x86C965) :
                    Component.translatable("autoeat.disabled").withColor(0xD45959);

            Player player = Minecraft.getInstance().player;

            if(player == null) return;

            player.displayClientMessage(message, true);
        }
    }
}
