package com.example.examplemod.quest;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.example.examplemod.quest.Place.*;

/** Printed IDs are also save keys. Never use the order of the quest list as a save value. */
final class Story {
    record Reply(String id, String label, String retry) {}
    record Step(String id, Place place, String line, List<Reply> replies) {}
    record Quest(String id, String title, String reward, List<String> needs, List<Step> steps) {}
    static final Map<String, Quest> ALL = new LinkedHashMap<>();
    static final List<String> CHAPTERS = List.of("梦入仙域","仙门寻道","幽墟往事","九霄问道","归墟渡劫");

    static Reply yes(String id, String label) { return new Reply(id, label, ""); }
    static Reply no(String id, String label, String retry) { return new Reply(id, label, retry); }
    static Step at(String id, Place place, String line, Reply... replies) { return new Step(id,place,line,List.of(replies)); }
    static Step doAt(String id, Place place, String line, String action) { return at(id,place,line,yes("do",action)); }
    static void quest(String id, String title, String reward, String needs, Step... steps) {
        ALL.put(id, new Quest(id,title,reward,needs.isEmpty() ? List.of() : List.of(needs.split(" ")), List.of(steps)));
    }

    static {
        quest("M01","背面的刻痕","渡牌证词 · 个人入梦凭据","",
            doAt("turn",GUARD,"讲述者递来渡牌。正面刻着十七人登船。他把你的手引到牌背：「数数最后一道。」","翻面，摸过第十八道凹槽"),
            at("rubbing",GUARD,"两幅拓纹摊开。主缆的木刺顺向倒伏，尾缆的旧槽上又压出一道逆纹。哪根缆曾二次受力？",
                no("main","主缆","讲述者：「顺着木刺再摸一次。哪处旧压痕上又叠了一道？」"),yes("tail","尾缆")));
        quest("M02","空位有人","灯娘现身 · 渡亭回梦点","M01",
            doAt("first",ROPE1,"干河里留着一行湿脚印，第一根松缆拖在脚边。","循脚印系第一根缆"),
            doAt("second",ROPE2,"湿脚印绕过旧船肋。第二个缆圈从桩头滑了下来。","收紧第二根缆"),
            doAt("back",ROPE3,"亭柱正面只有十七个系缆孔。绕到背面，还能摸到一根浸湿的绳。","从亭背拉第三根缆"));
        quest("M03","借你一格","留舱戒 · 云壑通行","M02",
            doAt("borrow",LAMP,"空船上停着一碗还温的水。灯娘摘下帆环：「借你一格。里头的干线，替我拿一下。」","接过留舱戒"),
            doAt("thread",LAMP,"灯娘指了指帆环内圈：「干线压在最后一道刻痕里。」握住留舱戒，潜行右键或点下方动作取线。","从戒内取干线"),
            doAt("sleeve",PASSENGER,"迷路渡客举起裂开的袖口。岸上已经有人开始点名。","用干线缝好袖口"),
            doAt("voices",LAMP,"岸上依次应了十七声。第十八声从你身后传来。灯娘：「你若在岸上听见我的名字，也替我应一声，好么？」","回身应她，收下帆环"));
        quest("M04","两份平安账","同墨账页 · 渡工试资格","M03",
            doAt("ink",MONK,"知客僧：「这两页是分开寄存的。你看，各有半个墨圈。」","把两页叠在窗光下"),
            at("report",TABLE,"晏衡问：「十七人全部归来，有几份独立底稿？」",yes("one","两页同出一份底稿"),no("two","有两份见证","把墨圈合在窗光下，连错笔都重合。")));
        quest("M05","四门一课","确认师承 · 本门功法 · 四门委托","M04",
            doAt("lesson",TABLE,"顾照川辨空索，叶绛探腕温，石砚舟听浪定桩，晏衡对齐星尺。四人都望向桥下同一名渡客。","站上交班台试学"),
            at("master",TABLE,"可反复演练四招。选定师父后，此次渡工试与故事沿这份师承推进。",
                yes("try_taixu","试斩空索"),yes("try_danxia","试温脉息"),yes("try_xuanwu","试定桩"),yes("try_tianyan","试标路"),
                yes("taixu","拜顾照川"),yes("danxia","拜叶绛"),yes("xuanwu","拜石砚舟"),yes("tianyan","拜晏衡")),
            doAt("rescue",TABLE,"渡客被困在桥板下。师父退开一步，等你亲自接手。","施展本门救援手法"));
        quest("M06","第二声铃","交班铃 · 两岸答令","M05",
            doAt("ring",BRIDGE,"旧桥头的铃还系在绳上。","敲响召集铃"),
            doAt("answer",DAM,"坝脚绳索一紧，从对岸传来第二声。","沿绳辨认答铃"),
            doAt("listen",TABLE,"退到两岸都听得见的地方。灯娘一字不差地复述了水下的号令。","叠听撤桥令与封坝令"));
        quest("M07","一包帆料","帆料货签 · 回执后的口粮记录","M06",
            doAt("label",MERCHANT,"后裔念「一包」，又请你读布样背面的小字：「许家领用」。货栈编号仍清晰可见。","核对家藏布样与货签"),
            doAt("store",STOCK,"沉城下层，帆料架背后竟有床和碗。领用记录每日一笔，末笔晚于上岸回执。","按货号查验值房口粮"));
        quest("M08","夹页未焚","原簿副本 · 未发交班令 · 返照录","M07",
            doAt("before",ROOM,"岑墨把纸按在床边水痕下：「先记涨潮前，床脚还是干的。」","用返照录看涨潮前一刻"),
            doAt("after",ROOM,"潮涨后纸背透出半边印纹，恰与原簿骑缝相合。","重放涨潮后一刻，拼合骑缝印"),
            doAt("seal",ROOM,"岑墨承认亲手封名。你问他为何留副本。他答：「我盼她有一天能拿这个来告我。」","抄录原簿与交班令"));
        quest("M09","照汐的汐","缝帆人自述 · 照汐同意出庭","M08",
            doAt("name",WATCHER,"守望者在石台展开寄存的自述：「照汐，潮汐的汐。船上都喊我灯娘。」","跟读断句，收录自称"),
            at("call",LAMP,"你喊「许照汐」。她抬起头。旧令在你手里，旧线在她腕上。",yes("order","先请她听旧令"),yes("wrist","先请她看腕上的旧线")),
            doAt("testify",LAMP,"「弟弟说第二天接我。这句话，我想自己去说。」岑墨将印交给她。","听照汐亲自决定出庭"));
        quest("M10","谁算在船上","回执更正为同源、待归、本人在场","M09",
            at("copies",BENCH,"第一席：「两册足以相证吗？」",yes("ink","并置同墨账页与渡牌"),no("food","出示货签","货签能证明领用。要查两册的来源，请重看两个墨圈。")),
            at("bed",BED_BENCH,"第二席：「货栈无人留宿。」",no("bell","出示交班铃","铃上没有值房的领用记录。"),yes("food","出示帆料货签")),
            at("person",NAME_BENCH,"第三席：「无人报过姓名。」",yes("voice","请照汐亲读自述"),no("speak","替她报姓名","她就在席前。自述该由谁来读？")));
        quest("M11","十七分之十七","停止自动续封 · 晏衡交出算席","M10",
            doAt("print",CALC,"原簿与岑墨指印相合。掌灯人的名字竟写在阵眼栏。","将掌灯人移回乘客栏"),
            at("question",CALC,"十七盏岸灯旁多了一盏水里的灯，两位签令者都在场。",yes("yan","先问晏衡"),yes("cen","先问岑墨")),
            doAt("stop",CALC,"二人各认签令。晏衡放开算席，旧阵还能撑到下一潮。","亲手停下自动续封"));
        quest("M12","空席留给谁","待签轮值簿 · 归墟潮眼通行","M11",
            doAt("will",RELAY,"照汐：「我愿守到有人应答为止。」","先听完照汐的意愿"),
            doAt("first",RELAY,"第一位值守者走上实演台。","请第一人报出路标"),
            doAt("next",RELAY,"第二人报同一处路标，第一人退开，灯仍亮着。","核对路标，接过待签轮值簿"));
        quest("M13","牵渡","候渡台众人脱险","M12",
            at("flow",TIDE,"潮水擦过旧缆痕，哪道纹指向回流？",no("main","主缆","回头看渡牌上的逆纹。"),yes("tail","尾缆")),
            doAt("one",PILE,"第一名渡客正被浪推离桩柱。","牵回第一名渡客"),
            doAt("two",BOARD,"桥板另一端传来拉绳声。","牵回第二名渡客"),
            at("bridge",BOARD,"候渡台还有一具能用的绞盘。架稳桥板再自己过桥。",yes("art","施展本门手法架桥"),yes("winch","摇动候渡台绞盘")),
            doAt("cross",SIGNAL,"桥板稳住了，众人在彼岸等你。","踏过最后一块桥板"));
        quest("M14","报标","照汐解缆 · 开放交班空席","M13",
            at("rope",SIGNAL,"第一浪遮住来路。绳振一下，向受过两次力的绳报标。",no("main","主缆","渡牌逆纹在尾端。"),yes("tail","尾缆")),
            at("cargo",SIGNAL,"第二浪遮住人影。假岸有两本相同墨圈的账。谁能证明回执后仍有人？",yes("user","领用人"),no("copy","抄账人","回看许家每日领取的口粮。")),
            at("name",SIGNAL,"第三浪遮住岸灯。绳振两下，报出她亲口留下的姓名。",no("lamp","掌灯人","草庵自述里，她先说的是名字。"),yes("zhaoxi","许照汐")));
        quest("M15","签下这一班","个人结局 · 四锚尾声与自由探索","M14",
            at("plan",SEAT,"照汐亲手解下尾缆。末班铃会封航；署首班要守到有人来替；共渡要各宗停课轮值、公开旧账。你可以暂离，回来再答。",
                yes("e1","敲末班铃，送她上岸"),yes("e2","自愿署首班，为她守一潮"),yes("e3","展开班表，交线给下一位")),
            at("sign",SEAT,"这次署名将写入个人故事。落笔后仍可回访两岸。",yes("confirm","确认落笔"),yes("leave","暂离席位，收回草签")));
        optional();
    }

