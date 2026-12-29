package knife.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import knife.Anim;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class HandMixin {
    @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), argsOnly = true)
    private ItemStack knife$skin(ItemStack stack) {
        return Anim.skin(stack);
    }

    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void knife$start(AbstractClientPlayer player, float partial, float xRot, InteractionHand hand, float attack,
                             ItemStack stack, float equip, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
        pose.pushPose();
        if (hand == InteractionHand.MAIN_HAND && stack.is(ItemTags.SWORDS)) {
            Anim.apply(pose, player.getMainArm() == HumanoidArm.RIGHT ? 1f : -1f, attack);
        }
    }

    @Inject(method = "renderArmWithItem", at = @At("RETURN"))
    private void knife$end(AbstractClientPlayer player, float partial, float xRot, InteractionHand hand, float attack,
                           ItemStack stack, float equip, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci) {
        pose.popPose();
    }
}
