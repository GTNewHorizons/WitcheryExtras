package alkalus.main.mixins.late.witchery;

import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.emoniph.witchery.blocks.BlockWitchesOven.TileEntityWitchesOven;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import alkalus.main.core.crafting.OvenRecipes;
import alkalus.main.core.util.Utils;

@Mixin(TileEntityWitchesOven.class)
public abstract class TileEntityWitchesOvenMixin extends TileEntity implements ISidedInventory {

    @Shadow(remap = false)
    private ItemStack[] furnaceItemStacks;

    @Shadow
    public abstract int getInventoryStackLimit();

    @Shadow(remap = false)
    protected abstract void generateByProduct(ItemStack itemstack);

    @ModifyExpressionValue(
            method = "generateByProduct",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/ItemStack;getItemDamage()I",
                    ordinal = 1,
                    remap = true),
            remap = false)
    private int witcheryextras$mapSaplingByProduct(int metadata) {
        // The vanilla sapling switch uses spruce's fume for acacia and birch's for dark oak.
        return switch (metadata) {
            case 4 -> 1;
            case 5 -> 2;
            default -> metadata;
        };
    }

    @Inject(
            method = "updateEntity",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;markBlockForUpdate(III)V",
                    shift = At.Shift.AFTER))
    private void saveTile(CallbackInfo ci) {
        this.markDirty();
    }

    @Inject(method = { "getInventoryName", "func_145825_b" }, at = @At("HEAD"), cancellable = true, remap = false)
    private void witcheryextras$useGuiTitleKey(CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(StatCollector.translateToLocal("gui.witcheryextras.witchesoven.title"));
    }

    /**
     * @author - Alkalus
     * @reason overwrite original recipe map
     */
    @Overwrite(remap = false)
    private boolean canSmelt() {
        if (this.furnaceItemStacks[0] == null) {
            return false;
        }
        OvenRecipes.OvenRecipe aValidRecipe = null;
        ItemStack aJarStack = this.furnaceItemStacks[4];
        int aJarCount = aJarStack != null ? aJarStack.stackSize : 0;
        for (OvenRecipes.OvenRecipe r : OvenRecipes.getRecipeMap()) {
            if (r.jars <= aJarCount) {
                if (Utils.areStacksEqual(r.inputs, this.furnaceItemStacks[0])) {
                    aValidRecipe = r;
                    break;
                }
            }
        }
        if (aValidRecipe == null) {
            return false;
        } else {
            final ItemStack itemstack = aValidRecipe.output;
            final ItemStack outputSlot = this.furnaceItemStacks[2];
            if (outputSlot == null) {
                return true;
            }
            if (!outputSlot.isItemEqual(itemstack)) {
                return false;
            }
            final int result = this.furnaceItemStacks[2].stackSize + itemstack.stackSize;
            return result <= this.getInventoryStackLimit() && result <= itemstack.getMaxStackSize();
        }
    }

    /**
     * @author - Alkalus
     * @reason overwrite original recipe map
     */
    @Overwrite(remap = false)
    public void smeltItem() {
        OvenRecipes.OvenRecipe aValidRecipe = null;
        ItemStack aJarStack = this.furnaceItemStacks[4];
        int aJarCount = aJarStack != null ? aJarStack.stackSize : 0;
        for (OvenRecipes.OvenRecipe r : OvenRecipes.getRecipeMap()) {
            if (r.jars <= aJarCount) {
                if (Utils.areStacksEqual(r.inputs, this.furnaceItemStacks[0])) {
                    aValidRecipe = r;
                    break;
                }
            }
        }
        if (aValidRecipe != null) {
            if (this.canSmelt()) {
                final ItemStack itemstack = FurnaceRecipes.smelting().getSmeltingResult(this.furnaceItemStacks[0]);
                if (this.furnaceItemStacks[2] == null) {
                    this.furnaceItemStacks[2] = itemstack.copy();
                } else if (this.furnaceItemStacks[2].isItemEqual(itemstack)) {
                    final ItemStack itemStack = this.furnaceItemStacks[2];
                    itemStack.stackSize += itemstack.stackSize;
                }
                this.generateByProduct(itemstack);
                final ItemStack itemStack2 = this.furnaceItemStacks[0];
                --itemStack2.stackSize;
                if (this.furnaceItemStacks[0].stackSize <= 0) {
                    this.furnaceItemStacks[0] = null;
                }
            }
        }
    }

}
