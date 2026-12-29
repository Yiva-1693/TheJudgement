package com.yiva.thejudgement;

import com.yiva.thejudgement.entity.ModEntities;
import com.yiva.thejudgement.item.ModCreativeTabs;
import com.yiva.thejudgement.item.ModItems;
import com.yiva.thejudgement.network.ModMessages;
import com.yiva.thejudgement.recipe.ModRecipes;
import com.yiva.thejudgement.sound.ModSounds;
import net.neoforged.bus.api.IEventBus;
import com.yiva.thejudgement.particle.ModParticles;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(TheJudgement.MOD_ID)
public class TheJudgement {

    // 模组ID（资源路径根目录，对应 assets/thejudgement）
    public static final String MOD_ID = "thejudgement";
    // 日志记录器
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public TheJudgement(IEventBus modEventBus, net.neoforged.fml.ModContainer container) {

        // 注册配置文件
        container.registerConfig(
                ModConfig.Type.COMMON,
                Config.SPEC,
                MOD_ID + "-common.toml"
        );

        // ---- 注册所有模组内容 ----
        // 物品
        ModItems.register(modEventBus);
        // 创造模式页签
        ModCreativeTabs.register(modEventBus);
        // 锻造强化配方
        ModRecipes.register(modEventBus);
        // 实体
        ModEntities.register(modEventBus);
        // 音效
        ModSounds.register(modEventBus);
        // 在模组事件总线上注册网络包
        modEventBus.addListener(ModMessages::register);
        ModParticles.register(modEventBus);

        LOGGER.info("The Judgement mod has been initialized!");
    }
}