    private static void optional() {
        quest("S01","剑柄里的钉","顾照川的桥端接班承诺","M05",
            doAt("scar",BRIDGE,"顾照川陪你蹲在悬桥裂口，指着断索上的旧剑痕。","沿断索查看剑痕"),
            doAt("nail",BRIDGE,"一枚旧桥钉恰好吻合剑柄的缺槽。","比对旧钉，把剑柄交回重铸"));
        quest("S02","空碗留床","叶绛的病舍接应承诺","M05",
            doAt("beds",INFIRMARY,"叶绛清点床位，三只药碗的缺口分别朝向三张病床。","依缺口将三只药碗放回床边"),
            doAt("bowl",INFIRMARY,"只剩一只空碗无处可放。叶绛还留着那张旧死签。","递回空碗，为未归者留床"));
        quest("S03","石背听潮","石砚舟的换岗时窗","M05",
            at("echo",DAM,"坝背水线倒写着。依次敲击三处石面，第三处的尾音最迟才落。",no("first","量第一处","这里的回声短，后面是实石。"),yes("third","量第三处暗渠")),
            doAt("tides",DAM,"一道水线干下去，另一级石阶露出来。","对照两次潮相，量退潮间隔"));
        quest("S04","算外一息","晏衡的独立复核承诺","M05",
            doAt("dark",TOWER,"岸灯熄了一盏，算师的计数却未动。","等熄灯后走入范围外的候渡格"),
            doAt("count",TOWER,"晏衡重新读数，给未归的人留下一格。","在格中请算师独立复核"));
        quest("H01","两岸同令","双端应答次序","M06 S01 S03",
            doAt("bridge",BRIDGE,"顾照川认出了桥端半幅铃形磨痕。","留下桥端铃声"),
            doAt("dam",DAM,"石砚舟在坝脚找到另一半磨痕。","留下坝脚铃声"),
            doAt("both",TABLE,"两人叠听，才知撤桥与封坝回应的是同一声召集。","记下双端答令次序"));
        quest("H02","袖底回针","半截帆线 · 回程结","M09",
            doAt("stitch",ROOM,"值房桌脚刻着回针纹。她把线头藏在哪？","重放退潮，把药碗移到窗光下"),
            doAt("drawer",ROOM,"碗影落在抽屉后。","沿碗影取半截帆线"),
            doAt("knot",LAMP,"照汐接回帆线，把线头藏进回针。","跟她给接班人系回程结"));
        quest("H03","第一张班表","已实演的共渡班表","M12 S01 S02 S03 S04 H01 H02",
            doAt("gu",BRIDGE,"顾照川把桥钉放在第一格。","请顾照川签桥端一班"),
            doAt("ye",INFIRMARY,"叶绛空出一张病床。","请叶绛签病舍一班"),
            doAt("shi",DAM,"坝师标出了退潮间隔。","请石砚舟签坝脚一班"),
            doAt("yan",TOWER,"晏衡把旧账摊开。","请晏衡签复核一班"),
            doAt("cen",ROOM,"岑墨带着印，坐在记录席。","请岑墨签记录席"),
            doAt("lamp",LAMP,"照汐伸手接线。","请照汐系首个回程结"),
            doAt("round",RELAY,"六个席位齐了，对岸传来答铃。","走完一轮交接，收好班表"));
    }
    private Story() {}
}

