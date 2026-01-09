package de.jakob.autoeat.client;

import de.jakob.autoeat.AutoEat;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = AutoEat.MODID, value = Dist.CLIENT)
public class ClientEatHandler {

    public static boolean isAutoEatEnabled = false;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if(!isAutoEatEnabled) return;

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        if(player == null || mc.level == null) return;

        if(!player.getFoodData().needsFood()) return;

        ItemStack foodItem = getValidFoodItemFromOffhand(player);
        if(mc.screen == null) {
            if(foodItem == null) {
                // Release if no valid food
                if(player.isUsingItem() && player.getUsedItemHand() == InteractionHand.OFF_HAND) {
                    KeyMapping.set(mc.options.keyUse.getKey(), false);
                }
                return;
            }

            // Check if already eating the offhand item
            if(player.isUsingItem() && player.getUsedItemHand() == InteractionHand.OFF_HAND) {
                // Continue holding right-click
                KeyMapping.set(mc.options.keyUse.getKey(), true);
                return;
            }

            // Start eating by "pressing" right-click
            KeyMapping.set(mc.options.keyUse.getKey(), true);
        }
        else {
            if(mc.gameMode != null) {
                InteractionResult result = mc.gameMode.useItem(player, InteractionHand.OFF_HAND);
                if(result.consumesAction()) {
                    mc.gameRenderer.itemInHandRenderer.itemUsed(InteractionHand.OFF_HAND);
                }
            }
        }
    }

    private static ItemStack getValidFoodItemFromOffhand(Player player) {
        if(player.getOffhandItem().has(DataComponents.FOOD)) {
            return player.getOffhandItem();
        }
        return null;
    }

}
