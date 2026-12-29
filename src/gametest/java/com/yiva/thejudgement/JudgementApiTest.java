package com.yiva.thejudgement;

import com.mojang.authlib.GameProfile;
import com.yiva.thejudgement.api.JudgementAPI;
import com.yiva.thejudgement.entity.BeamEntity;
import com.yiva.thejudgement.entity.ModEntities;
import com.yiva.thejudgement.item.ModItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

@GameTestHolder(TheJudgement.MOD_ID)
@PrefixGameTestTemplate(false)
public class JudgementApiTest {
    @GameTest(templateNamespace = "minecraft", template = "igloo/top")
    public static void playerRules(GameTestHelper test) {
        var level = test.getLevel();
        var a = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "Alpha"));
        var b = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "Beta"));
        var staff = new ItemStack(ModItems.JUDGEMENT_STAFF.get());
        var sweep = BeamEntity.Mode.SWEEP;
        JudgementAPI.setEnergyRegen(a, 0);
        JudgementAPI.setEnergyCost(a, 25);
        JudgementAPI.setDamagePerTick(a, 55);
        JudgementAPI.setHitRefund(a, false);
        JudgementAPI.setMaxEnergy(a, 300);
        test.assertTrue(JudgementAPI.getEnergyRegen(a, staff) == 0 && JudgementAPI.getEnergyRegen(b, staff) == 10, "regen");
        test.assertTrue(JudgementAPI.getDamagePerTick(a, staff) == 55 && JudgementAPI.getDamagePerTick(b, staff) == 5, "damage");
        test.assertTrue(!JudgementAPI.isHitRefundEnabled(a) && JudgementAPI.isHitRefundEnabled(b), "refund");
        test.assertTrue(JudgementAPI.consumeEnergy(a, staff, JudgementAPI.getEnergyCost(a)), "payment");
        JudgementAPI.regenerate(a, staff);
        test.assertTrue(JudgementAPI.getEnergy(a, staff) == 275 && JudgementAPI.getEnergy(b, staff) == 100, "pool");
        test.assertTrue(!JudgementAPI.consumeEnergy(a, staff, 276), "overdraft");
        JudgementAPI.restoreEnergy(a, staff, Integer.MAX_VALUE);
        test.assertTrue(JudgementAPI.getEnergy(a, staff) == 300, "max");
        var beam = new BeamEntity(ModEntities.BEAM.get(), level);
        beam.setOwnerUUID(a.getUUID());
        beam.setMode(sweep);
        beam.setPos(test.absoluteVec(net.minecraft.world.phys.Vec3.ZERO));
        beam.configure(a, staff, 25);
        test.assertTrue(level.addFreshEntity(beam) && BeamEntity.hasActiveBeam(a.getUUID()), "spawn");
        JudgementAPI.setModeEnabled(a, sweep, false);
        test.assertTrue(beam.isRemoved() && !JudgementAPI.isModeEnabled(a, sweep), "cancel");
        test.assertTrue(JudgementAPI.isModeEnabled(b, sweep) && JudgementAPI.isModeEnabled(a, BeamEntity.Mode.BOMB), "isolation");
        JudgementAPI.resetRules(a);
        test.assertTrue(JudgementAPI.getEnergyCost(a) == 100 && JudgementAPI.isModeEnabled(a, sweep)
                && JudgementAPI.getEnergy(a, staff) == 100, "reset");
        test.succeed();
    }
}
