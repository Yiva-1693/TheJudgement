package com.yiva.thejudgement.item;

import com.yiva.thejudgement.TheJudgement;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModCreativeTabs {

    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TheJudgement.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> THE_JUDGEMENT_TAB =
            CREATIVE_TABS.register("the_judgement", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.thejudgement.the_judgement"))
                    .icon(() -> new ItemStack(ModItems.JUDGEMENT_STAFF.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.JUDGEMENT_STAFF.get());
                        output.accept(ModItems.ENERGY_CORE.get());
                        output.accept(ModItems.AMPLIFIER_CORE.get());      // 新增
                        output.accept(ModItems.ENERGY_STABILIZER.get());    // 新增
                        output.accept(ModItems.PHASE_TUNER.get());          // 新增
                    })
                    .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_TABS.register(modEventBus);
    }
}
