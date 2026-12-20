package com.example.examplemod.storage;

import static com.example.examplemod.DreamRecords.MODID;
import java.math.BigInteger;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Only the selected entry of a pocket is sent, regardless of how many types are stored. */
record PocketView(UUID session, int slot, boolean enabled, boolean mixed, int selected, int types,
                  ItemStack item, BigInteger quantity) implements CustomPacketPayload {
    static final Type<PocketView> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MODID, "ring_pocket_view"));
    static final StreamCodec<RegistryFriendlyByteBuf, PocketView> CODEC = StreamCodec.ofMember(PocketView::write,
            buf -> new PocketView(buf.readUUID(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean(), buf.readVarInt(),
                    buf.readVarInt(), ItemStack.OPTIONAL_STREAM_CODEC.decode(buf), new BigInteger(buf.readByteArray())));

    static PocketView of(UUID session, int slot, RingPocket pocket) {
        if (pocket == null) return new PocketView(session, slot, false, false, 0, 0, ItemStack.EMPTY, BigInteger.ZERO);
        return new PocketView(session, slot, true, pocket.mixed, pocket.selected(), pocket.types(), pocket.item(), pocket.count());
    }

    private void write(RegistryFriendlyByteBuf buf) {
        buf.writeUUID(session);
        buf.writeVarInt(slot);
        buf.writeBoolean(enabled);
        buf.writeBoolean(mixed);
        buf.writeVarInt(selected);
        buf.writeVarInt(types);
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, item);
        buf.writeByteArray(quantity.toByteArray());
    }

    @Override public Type<PocketView> type() { return TYPE; }
}
