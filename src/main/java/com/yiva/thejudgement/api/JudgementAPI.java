package com.yiva.thejudgement.api;

import com.yiva.thejudgement.Config;
import com.yiva.thejudgement.entity.BeamEntity;
import com.yiva.thejudgement.entity.BeamEntity.Mode;
import com.yiva.thejudgement.item.JudgementStaffItem;
import com.yiva.thejudgement.network.ModMessages;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/** Session overrides. Call mutations on the logical server thread with an online player. */
@Mod.EventBusSubscriber(modid = "thejudgement")
public final class JudgementAPI {
    private JudgementAPI() {}
    private static final Map<UUID, CompoundTag> SERVER = new HashMap<>();
    private static final CompoundTag DEFAULTS = new CompoundTag();
    private static Sync client = new Sync(null, DEFAULTS);

    private static CompoundTag rules(Player p) {
        if (p.level().isClientSide) return p.getUUID().equals(client.id) ? client.data : DEFAULTS;
        return SERVER.getOrDefault(p.getUUID(), DEFAULTS);
    }

    private static CompoundTag edit(ServerPlayer p) {
        if (!p.getServer().isSameThread()) throw new IllegalStateException("Server thread required");
        return SERVER.computeIfAbsent(p.getUUID(), id -> new CompoundTag());
    }

