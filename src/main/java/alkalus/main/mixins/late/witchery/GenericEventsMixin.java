package alkalus.main.mixins.late.witchery;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.emoniph.witchery.common.ExtendedPlayer;
import com.emoniph.witchery.common.GenericEvents;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

@Mixin(value = GenericEvents.class, remap = false)
public class GenericEventsMixin {

    // Linked to ServerTickEventsMixin.scheduleSyncAndRestorePlayerInventoryFrom
    @WrapWithCondition(
            method = "onPlayerCloneEvent",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/emoniph/witchery/common/ExtendedPlayer;restorePlayerInventoryFrom(Lcom/emoniph/witchery/common/ExtendedPlayer;)V"))
    private boolean GenericEventsMixin$suppressRestorePlayerInventoryFrom(ExtendedPlayer instance,
            ExtendedPlayer original) {
        return false;
    }
}
