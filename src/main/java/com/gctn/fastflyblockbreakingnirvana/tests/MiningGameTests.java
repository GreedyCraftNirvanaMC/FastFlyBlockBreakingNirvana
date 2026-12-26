package com.gctn.fastflyblockbreakingnirvana.tests;

import java.util.function.Consumer;

import com.gctn.fastflyblockbreakingnirvana.FastFlyBlockBreakingNirvana;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FastFlyBlockBreakingNirvana.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MiningGameTests {
    private static final BlockState STONE = Blocks.STONE.defaultBlockState();

    @GameTest(template = "empty")
    public static void ordinarySurvival(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setOnGround(true);
        helper.assertValueEqual(player.getDigSpeed(STONE, BlockPos.ZERO), 1.0F, "ground speed");
        player.setOnGround(false);
        helper.assertValueEqual(player.getDigSpeed(STONE, BlockPos.ZERO), 0.2F, "default airborne speed");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void activeFlightWithoutPermission(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setOnGround(false);
        player.getAbilities().flying = true;
        helper.assertFalse(player.mayFly(), "Expected no flight permission");
        helper.assertValueEqual(player.getDigSpeed(STONE, BlockPos.ZERO), 1.0F, "active flight speed");
        helper.assertFalse(player.onGround(), "Mining must not change the player's ground state");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void vanillaFlightPermission(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        // 通过原版接口设置能力，不直接写入 NeoForge 已弃用的 mayfly 字段。
        GameType.CREATIVE.updatePlayerAbilities(player.getAbilities());
        player.setOnGround(false);
        helper.assertFalse(player.getAbilities().flying, "Player should not be flying");
        helper.assertValueEqual(player.getDigSpeed(STONE, BlockPos.ZERO), 1.0F, "vanilla flight permission");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void neoForgeFlightAndModifiers(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 100, 1));
        player.getAttribute(Attributes.BLOCK_BREAK_SPEED).setBaseValue(0.75);
        player.setOnGround(true);
        float ground = player.getDigSpeed(STONE, BlockPos.ZERO);
        helper.assertValueEqual(ground, 8.0F * 1.4F * 0.75F, "pickaxe, haste and speed attribute");
        player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT).setBaseValue(1);
        helper.assertValueEqual(player.getDigSpeed(STONE, BlockPos.ZERO), ground, "ground with permission");
        player.setOnGround(false);
        helper.assertValueEqual(player.getDigSpeed(STONE, BlockPos.ZERO), ground, "air with permission");
        player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT).setBaseValue(0);
        helper.assertValueEqual(player.getDigSpeed(STONE, BlockPos.ZERO), ground / 5, "revoked permission");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void breakSpeedEvent(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setOnGround(false);
        player.getAbilities().flying = true;
        // 模拟另一个模组读取原始速度并修改最终速度。测试后立即移除监听器。
        Consumer<PlayerEvent.BreakSpeed> listener = event -> {
            if (event.getEntity() == player) {
                helper.assertValueEqual(event.getOriginalSpeed(), 1.0F, "original event speed");
                event.setNewSpeed(0.5F);
            }
        };
        NeoForge.EVENT_BUS.addListener(PlayerEvent.BreakSpeed.class, listener);
        try {
            helper.assertValueEqual(player.getDigSpeed(STONE, BlockPos.ZERO), 0.5F, "modified event speed");
        } finally {
            NeoForge.EVENT_BUS.unregister(listener);
        }
        helper.succeed();
    }
}
