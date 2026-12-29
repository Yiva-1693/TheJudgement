package com.yiva.thejudgement.particle;

import com.yiva.thejudgement.TheJudgement;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModParticles {

    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.PARTICLE_TYPE, TheJudgement.MOD_ID);

    // 能量飘散粒子（持续阶段）
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ENERGY_SPARK =
            PARTICLES.register("energy_spark", () -> new SimpleParticleType(false));

    // 深渊残留微粒（蓄力与消散阶段）
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ABYSS_MOTE =
            PARTICLES.register("abyss_mote", () -> new SimpleParticleType(false));

    // 迸裂碎片粒子（消散阶段）
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> RIFT_SHARD =
            PARTICLES.register("rift_shard", () -> new SimpleParticleType(false));

    public static void register(IEventBus modEventBus) {
        PARTICLES.register(modEventBus);
        TheJudgement.LOGGER.info("Particles registered!");
    }
}
