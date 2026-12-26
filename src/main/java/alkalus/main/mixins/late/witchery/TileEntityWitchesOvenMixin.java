package alkalus.main.mixins.late.witchery;

import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.emoniph.witchery.blocks.BlockWitchesOven.TileEntityWitchesOven;

import alkalus.main.core.crafting.OvenRecipes;
import alkalus.main.core.util.Utils;

@Mixin(TileEntityWitchesOven.class)
public abstract class TileEntityWitchesOvenMixin extends TileEntity implements ISidedInventory {

    @Shadow(remap = false)
    private ItemStack[] furnaceItemStacks;

    @Shadow
    public abstract int getInventoryStackLimit();

    @Shadow(remap = false)
    protected abstract double getFumeFunnelsChance();

    @Shadow(remap = false)
    protected abstract void createByProduct(ItemStack byProduct);

    @Unique
    private void witcheryextras$generateRecipeByProduct(OvenRecipes.OvenRecipe recipe, ItemStack jars) {
        double chance = Math.min(1.0D, 0.3D + this.getFumeFunnelsChance());
        if (this.worldObj.rand.nextDouble() > chance) {
            return;
        }

        ItemStack byProduct = recipe.outputJar.copy();
        byProduct.stackSize = recipe.outputAmountJar;
        int previousJarCount = jars.stackSize;
        this.createByProduct(byProduct);
        if (recipe.jars > 1 && jars.stackSize < previousJarCount) {
            jars.stackSize -= recipe.jars - 1;
            if (jars.stackSize <= 0) {
                this.furnaceItemStacks[4] = null;
            }
        }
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
            final int result = outputSlot.stackSize + aValidRecipe.outputAmount1;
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
                if (this.furnaceItemStacks[2] == null) {
                    final ItemStack output = aValidRecipe.output.copy();
                    output.stackSize = aValidRecipe.outputAmount1;
                    this.furnaceItemStacks[2] = output;
                } else {
                    this.furnaceItemStacks[2].stackSize += aValidRecipe.outputAmount1;
                }
                this.witcheryextras$generateRecipeByProduct(aValidRecipe, aJarStack);
                final ItemStack itemStack2 = this.furnaceItemStacks[0];
                --itemStack2.stackSize;
                if (this.furnaceItemStacks[0].stackSize <= 0) {
                    this.furnaceItemStacks[0] = null;
                }
            }
        }
    }

}
