package com.li.muqols.item;

import java.util.List;
import java.util.Locale;

import com.li.muqols.Config;
import com.li.muqols.component.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 电力飞行指环。
 * 能量通过 NeoForge 的 {@code IEnergyStorage} 能力暴露，其他模组的充能设备可以直接为它充能。
 * 飞行逻辑和能量消耗由 {@link FlightRingHandler} 在服务端维护。
 */
public class ElectricFlightRingItem extends Item {
    /** 最大储能，240,000 FE。 */
    public static final int CAPACITY = 240_000;
    /** 每 tick 飞行消耗，20 FE/t（约 400 FE/s，满电可飞行 10 分钟）。 */
    public static final int DRAIN_PER_TICK = 20;
    /** 允许外部充能设备输入的最大速率。 */
    public static final int MAX_RECEIVE = 1_000;

    public ElectricFlightRingItem(Item.Properties properties) {
        super(properties);
    }

    public static int getEnergy(ItemStack stack) {
        return Mth.clamp(stack.getOrDefault(ModDataComponents.ENERGY.get(), 0), 0, CAPACITY);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.muqols.electric_flight_ring").withStyle(ChatFormatting.RED));

        int energy = getEnergy(stack);
        tooltip.add(Component.translatable("tooltip.muqols.electric_flight_ring.energy",
                formatEnergy(energy), formatEnergy(CAPACITY)).withStyle(ChatFormatting.AQUA));

        if (energy <= 0) {
            tooltip.add(Component.translatable("tooltip.muqols.electric_flight_ring.empty").withStyle(ChatFormatting.RED));
        }
        if (!Config.isElectricFlightRingEnabled()) {
            tooltip.add(Component.translatable("tooltip.muqols.disabled").withStyle(ChatFormatting.RED));
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getEnergy(stack) < CAPACITY;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getEnergy(stack) / CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x55FFFF;
    }

    private static Component formatEnergy(int energy) {
        return Component.literal(String.format(Locale.ROOT, "%,d", energy));
    }
}
