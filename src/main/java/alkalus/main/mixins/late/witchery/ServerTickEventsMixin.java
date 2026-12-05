package alkalus.main.mixins.late.witchery;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.emoniph.witchery.common.ExtendedPlayer;
import com.emoniph.witchery.common.ServerTickEvents;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

@Mixin(value = ServerTickEvents.class, remap = false)
public class ServerTickEventsMixin {

    // Linked to GenericEventsMixin.suppressRestorePlayerInventoryFrom
    @WrapOperation(
            method = "onPlayerRespawn",
            at = @At(value = "INVOKE", target = "Lcom/emoniph/witchery/common/ExtendedPlayer;scheduleSync()V"))
    private void ServerTickEventsMixin$restorePlayerInventoryFrom(ExtendedPlayer instance, Operation<Void> original) {
        instance.restorePlayerInventoryFrom(instance);
        original.call(instance);
    }
}
