package com.example.examplemod.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;

/** The disk credential is never sent to a client, including observers of dropped rings. */
public record RingKey(UUID id, boolean authoritative, UUID checkpoint) {
    static final UUID LEGACY = new UUID(0, 0);
    public RingKey(UUID id, boolean authoritative) { this(id, authoritative, LEGACY); }
    static final Codec<RingKey> CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(RingKey::id),
            Codec.BOOL.fieldOf("bound").forGetter(RingKey::authoritative),
            UUIDUtil.CODEC.optionalFieldOf("checkpoint", LEGACY).forGetter(RingKey::checkpoint)
    ).apply(i,RingKey::new));
    static final StreamCodec<ByteBuf,RingKey> WIRE = UUIDUtil.STREAM_CODEC.map(id -> new RingKey(id,false),RingKey::displayId);
    UUID displayId() { return authoritative ? UUID.nameUUIDFromBytes(UUIDUtil.uuidToByteArray(id)) : id; }
}
