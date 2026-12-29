package com.yiva.thejudgement.item;

import com.yiva.thejudgement.TheJudgement;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModItems {

    // 创建物品注册表
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.ITEM, TheJudgement.MOD_ID);

    // 注册"圣光"法杖物品
    public static final DeferredHolder<Item, Item> JUDGEMENT_STAFF =
            ITEMS.register("the_judgement",
                    () -> new JudgementStaffItem(new Item.Properties()
                            .stacksTo(1)                // 不可堆叠
                            .durability(JudgementStaffItem.BASE_MAX_ENERGY)
                            .setNoRepair()
                    ));

    public static final DeferredHolder<Item, Item> ENERGY_CORE =
            ITEMS.register("energy_core",
                    () -> new Item(new Item.Properties()));

    // 强化材料
    public static final DeferredHolder<Item, Item> AMPLIFIER_CORE =
            ITEMS.register("amplifier_core",
                    () -> new DescriptionItem(new Item.Properties().stacksTo(64)));

    public static final DeferredHolder<Item, Item> ENERGY_STABILIZER =
            ITEMS.register("energy_stabilizer",
                    () -> new DescriptionItem(new Item.Properties().stacksTo(64)));

    public static final DeferredHolder<Item, Item> PHASE_TUNER =
            ITEMS.register("phase_tuner",
                    () -> new DescriptionItem(new Item.Properties().stacksTo(64)));

    // 外部调用注册方法
    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        TheJudgement.LOGGER.info("Items registered for The Judgement!");
    }
}
