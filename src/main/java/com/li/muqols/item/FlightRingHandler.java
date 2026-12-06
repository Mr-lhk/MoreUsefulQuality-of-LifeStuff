package com.li.muqols.item;

import com.li.muqols.Config;
import com.li.muqols.MoreUsefulQualityofLifeStuff;
import com.li.muqols.compat.curios.CuriosCompat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

/**
 * 两个飞行指环的飞行逻辑。
 * 魔法指环免费飞行，电力指环消耗自身能量。指环在主背包、副手或 Curios 的戒指槽中时，
 * 生存/冒险模式的玩家获得创造式飞行。使用 NeoForge 的 {@code neoforge:creative_flight} 属性，
 * 通过一个专属的临时修饰符授予/撤销，不会影响创造模式或其它模组提供的飞行。
 * 同时携带两个指环时魔法指环优先，电力指环不会被消耗。
 */
public final class FlightRingHandler {
    private static final ResourceLocation FLIGHT_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(MoreUsefulQualityofLifeStuff.MOD_ID, "flight_ring");
    private static final AttributeModifier FLIGHT_MODIFIER =
            new AttributeModifier(FLIGHT_MODIFIER_ID, 1.0D, AttributeModifier.Operation.ADD_VALUE);

    private FlightRingHandler() {
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        DeferredItem<FlightRingItem> magicHolder = ModItems.magicFlightRing();
        DeferredItem<ElectricFlightRingItem> electricHolder = ModItems.electricFlightRing();
        if (magicHolder == null && electricHolder == null) {
            return; // 注册总开关关闭
        }

        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight == null) {
            return;
        }

        if (player.isCreative() || player.isSpectator()) {
            removeFlight(player, flight);
            return;
        }

        ItemStack magicRing = null;
        if (magicHolder != null && Config.isMagicFlightRingEnabled()) {
            magicRing = findRing(player, magicHolder.get(), false);
        }

        ItemStack electricRing = null;
        if (magicRing == null && electricHolder != null && Config.isElectricFlightRingEnabled()) {
            electricRing = findRing(player, electricHolder.get(), true);
        }

        if (magicRing == null && electricRing == null) {
            removeFlight(player, flight);
            return;
        }

        if (!flight.hasModifier(FLIGHT_MODIFIER_ID)) {
            flight.addTransientModifier(FLIGHT_MODIFIER);
        }

        if (magicRing != null || electricRing == null) {
            return;
        }

        IEnergyStorage energy = electricRing.getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy == null) {
            removeFlight(player, flight);
            return;
        }

        // 只有真正处于飞行状态且离地时才消耗能量；站在地面时不消耗。
        if (!isFlying(player)) {
            return;
        }

        int drained = energy.extractEnergy(ElectricFlightRingItem.DRAIN_PER_TICK, false);
        if (drained <= 0 || energy.getEnergyStored() <= 0) {
            removeFlight(player, flight);
        }
    }

    @Nullable
    private static ItemStack findRing(ServerPlayer player, Item ring, boolean requireEnergy) {
        for (ItemStack stack : player.getInventory().items) {
            if (matches(stack, ring, requireEnergy)) {
                return stack;
            }
        }

        ItemStack offhand = player.getOffhandItem();
        if (matches(offhand, ring, requireEnergy)) {
            return offhand;
        }

        for (ItemStack stack : CuriosCompat.findRingStacks(player, ring)) {
            if (matches(stack, ring, requireEnergy)) {
                return stack;
            }
        }
        return null;
    }

    private static boolean matches(ItemStack stack, Item ring, boolean requireEnergy) {
        if (!stack.is(ring)) {
            return false;
        }
        if (!requireEnergy) {
            return true;
        }
        IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        return energy != null && energy.getEnergyStored() > 0;
    }

    private static boolean isFlying(ServerPlayer player) {
        return player.getAbilities().flying && !player.onGround();
    }

    private static void removeFlight(ServerPlayer player, AttributeInstance flight) {
        if (flight.hasModifier(FLIGHT_MODIFIER_ID)) {
            flight.removeModifier(FLIGHT_MODIFIER_ID);
        }
        if (!player.mayFly() && player.getAbilities().flying) {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
    }
}
