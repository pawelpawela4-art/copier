package com.example.copier.network;

import com.example.copier.CopierMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/** Pakiet wysyłany z klienta po naciśnięciu O, prosi serwer o otwarcie GUI kopiarki na danej pozycji. */
public record OpenCopierPayload(BlockPos pos) implements CustomPayload {
    public static final CustomPayload.Id<OpenCopierPayload> ID =
            new CustomPayload.Id<>(Identifier.of(CopierMod.MOD_ID, "open_copier"));

    public static final PacketCodec<RegistryByteBuf, OpenCopierPayload> CODEC =
            PacketCodec.tuple(BlockPos.PACKET_CODEC, OpenCopierPayload::pos, OpenCopierPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}