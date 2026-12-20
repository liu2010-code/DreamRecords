package com.example.examplemod.quest;

import com.example.examplemod.cultivation.Cultivation;
import net.minecraft.server.level.ServerPlayer;

public enum ArtCommission {
    ALCHEMY("初试丹火", "用营火加热空炼药锅。主手持甜浆果（还春丹）或荧光浆果（凝气丹，炼气中期），副手持粗青木灵晶或青木灵晶，潜行右击炉鼎。"),
    BEAST("结契灵狼", "主手持拴绳潜行右击野狼，再于一分钟内用青木灵晶缔结契约。潜行喂甜浆果驯养，成长后可增强对敌攻势。"),
    FORMATION("布阵引灵", "站在磁石上手持镇潮阵盘，用 /zhen attack、guard 或 gather 布阵两分钟。拜师后可在灵脉上用 /zhen school 布共修阵，阵主在场时同门落地潜行共修。灵脉内聚灵阵每次强化消耗一单位储量，/lingmai 查看详情。以 /zhen link 分别登记同维度两块磁石，再用 /zhen travel 往返（炼气中期）。"),
    ABODE("安置洞府", "主手持青木灵晶，站在磁石上执行 /dongfu claim，以府碑为中心划出七格见方、五格高的府内空间。府内 /dongfu store 开私库，落地潜行修炼，碑旁放置灯笼或盆栽可提升收益。府碑和人同处灵脉时提升修炼效率，/lingmai 可查。拆碑后可重新选址，私库随身继承。"),
    RELIC("铭纹进阶", "在法宝面板按住 Shift 点培养，以副手赤炎晶和六点灵气精炼。满级并达到下一境界后，副手持月华玉，按住 Shift 点进阶，同时消耗常规进阶灵石，永久增加两点法宝威力。"),
    HERBALISM("药圃交收", "从幽竹灵谷采七叶药苗，在耕地上复种，成熟后空手采收。木灵脉能加快药苗成熟，不消耗储量。两苗配粗青木灵晶可合成三相丹砂；七叶药苗也可代甜浆果入炉。宗门丹师收四苗付一枚绿宝石，也出售种苗。");

    final String title, directions;
    ArtCommission(String title, String directions) { this.title = title; this.directions = directions; }

    public boolean complete(ServerPlayer player) {
        var book = Ledger.of(player);
        String key = "arts." + name();
        if (book.done(key)) return false;
        book.tag.putString(key, "done");
        Cultivation.awardExperience(player, 12);
        StoryJournal.tell(player, "委托完成 · " + title + "，修为 +12");
        return true;
    }

    static void show(ServerPlayer p) {
        var book = Ledger.of(p);
        for (var task : values())
            StoryJournal.tell(p, (book.done("arts." + task.name()) ? "〔已成〕" : "〔待办〕") + task.title + "　" + task.directions);
    }
}
