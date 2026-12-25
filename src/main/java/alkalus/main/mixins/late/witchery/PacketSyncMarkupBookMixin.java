package alkalus.main.mixins.late.witchery;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.emoniph.witchery.network.PacketSyncMarkupBook;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;

@Mixin(value = PacketSyncMarkupBook.class, remap = false)
public class PacketSyncMarkupBookMixin {

    /// Every page takes at least one byte
    @ModifyExpressionValue(
            method = "fromBytes",
            at = @At(value = "INVOKE", target = "Lio/netty/buffer/ByteBuf;readInt()I", ordinal = 1))
    private int witcheryextras$checkPageCount(int pageCount, ByteBuf buffer) {
        if (pageCount < 0 || pageCount > buffer.readableBytes()) {
            throw new DecoderException("Invalid markup book page count: " + pageCount);
        }
        return pageCount;
    }
}