    private static void sync(ServerPlayer p) {
        if (p instanceof net.minecraftforge.common.util.FakePlayer) return;
        ModMessages.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new Sync(p.getUUID(), rules(p).copy()));
    }

    public record Sync(UUID id, CompoundTag data) {
        public void encode(FriendlyByteBuf buf) {
            buf.writeUUID(id);
            buf.writeNbt(data);
        }

        public static Sync decode(FriendlyByteBuf buf) {
            return new Sync(buf.readUUID(), java.util.Objects.requireNonNull(buf.readNbt()));
        }

        public void handle(Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> client = this);
            context.get().setPacketHandled(true);
        }
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) sync(p);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            SERVER.remove(p.getUUID());
            BeamEntity.clearInput(p.getUUID());
        }
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent event) {
        SERVER.clear();
    }

    public static void resetRules(ServerPlayer p) {
        edit(p);
        BeamEntity.clearInput(p.getUUID());
        SERVER.remove(p.getUUID());
        sync(p);
    }

    public static void setModeEnabled(ServerPlayer p, Mode mode, boolean enabled) {
        edit(p).putBoolean("ban_" + mode.name(), !enabled);
        if (!enabled) BeamEntity.cancelMode(p.getUUID(), mode);
        sync(p);
    }

    public static boolean isModeEnabled(Player p, Mode mode) {
        return !rules(p).getBoolean("ban_" + mode.name());
    }

    public static void setEnergyRegen(ServerPlayer p, int value) {
        if (value < 0 || value > 1000000) throw new IllegalArgumentException("EnergyRegen");
        edit(p).putInt("EnergyRegen", value);
        sync(p);
    }

    public static int getEnergyRegen(Player p, ItemStack stack) {
        CompoundTag data = rules(p);
        return data.contains("EnergyRegen") ? data.getInt("EnergyRegen") : JudgementStaffItem.getRegenerationPerSecond(stack);
    }

    public static void setEnergyCost(ServerPlayer p, int value) {
        if (value < 0 || value > 1000000) throw new IllegalArgumentException("EnergyCost");
        edit(p).putInt("EnergyCost", value);
        sync(p);
    }

    public static int getEnergyCost(Player p) {
        CompoundTag data = rules(p);
        return data.contains("EnergyCost") ? data.getInt("EnergyCost") : JudgementStaffItem.ENERGY_COST;
    }

    public static void setDamagePerTick(ServerPlayer p, int value) {
        if (value < 0 || value > 1000000) throw new IllegalArgumentException("DamagePerTick");
        edit(p).putInt("DamagePerTick", value);
        sync(p);
    }

    public static int getDamagePerTick(Player p, ItemStack stack) {
        CompoundTag data = rules(p);
        return data.contains("DamagePerTick") ? data.getInt("DamagePerTick") : JudgementStaffItem.getDamagePerTick(stack);
    }

    public static void setChargeTime(ServerPlayer p, double value) {
        if (!Double.isFinite(value) || value < 0 || value > 600) throw new IllegalArgumentException("ChargeTime");
        edit(p).putDouble("ChargeTime", value);
        sync(p);
    }

    public static double getChargeTime(Player p) {
        CompoundTag data = rules(p);
        return data.contains("ChargeTime") ? data.getDouble("ChargeTime") : Config.getChargeTime();
    }

    public static void setFiringTime(ServerPlayer p, double value) {
        if (!Double.isFinite(value) || value < 0.05 || value > 600) throw new IllegalArgumentException("FiringTime");
        edit(p).putDouble("FiringTime", value);
        sync(p);
    }

    public static double getFiringTime(Player p) {
        CompoundTag data = rules(p);
        return data.contains("FiringTime") ? data.getDouble("FiringTime") : Config.getFiringTime();
    }

    public static void setBeamRadius(ServerPlayer p, double value) {
        if (!Double.isFinite(value) || value < 0.05 || value > 64) throw new IllegalArgumentException("BeamRadius");
        edit(p).putDouble("BeamRadius", value);
        sync(p);
    }

    public static double getBeamRadius(Player p) {
        CompoundTag data = rules(p);
        return data.contains("BeamRadius") ? data.getDouble("BeamRadius") : Config.getBeamRadius();
    }

    public static void setTargetRange(ServerPlayer p, double value) {
        if (!Double.isFinite(value) || value < 1 || value > 512) throw new IllegalArgumentException("TargetRange");
        edit(p).putDouble("TargetRange", value);
        sync(p);
    }

    public static double getTargetRange(Player p) {
        CompoundTag data = rules(p);
        return data.contains("TargetRange") ? data.getDouble("TargetRange") : Config.getBombTargetMaxRange();
    }

    public static void setHitRefund(ServerPlayer p, boolean enabled) {
        edit(p).putBoolean("disableHitRefund", !enabled);
        sync(p);
    }

    public static boolean isHitRefundEnabled(Player p) {
        return !rules(p).getBoolean("disableHitRefund");
    }

    public static void setFriendlyFire(ServerPlayer p, boolean enabled) {
        edit(p).putBoolean("disableFriendlyFire", !enabled);
        sync(p);
    }

    public static boolean isFriendlyFireEnabled(Player p) {
        return !rules(p).getBoolean("disableFriendlyFire");
    }

    public static void setSlowdown(ServerPlayer p, boolean enabled) {
        edit(p).putBoolean("disableSlowdown", !enabled);
        sync(p);
    }

    public static boolean isSlowdownEnabled(Player p) {
        return !rules(p).getBoolean("disableSlowdown");
    }

    public static void setRapidFire(ServerPlayer p, boolean enabled) {
        edit(p).putBoolean("disableRapidFire", !enabled);
        sync(p);
    }

    public static boolean isRapidFireEnabled(Player p) {
        return !rules(p).getBoolean("disableRapidFire");
    }

    /** Enables a temporary shared pool. Existing staff durability stays untouched. */
    public static void setMaxEnergy(ServerPlayer p, int max) {
        if (max < 1 || max > 1000000) throw new IllegalArgumentException("MaxEnergy");
        CompoundTag data = edit(p);
        if (!data.contains("max")) BeamEntity.clearInput(p.getUUID());
        data.putInt("energy", data.contains("max") ? Math.min(max, data.getInt("energy")) : max);
        data.putInt("max", max);
        sync(p);
    }

    public static int getMaxEnergy(Player p, ItemStack stack) {
        return rules(p).contains("max") ? rules(p).getInt("max") : stack.getMaxDamage();
    }

    public static int getEnergy(Player p, ItemStack stack) {
        return rules(p).contains("max") ? rules(p).getInt("energy") : JudgementStaffItem.getEnergy(stack);
    }

    public static boolean consumeEnergy(ServerPlayer p, ItemStack stack, int amount) {
        if (amount < 0 || !(stack.getItem() instanceof JudgementStaffItem) || getEnergy(p, stack) < amount) return false;
        if (!rules(p).contains("max")) return JudgementStaffItem.consumeEnergy(stack, amount);
        edit(p).putInt("energy", getEnergy(p, stack) - amount);
        sync(p);
        return true;
    }

    public static void restoreEnergy(ServerPlayer p, ItemStack stack, int amount) {
        if (amount <= 0 || !(stack.getItem() instanceof JudgementStaffItem)) return;
        if (!rules(p).contains("max")) {
            JudgementStaffItem.restoreEnergy(stack, amount);
            return;
        }
        int energy = getEnergy(p, stack);
        int gain = Math.min(amount, getMaxEnergy(p, stack) - energy);
        if (gain <= 0) return;
        edit(p).putInt("energy", energy + gain);
        sync(p);
    }

    public static void regenerate(ServerPlayer p, ItemStack stack) {
        // Only the first staff in inventory regenerates the shared pool.
        if (rules(p).contains("max")) {
            for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
                if (p.getInventory().getItem(i) == stack) break;
                if (p.getInventory().getItem(i).getItem() instanceof JudgementStaffItem) return;
            }
        }
        restoreEnergy(p, stack, getEnergyRegen(p, stack));
    }
}
