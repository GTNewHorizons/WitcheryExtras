package alkalus.main.mixins;

import javax.annotation.Nonnull;

import com.gtnewhorizon.gtnhmixins.builders.IMixins;
import com.gtnewhorizon.gtnhmixins.builders.MixinBuilder;

import alkalus.main.config.AsmConfig;

public enum Mixins implements IMixins {

    // spotless:off
    FIX_SHAPESHIFT_SYNC(new MixinBuilder("Correct sync offset when shapeshift")
            .addClientMixins("minecraft.NetHandlerPlayClientMixin")
            .setPhase(Phase.EARLY)),
    FIX_SHAPESHIFT_STANCE_VALIDATION(new MixinBuilder("Correct stance limit when shapeshift")
            .addCommonMixins("minecraft.NetHandlerPlayServerMixin")
            .setPhase(Phase.EARLY)),
    FIX_IS_ENTITY_INSIDE_OPAQUE_BLOCK(new MixinBuilder("Fix suffocation check for resized entities")
            .addCommonMixins("minecraft.EntityMixin")
            .setPhase(Phase.EARLY)),
    FIX_POSITON_RESIZING_EYE_HEIGHT(new MixinBuilder("Fix player eye height positioning during resizing")
            .addCommonMixins("witchery.PotionResizingMixin")
            .setPhase(Phase.LATE)),
    FIX_SHAPESHIFT_CAMERA(new MixinBuilder("Correct camera offset when shapeshift")
            .addClientMixins("minecraft.EntityRendererMixin")
            .setPhase(Phase.EARLY)),
    FIX_BOLT_OWNER(new MixinBuilder("Fix bolt forgetting its owner upon owner reloading (MC-59626) to allow enchantments and HEE charms to work")
            .addCommonMixins("witchery.EntityBoltMixin_SaveShooter")
            .setPhase(Phase.LATE)),
    WITCHERY_OFFSET_CAPTURE(new MixinBuilder("Skips the original view shifting logic")
            .addClientMixins("witchery.PlayerRenderMixin")
            .setPhase(Phase.LATE)),
    WITCHERY(new MixinBuilder()
            .addCommonMixins(
                    "witchery.TileEntityPoppetShelfMixin",
                    "witchery.TileEntityWitchesOvenMixin",
                    "witchery.TileEntitySpinningWheelMixin",
                    "witchery.SpinningRecipeMixin",
                    "witchery.ShockwaveTaskMixin",
                    "witchery.TileEntityDistilleryMixin",
                    "witchery.ItemGeneral$3$1Mixin",
                    "witchery.BlockAltarMixin",
                    "witchery.ItemLeonardsUrnMixin",
                    "witchery.GenericEventsMixin",
                    "witchery.ServerTickEventsMixin",
                    "witchery.TileEntityKettleMixin")
            .addClientMixins("witchery.ItemBrewMixin")
            .setPhase(Phase.LATE)),
    WITCHERY_STRUCTURE_LOOT(new MixinBuilder("Make structure chests use ChestGenHooks")
            .addCommonMixins("witchery.StructureChestLootMixin")
            .setPhase(Phase.LATE)),
    WITCHERY_NEI_CONFIG(new MixinBuilder()
            .addCommonMixins("witchery.NEIWitcheryConfigMixin")
            .setApplyIf(()-> AsmConfig.enablePatchNEI)
            .setPhase(Phase.LATE)),
    WITCHERY_BAUBLES_COMPAT(new MixinBuilder()
            .addCommonMixins(
                    "witchery.BlockWitchDoorMixin_Bauble",
                    "witchery.EntityNightmareMixin_Bauble",
                    "witchery.ItemGeneralMixin_Bauble",
                    "witchery.ItemPoppetMixin_Bauble")
            .addRequiredMod(TargetedMod.BAUBLES_EXPANDED)
            .setPhase(Phase.LATE)),
    WITCHERY_DISABLE_CONTAINER_BLOCKS(new MixinBuilder()
            .addCommonMixins("witchery.BlockBaseContainerMixin")
            .setPhase(Phase.LATE)
            // configs handle individual blocks to disable
            ),
    WITCHERY_FIX_EXTENDED_PLAYER_SYNC(new MixinBuilder("Disables Extended Player sync for FakePlayer")
            .addCommonMixins("witchery.ExtendedPlayerMixin")
            .setPhase(Phase.LATE)
            ),
    WITCHERY_CHECK_MARKUP_BOOK_SYNC(new MixinBuilder("Validate markup book sync")
            .addCommonMixins("witchery.PacketSyncMarkupBookMixin")
            .setPhase(Phase.LATE)),
        ;
    // spotless:on

    private final MixinBuilder builder;

    Mixins(MixinBuilder builder) {
        this.builder = builder;
    }

    @Nonnull
    @Override
    public MixinBuilder getBuilder() {
        return this.builder;
    }
}
