package dev.zprestige.prestige.api.mixin;

import com.mojang.datafixers.util.Pair;
import net.minecraft.client.gl.ShaderStage;
import dev.zprestige.prestige.client.event.impl.TiltEvent;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import dev.zprestige.prestige.client.shader.GlProgram;
import dev.zprestige.prestige.client.event.impl.FloatingItemEvent;
import dev.zprestige.prestige.client.event.impl.Render3DEvent;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.zprestige.prestige.client.util.impl.RenderHelper;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.util.math.MatrixStack;

import java.util.function.Consumer;
import dev.zprestige.prestige.client.Prestige;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.resource.ResourceFactory;
import java.util.List;
import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = { GameRenderer.class }, priority = 999)
public class MixinGameRenderer
{
    @Shadow
    public int floatingItemTimeLeft;
    // Keep Minecraft's vanilla updateTargetedEntity implementation.
    // Replacing the method body prevented Lunar's mixin from finding its injection point.

    @Inject(at = { @At(value = "FIELD", target = "Lnet/minecraft/client/render/GameRenderer;renderHand:Z", opcode = 180, ordinal = 0) }, method = { "renderWorld" })
    void render3dHook(float n, long n2, MatrixStack matrixStack, CallbackInfo callbackInfo) {
        if (!Prestige.Companion.getSelfDestructed()) {
            RenderHelper.getProjectionMatrix().set(RenderSystem.getProjectionMatrix());
            RenderHelper.getModelViewMatrix().set(RenderSystem.getModelViewMatrix());
            RenderHelper.getPositionMatrix().set(matrixStack.peek().getPositionMatrix());
        }
    }
    
    @Inject(at = { @At(value = "INVOKE", target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V", ordinal = 1) }, method = { "renderWorld" }, cancellable = true)
    void renderWorld(float n, long n2, MatrixStack matrixStack, CallbackInfo callbackInfo) {
        if (!Prestige.Companion.getSelfDestructed()) {
            if (new Render3DEvent(matrixStack, n).invoke()) {
                callbackInfo.cancel();
            }
        }
    }
    
    @Inject(at = { @At(value = "FIELD", target = "Lnet/minecraft/client/render/GameRenderer;floatingItemTimeLeft:I", ordinal = 1) }, method = { "tick" })
    void adjustFloatingTimeLeft(CallbackInfo callbackInfo) {
        if (!Prestige.Companion.getSelfDestructed()) {
            FloatingItemEvent event = new FloatingItemEvent(0);
            event.invoke();
            floatingItemTimeLeft -= event.getSpeed();
        }
    }

    @Inject(method = "loadPrograms", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 0), locals = LocalCapture.CAPTURE_FAILHARD)
    void loadAllTheShaders(ResourceFactory factory, CallbackInfo ci, List<ShaderStage> stages, List<Pair<ShaderProgram, Consumer<ShaderProgram>>> shadersToLoad) {
        GlProgram.forEachProgram(loader -> shadersToLoad.add(new Pair<>(loader.getLeft().apply(factory), loader.getRight())));
    }

    @Inject(at = { @At("HEAD") }, method = { "tiltViewWhenHurt" }, cancellable = true)
    void tiltViewWhenHurt(MatrixStack matrixStack, float n, CallbackInfo callbackInfo) {
        if (!Prestige.Companion.getSelfDestructed()) {
            if (new TiltEvent().invoke()) {
                callbackInfo.cancel();
            }
        }
    }
}