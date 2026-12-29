package com.yiva.thejudgement;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.config.ModConfigEvent;
import org.apache.commons.lang3.tuple.Pair;

@net.neoforged.fml.common.EventBusSubscriber(modid = TheJudgement.MOD_ID)
public class Config {

    public static final double TICKS_PER_SECOND = 20.0;

    // 通用配置实例
    public static final CommonConfig COMMON;
    public static final ModConfigSpec SPEC;

    static {
        // 使用 Pair 将配置对象与 Spec 绑定
        final Pair<CommonConfig, ModConfigSpec> specPair = new ModConfigSpec.Builder().configure(CommonConfig::new);
        COMMON = specPair.getLeft();
        SPEC = specPair.getRight();
    }

    // 内部静态类，存放具体配置字段
    public static class CommonConfig {
        public final ModConfigSpec.DoubleValue maxChargeDuration;

        // ---------- 激光本体基础属性 ----------
        public final ModConfigSpec.DoubleValue beamRadius;          // 光柱半径（格）

        // ---------- 三阶段时间配置（单位：秒） ----------
        public final ModConfigSpec.DoubleValue chargeTime;          // 第一阶段前摇时长
        public final ModConfigSpec.DoubleValue firingTime;          // 第二阶段持续时长
        public final ModConfigSpec.DoubleValue dissipateTime;       // 第三阶段消散时长

        // ---------- 左键轰炸模式 ----------
        public final ModConfigSpec.DoubleValue chaseSpeed; // 潜行左键追踪生物速度（格/秒）
        public final ModConfigSpec.DoubleValue bombSphereInitRadius; // 瞄准球初始半径
        public final ModConfigSpec.DoubleValue bombSphereGrowRate;   // 瞄准球每秒增长半径
        public final ModConfigSpec.DoubleValue bombMaxChargeTime;    // 最大蓄力时间（超时自动取消）
        public final ModConfigSpec.DoubleValue bombTargetMaxRange;

        // ---------- 右键扫射模式 ----------
        public final ModConfigSpec.DoubleValue sweepCircleRadius;    // 水平参考圆半径
        public final ModConfigSpec.DoubleValue sweepTrackSpeed;      // 第一阶段追踪速度（格/秒）
        public final ModConfigSpec.DoubleValue sweepFireSpeed;       // 第二阶段飞行速度（格/秒）
        public final ModConfigSpec.DoubleValue sweepMinDistance;     // 最小安全距离（小于则取消）

