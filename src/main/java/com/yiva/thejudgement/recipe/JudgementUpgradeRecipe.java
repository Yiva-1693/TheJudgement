package com.yiva.thejudgement.recipe;

import com.google.gson.JsonSyntaxException;
import com.yiva.thejudgement.item.JudgementStaffItem;
import com.yiva.thejudgement.item.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.level.Level;


public final class JudgementUpgradeRecipe extends SmithingTransformRecipe {

    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;
    private final JudgementStaffItem.UpgradeType upgradeType;

    public JudgementUpgradeRecipe(
            Ingredient template,
            Ingredient base,
            Ingredient addition,
            JudgementStaffItem.UpgradeType upgradeType
    ) {
        super(template, base, addition, new ItemStack(ModItems.JUDGEMENT_STAFF.get()));
        this.template = template;
        this.base = base;
        this.addition = addition;
        this.upgradeType = upgradeType;
    }

    @Override
    public boolean matches(net.minecraft.world.item.crafting.SmithingRecipeInput container, Level level) {
        return super.matches(container, level)
                && JudgementStaffItem.getUpgradeLevel(container.getItem(1), upgradeType)
                < JudgementStaffItem.MAX_UPGRADE_LEVEL;
    }

    @Override
    public ItemStack assemble(net.minecraft.world.item.crafting.SmithingRecipeInput container, net.minecraft.core.HolderLookup.Provider registryAccess) {
        ItemStack result = container.getItem(1).copy();
        result.setCount(1);
        if (!JudgementStaffItem.applyUpgrade(result, upgradeType)) {
            return ItemStack.EMPTY;
        }
        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.JUDGEMENT_UPGRADE.get();
    }

    public static final class Serializer implements RecipeSerializer<JudgementUpgradeRecipe> {

        private static final com.mojang.serialization.MapCodec<JudgementUpgradeRecipe> CODEC =
                com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(i -> i.group(
                    Ingredient.CODEC_NONEMPTY.fieldOf("template").forGetter(r -> r.template),
                    Ingredient.CODEC_NONEMPTY.fieldOf("base").forGetter(r -> r.base),
                    Ingredient.CODEC_NONEMPTY.fieldOf("addition").forGetter(r -> r.addition),
                    com.mojang.serialization.Codec.STRING.xmap(Serializer::parseUpgradeType,
                        type -> type.name().toLowerCase(java.util.Locale.ROOT)).fieldOf("upgrade").forGetter(r -> r.upgradeType)
                ).apply(i,JudgementUpgradeRecipe::new));

        @Override public com.mojang.serialization.MapCodec<JudgementUpgradeRecipe> codec(){return CODEC;}
        @Override public net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf,JudgementUpgradeRecipe> streamCodec(){
            return net.minecraft.network.codec.StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, r -> r.template,
                Ingredient.CONTENTS_STREAM_CODEC, r -> r.base,
                Ingredient.CONTENTS_STREAM_CODEC, r -> r.addition,
                net.minecraft.network.codec.ByteBufCodecs.idMapper(i -> JudgementStaffItem.UpgradeType.values()[i],
                    JudgementStaffItem.UpgradeType::ordinal), r -> r.upgradeType,
                JudgementUpgradeRecipe::new);
        }

        private static JudgementStaffItem.UpgradeType parseUpgradeType(String name) {
            return switch (name) {
                case "amplifier" -> JudgementStaffItem.UpgradeType.AMPLIFIER;
                case "stabilizer" -> JudgementStaffItem.UpgradeType.STABILIZER;
                case "phase_tuner" -> JudgementStaffItem.UpgradeType.PHASE_TUNER;
                default -> throw new JsonSyntaxException("Unknown Judgement upgrade type: " + name);
            };
        }
    }
}
