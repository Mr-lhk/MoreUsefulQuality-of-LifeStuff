package com.li.muqols.item;

import java.util.List;

import com.li.muqols.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 魔法飞行指环。飞行能力由 {@link FlightRingHandler} 在服务端按 tick 维护。
 */
public class FlightRingItem extends Item {
    public FlightRingItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (!Config.isMagicFlightRingEnabled()) {
            tooltip.add(Component.translatable("tooltip.muqols.disabled").withStyle(ChatFormatting.RED));
        }
    }
}
