package com.example.examplemod.technique;

import com.example.examplemod.cultivation.Rank;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

public record Technique(Category category, Quality quality, Rank rank, int qi, int cooldown,
                        Behavior effect, int power, int duration, ResourceLocation icon, int bookModel, List<Link> links) {
    public enum Category implements StringRepresentable {
        HEART("heart"), SPELL("spell"), BODY("body"), SECRET("secret"), ARRAY("array");
        final String id;
        Category(String id) { this.id = id; }
        public String getSerializedName() { return id; }
        Component label() { return Component.translatable("technique.category." + id); }
    }

    public enum Quality implements StringRepresentable {
        COMMON("common"), FINE("fine"), RARE("rare");
        final String id;
        Quality(String id) { this.id = id; }
        public String getSerializedName() { return id; }
        Component label() { return Component.translatable("technique.quality." + id); }
    }

    public enum Behavior implements StringRepresentable {
        MEND("mend"), BOLT("bolt"), GUARD("guard"), WIND("wind"), SANCTUARY("sanctuary"),
        ALIGN("align"), RECALL("recall");
        final String id;
        Behavior(String id) { this.id = id; }
        public String getSerializedName() { return id; }
    }

    public record Link(ResourceLocation with, int qiDiscount, int powerBonus) {
        public static final Codec<Link> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.fieldOf("with").forGetter(Link::with),
                Codec.intRange(0, 100).optionalFieldOf("qi_discount", 0).forGetter(Link::qiDiscount),
                Codec.intRange(0, 20).optionalFieldOf("power_bonus", 0).forGetter(Link::powerBonus)
        ).apply(i, Link::new));
    }

    public static final Codec<Technique> CODEC = RecordCodecBuilder.create(i -> i.group(
            StringRepresentable.fromEnum(Category::values).fieldOf("category").forGetter(Technique::category),
            StringRepresentable.fromEnum(Quality::values).fieldOf("quality").forGetter(Technique::quality),
            Rank.CODEC.fieldOf("rank").forGetter(Technique::rank),
            Codec.intRange(1, 10000).fieldOf("qi").forGetter(Technique::qi),
            Codec.intRange(1, 72000).fieldOf("cooldown_ticks").forGetter(Technique::cooldown),
            StringRepresentable.fromEnum(Behavior::values).fieldOf("effect").forGetter(Technique::effect),
            Codec.intRange(1, 100).fieldOf("power").forGetter(Technique::power),
            Codec.intRange(1, 12000).optionalFieldOf("duration_ticks", 100).forGetter(Technique::duration),
            ResourceLocation.CODEC.fieldOf("icon").forGetter(Technique::icon),
            Codec.intRange(0, 100000).optionalFieldOf("book_model", 0).forGetter(Technique::bookModel),
            Link.CODEC.listOf(0, 8).optionalFieldOf("links", List.of()).forGetter(Technique::links)
    ).apply(i, Technique::new));

    static Component name(ResourceLocation id) {
        return Component.translatableWithFallback(id.toLanguageKey("technique"), id.toString());
    }

    static Component description(ResourceLocation id) {
        return Component.translatableWithFallback(id.toLanguageKey("technique") + ".description", "");
    }
}