        public CommonConfig(ModConfigSpec.Builder builder) {
            builder.push("beam_core");
            beamRadius = builder
                    .comment("光柱半径（格）")
                    .defineInRange("beamRadius", 3.0, 0.5, 10.0);
            builder.pop();

            builder.push("timing");
            chargeTime = builder
                    .comment("第一阶段前摇持续时间（秒）")
                    .defineInRange("chargeTime", 1.75, 0.5, 10.0);
            firingTime = builder
                    .comment("第二阶段持续输出时间（秒）")
                    .defineInRange("firingTime", 1.5, 0.5, 10.0);
            dissipateTime = builder
                    .comment("第三阶段消散时间（秒）")
                    .defineInRange("dissipateTime", 1.5, 0.5, 10.0);
            builder.pop();

            builder.push("bomb_mode");
            bombSphereInitRadius = builder
                    .comment("轰炸模式瞄准球初始半径（格）")
                    .defineInRange("bombSphereInitRadius", 5.0, 1.0, 20.0);
            bombTargetMaxRange = builder
                    .comment("左键轰炸模式的最大选取和追踪距离（格）")
                    // 保留旧配置键，避免已有 TOML 中的自定义值失效。
                    .defineInRange("directBombMaxRange", 150.0, 8.0, 256.0);
            bombSphereGrowRate = builder
                    .comment("轰炸模式瞄准球每秒半径增长率（格/秒）")
                    .defineInRange("bombSphereGrowRate", 12.0, 1.0, 50.0);
            chaseSpeed = builder
                    .comment("潜行左键追踪生物移动速度（格/秒）")
                    .defineInRange("chaseSpeed", 50.0, 1.0, 60.0);
            bombMaxChargeTime = builder
                    .comment("轰炸模式最大蓄力时间（秒），超时自动取消")
                    .defineInRange("bombMaxChargeTime", 4.0, 2.0, 15.0);
            builder.pop();

            builder.push("sweep_mode");
            sweepCircleRadius = builder
                    .comment("扫射模式水平参考圆半径（格）")
                    .defineInRange("sweepCircleRadius", 80.0, 10.0, 100.0);
            sweepTrackSpeed = builder
                    .comment("扫射模式第一阶段追踪速度（格/秒）")
                    .defineInRange("sweepTrackSpeed", 20.0, 1.0, 30.0);
            sweepFireSpeed = builder
                    .comment("扫射模式第二阶段飞行速度（格/秒）")
                    .defineInRange("sweepFireSpeed", 50.0, 5.0, 80.0);
            sweepMinDistance = builder
                    .comment("扫射模式最小安全距离（格），小于此值取消施法")
                    .defineInRange("sweepMinDistance", 1.0, 1.0, 30.0);
            builder.pop();

            builder.push("timing");
            maxChargeDuration = builder
                    .comment("最大蓄力总时长（秒），超过则自动取消")
                    .defineInRange("maxChargeDuration", 6.0, 1.0, 30.0);
            builder.pop();

        }
    }

    // 为了方便调用，封装静态获取方法（缩减代码行数）
    public static double getMaxChargeDuration() { return COMMON.maxChargeDuration.get(); }
    public static double getBeamRadius() { return COMMON.beamRadius.get(); }
    public static double getChargeTime() { return COMMON.chargeTime.get(); }
    public static double getFiringTime() { return COMMON.firingTime.get(); }
    public static double getDissipateTime() { return COMMON.dissipateTime.get(); }
    public static double getBombInitRadius() { return COMMON.bombSphereInitRadius.get(); }
    public static double getBombGrowRate() { return COMMON.bombSphereGrowRate.get(); }
    public static double getBombMaxCharge() { return COMMON.bombMaxChargeTime.get(); }
    public static double getChaseSpeed() { return COMMON.chaseSpeed.get(); }
    public static double getSweepCircleRadius() { return COMMON.sweepCircleRadius.get(); }
    public static double getSweepTrackSpeed() { return COMMON.sweepTrackSpeed.get(); }
    public static double getSweepFireSpeed() { return COMMON.sweepFireSpeed.get(); }
    public static double getSweepMinDistance() { return COMMON.sweepMinDistance.get(); }
    public static double getBombTargetMaxRange() { return COMMON.bombTargetMaxRange.get(); }

    /**
     * Converts a configured speed in blocks per second to movement per game tick.
     */
    public static double blocksPerSecondToBlocksPerTick(double blocksPerSecond) {
        return blocksPerSecond / TICKS_PER_SECOND;
    }

    @SubscribeEvent
    public static void onConfigLoading(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == SPEC) {
            logEffectiveValues("loaded", event.getConfig().getFileName());
        }
    }

    @SubscribeEvent
    public static void onConfigReloading(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == SPEC) {
            logEffectiveValues("reloaded", event.getConfig().getFileName());
        }
    }

    private static void logEffectiveValues(String action, String fileName) {
        TheJudgement.LOGGER.info(
                "Config {} from {}: sweepTrackSpeed={} blocks/s ({} blocks/tick), " +
                        "sweepFireSpeed={} blocks/s ({} blocks/tick)",
                action,
                fileName,
                getSweepTrackSpeed(),
                blocksPerSecondToBlocksPerTick(getSweepTrackSpeed()),
                getSweepFireSpeed(),
                blocksPerSecondToBlocksPerTick(getSweepFireSpeed())
        );
    }
}
