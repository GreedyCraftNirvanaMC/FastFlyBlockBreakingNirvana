package com.gctn.fastflyblockbreakingnirvana.mixin;

import com.gctn.fastflyblockbreakingnirvana.FastFlyBlockBreakingNirvana;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
abstract class PlayerMixin {
    // NeoForge 把实际计算移到 getDigSpeed。只跳过离地除以 5 的分支，
    // 保留水下和药水修正，让后续 BreakSpeed 事件直接收到修正后的原始速度。
    @ModifyExpressionValue(
            method = "getDigSpeed",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;onGround()Z"),
            allow = 1)
    private boolean fastflyblockbreakingnirvana$checkGroundForMining(boolean onGround) {
        Player player = (Player) (Object) this;
        // mayFly 同时识别原版飞行权限和其他模组授予的 NeoForge 飞行属性。
        return onGround || FastFlyBlockBreakingNirvana.ALWAYS_FAST_BREAKING
                || player.getAbilities().flying || player.mayFly();
    }
}
