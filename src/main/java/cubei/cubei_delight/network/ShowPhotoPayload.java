package cubei.cubei_delight.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ShowPhotoPayload() implements CustomPayload {
    public static final Id<ShowPhotoPayload> ID = new Id<>(Identifier.of("cubei_delight", "show_photo"));
    public static final PacketCodec<RegistryByteBuf, ShowPhotoPayload> CODEC = PacketCodec.unit(new ShowPhotoPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}