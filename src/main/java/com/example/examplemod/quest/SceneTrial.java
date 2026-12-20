package com.example.examplemod.quest;

import java.util.List;

/** Each trial is attached to an existing story checkpoint. Ordinals are only used on the wire. */
enum SceneTrial {
    SLEEVE("沿裂口缝袖", "M03","sleeve","do", Mode.STITCH,
            List.of("先穿过左边的旧针眼。","托住裂口，从对侧针眼穿回。","线头回到袖底，收住最后一针。"),
            "这边的布还垂着。让线跨过裂口，再收针。"),
    CUT("听隙剑诀","M05","rescue","do",Mode.CUT,
            List.of("手搭索背。先找出还牵着渡客的绳。","渡客攀住主缆。循松垂的支索放下桥板。"),"这根绳还牵着人。先听另一根索的颤音。"),
    WARM("温脉息","M05","rescue","do",Mode.WARM,
            List.of("先在渡客腕上探到微弱的脉。","脉息回暖了。把另一只手递给他。","扶稳渡客，沿桥板将他送到对岸。"),"他还没有站稳。先照看腕上的脉，再搀扶过桥。"),
    PILES("镇潮步","M05","rescue","do",Mode.PILES,
            List.of("近岸石桩最先露出，先稳住来路。","再向外一步，听中桩的回声。","最后稳住远桩，让渡客踏过。"),"前一处还没站稳，别让后桩先吃力。"),
    STARS("校星式","M05","rescue","do",Mode.ALIGN,
            List.of("移动星尺，令上下两列刻度在同一条竖线上。","刻度相合。沿实路为渡客报标。"),"两列刻度仍有偏差。沿水平方向校准。"),
    SEAL("值房 · 骑缝印","M08","after","do",Mode.ALIGN,
            List.of("涨潮后的纸背透出半印。移动夹页，让书脊两侧的印线接合。","印线已经接合。翻读未发出的交班令。"),"两道印边错开了。把纸背的半印移到原簿印下。"),
    ROSTER("算席 · 乘客与阵眼","M11","print","do",Mode.ROSTER,
            List.of("核验原簿和岑墨的指印，再从阵眼栏取下掌灯人的名签。","把名签归回乘客栏，重新清点渡者。"),"看看哪一栏还缺一个应当被点到的人。"),
    WINCH("候渡台 · 起桥","M13","bridge","winch",Mode.WINCH,
            List.of("先把绳头挂上绞盘。","拉紧缆绳，桥板即将离水。","压下止回棘爪，稳住桥板。"),"桥板会滑回潮里。先挂索，再收紧，最后锁住。"),
    WAVE1("第一浪 · 来路","M14","rope","tail",Mode.WAVE,
            List.of("黑水吞没来路。回想渡牌背面，观察绳振。","向照汐报出受过两次力的绳。"),"渡牌上有一道逆纹，主缆上的木刺始终顺向。"),
    WAVE2("第二浪 · 人影","M14","cargo","user",Mode.WAVE,
            List.of("两处假岸同时亮起，灯下的账本各有半个墨圈。","账页同源。谁留下了回执之后的生活痕迹？"),"对照货签，口粮是给谁领用的？"),
    WAVE3("第三浪 · 岸灯","M14","name","zhaoxi",Mode.WAVE,
            List.of("岸灯被遮住。绳子振了两下，等照汐的声音。","请报她在石台自述中留下的姓名。"),"自述里，她先说了自己的名字，再说船上的称呼。");

    enum Mode { STITCH, CUT, WARM, PILES, ALIGN, ROSTER, WINCH, WAVE }
    final String title, quest, node, reply, retry;
    final Mode mode;
    final List<String> prompts;

    SceneTrial(String title,String quest,String node,String reply,Mode mode,List<String> prompts,String retry) {
        this.title=title; this.quest=quest; this.node=node; this.reply=reply; this.mode=mode;
        this.prompts=prompts; this.retry=retry;
    }

    static SceneTrial forStep(String id,String node,String reply,Ledger b) {
        if (id.equals("M05") && node.equals("rescue") || id.equals("M13") && node.equals("bridge") && reply.equals("art"))
            return forSchool(b.choice("M05","master"));
        for (var trial:values()) if (trial.quest.equals(id) && trial.node.equals(node)) {
            if (trial == WINCH && !reply.equals("winch")) return null;
            return trial;
        }
        return null;
    }

    static SceneTrial forSchool(String school) {
        return switch (school) {
            case "taixu" -> CUT;
            case "danxia" -> WARM;
            case "xuanwu" -> PILES;
            case "tianyan" -> STARS;
            default -> null;
        };
    }

    List<String> labels(int stage) {
        return switch(mode) {
            case STITCH -> List.of("左针眼","右针眼","袖底回针");
            case CUT -> List.of("拉紧的主缆","松垂的支索");
            case WARM -> List.of("探腕温脉","搀扶起身","护送抵台");
            case PILES -> List.of("近桩","中桩","远桩");
            case ALIGN -> List.of("左移","右移",this==SEAL
                    ? (stage==0 ? "合印" : "读交班令")
                    : (stage==0 ? "核对刻度" : "报标"));
            case ROSTER -> List.of("乘客栏","阵眼栏");
            case WINCH -> List.of("挂索","收绳","锁止");
            case WAVE -> stage==0 ? List.of(this==WAVE2 ? "叠看同墨账页" : "观察绳振") : switch(this) {
                case WAVE1 -> List.of("主缆","尾缆");
                case WAVE2 -> List.of("领用人","抄账人");
                default -> List.of("掌灯人","许照汐");
            };
        };
    }

    int expected(int stage) {
        return switch(mode) {
            case STITCH, CUT, WARM, PILES, WINCH -> stage;
            case ROSTER -> 1-stage;
            case ALIGN -> 2;
            case WAVE -> stage==0 || this==WAVE2 ? 0 : 1;
        };
    }
}

