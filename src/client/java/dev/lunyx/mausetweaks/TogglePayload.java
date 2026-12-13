
package dev.lunyx.mausetweaks;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record TogglePayload(boolean enabled) implements CustomPayload {

    public static final Id<TogglePayload> ID =
            new Id<>(Identifier.of("mausetweaks", "toggle"));

    public static final PacketCodec<RegistryByteBuf, TogglePayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.BOOLEAN,
                    TogglePayload::enabled,
                    TogglePayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
