package com.yiva.thejudgement.recipe;

import com.yiva.thejudgement.TheJudgement;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModRecipes {

    private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.RECIPE_SERIALIZER, TheJudgement.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<JudgementUpgradeRecipe>> JUDGEMENT_UPGRADE =
            RECIPE_SERIALIZERS.register("judgement_upgrade", JudgementUpgradeRecipe.Serializer::new);

    private ModRecipes() {
    }

    public static void register(IEventBus modEventBus) {
        RECIPE_SERIALIZERS.register(modEventBus);
    }
}
