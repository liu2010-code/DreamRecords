package com.example.examplemod.storage;

import static com.example.examplemod.DreamRecords.MODID;

import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.ClickType;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Describes one input in an open menu. Item counts and contents come from server slots. */
record RingClick(UUID session, long sequence, int slot, int button, ClickType action, Mode mode) implements CustomPacketPayload {
    enum Mode { CLICK, TOGGLE, PREVIOUS, NEXT }
    RingClick(UUID session, long sequence, int slot, int button, ClickType action) {
        this(session, sequence, slot, button, action, Mode.CLICK);
    }
    private static final Type<RingClick> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(MODID, "ring_click"));
    private static final StreamCodec<RegistryFriendlyByteBuf, RingClick> CODEC =
            StreamCodec.ofMember(RingClick::write, buf -> new RingClick(buf.readUUID(), buf.readVarLong(),
                    buf.readVarInt(), buf.readVarInt(), buf.readEnum(ClickType.class), buf.readEnum(Mode.class)));

    private void write(RegistryFriendlyByteBuf buf) {
        buf.writeUUID(session);
        buf.writeVarLong(sequence);
        buf.writeVarInt(slot);
        buf.writeVarInt(button);
        buf.writeEnum(action);
        buf.writeEnum(mode);
    }

    @Override public Type<RingClick> type() { return TYPE; }

    static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("3");
        registrar.playToServer(TYPE, CODEC, (click, context) -> {
            var player = context.player();
            if (player.containerMenu instanceof RingMenu menu) menu.receive(click, player);
        });
        registrar.playToClient(PocketView.TYPE, PocketView.CODEC, (view, context) -> {
            if (context.player().containerMenu instanceof RingMenu menu) menu.updateView(view);
        });
    }
}
