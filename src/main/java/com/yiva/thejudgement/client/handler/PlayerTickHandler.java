package com.yiva.thejudgement.client.handler;

import com.yiva.thejudgement.api.JudgementAPI;
import com.yiva.thejudgement.item.JudgementStaffItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;


@net.neoforged.fml.common.EventBusSubscriber(modid = "thejudgement", value = Dist.CLIENT)
public class PlayerTickHandler {

    private static final net.minecraft.resources.ResourceLocation CHARGING_SLOWDOWN_ID = net.minecraft.resources.ResourceLocation.parse("thejudgement:slowdown");
    private static final AttributeModifier CHARGING_SLOWDOWN = new AttributeModifier(
            CHARGING_SLOWDOWN_ID,
            -0.6D,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
    );

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {


        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        ItemStack mainHand = player.getMainHandItem();
        boolean holdingStaff = mainHand.getItem() instanceof JudgementStaffItem;
        boolean isUsingStaff = holdingStaff
                && (InputHandler.isLeftCharging() || InputHandler.isRightCharging());
        boolean shouldSlowDown = holdingStaff && JudgementAPI.isSlowdownEnabled(player)
                && InputHandler.shouldApplySlowdown(player.level().getGameTime());

        AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementSpeed == null) return;

        if (shouldSlowDown) {
            // ADD_MULTIPLIED_TOTAL 的 -0.6 会保留当前移动速度的 40%，兼容其他速度效果。
            if (movementSpeed.getModifier(CHARGING_SLOWDOWN_ID) == null) {
                movementSpeed.addTransientModifier(CHARGING_SLOWDOWN);
            }
            player.swingTime = 10;
        } else {
            movementSpeed.removeModifier(CHARGING_SLOWDOWN_ID);
        }

        if (isUsingStaff) {
            player.swingTime = 10;
        }
    }
}
