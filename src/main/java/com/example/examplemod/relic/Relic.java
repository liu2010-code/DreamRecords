package com.example.examplemod.relic;

import com.example.examplemod.cultivation.Rank;
import com.example.examplemod.technique.Technique;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;

public record Relic(Rank rank, Category category, Quality quality, Skill skill, int power, int qi,
                    int cooldown, int durability, Passive passive, double bonus, List<Technique.Link> links,
                    ResourceLocation icon, int model, ResourceLocation particle, ResourceLocation sound) {
    interface Label extends StringRepresentable {
        String name();
        default String getSerializedName() { return name().toLowerCase(Locale.ROOT); }
        default Component label() { return Component.translatable("relic." + getSerializedName()); }
    }
    public enum Category implements Label { ATTACK, DEFENSE, SUPPORT, SPECIAL }
    public enum Quality implements Label { COMMON, FINE, RARE, EPIC, LEGENDARY }
    public enum Skill implements Label { NEEDLE, WARD, BLOOM, TOLL, STORM, DAWN, SOAR }
    public enum Passive implements Label {
        DAMAGE(Attributes.ATTACK_DAMAGE), ARMOR(Attributes.ARMOR), HEALTH(Attributes.MAX_HEALTH),
        TOUGHNESS(Attributes.ARMOR_TOUGHNESS), SPEED(Attributes.MOVEMENT_SPEED), ATTACK_SPEED(Attributes.ATTACK_SPEED);
        final Holder<Attribute> attribute;
        Passive(Holder<Attribute> attribute) { this.attribute = attribute; }
    }

    public static final Codec<Relic> CODEC = RecordCodecBuilder.create(i -> i.group(
            Rank.CODEC.fieldOf("rank").forGetter(Relic::rank),
            StringRepresentable.fromEnum(Category::values).fieldOf("category").forGetter(Relic::category),
            StringRepresentable.fromEnum(Quality::values).fieldOf("quality").forGetter(Relic::quality),
            StringRepresentable.fromEnum(Skill::values).fieldOf("skill").forGetter(Relic::skill),
            Codec.intRange(1, 80).fieldOf("power").forGetter(Relic::power),
            Codec.intRange(1, 1000).fieldOf("qi").forGetter(Relic::qi),
            Codec.intRange(1, 72000).fieldOf("cooldown").forGetter(Relic::cooldown),
            Codec.intRange(1, 10000).fieldOf("durability").forGetter(Relic::durability),
            StringRepresentable.fromEnum(Passive::values).fieldOf("passive").forGetter(Relic::passive),
            Codec.doubleRange(0, 100).fieldOf("bonus").forGetter(Relic::bonus),
            Technique.Link.CODEC.listOf(0, 8).optionalFieldOf("links", List.of()).forGetter(Relic::links),
            ResourceLocation.CODEC.fieldOf("icon").forGetter(Relic::icon),
            Codec.intRange(0, 100000).optionalFieldOf("model", 0).forGetter(Relic::model),
            ResourceLocation.CODEC.fieldOf("particle").forGetter(Relic::particle),
            ResourceLocation.CODEC.fieldOf("sound").forGetter(Relic::sound)
    ).apply(i, Relic::new));

    static Component name(ResourceLocation id) {
        return Component.translatableWithFallback(id.toLanguageKey("relic"), id.toString());
    }

    int stage(RelicState.Bond bond) {
        return Math.min(Rank.Realm.values().length - 1, rank.realm().ordinal() + bond.promotions());
    }
    int capacity(RelicState.Bond bond) { return durability + bond.capacityBonus() + 8 * bond.promotions(); }
    double passiveBonus(RelicState.Bond bond) {
        return bonus * (1 + .1 * (bond.level() - 1) + .25 * bond.promotions());
    }
}
