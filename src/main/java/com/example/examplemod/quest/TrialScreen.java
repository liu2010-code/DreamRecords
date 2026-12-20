package com.example.examplemod.quest;

import com.example.examplemod.ui.DaoStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class TrialScreen extends AbstractContainerScreen<TrialMenu> {
    private final Button[] actions=new Button[3];
    private int displayedBase = -1;
    private static final int PAPER=0xffede0c4, INK=0xff38413b, FAINT=0xffa79978, RED=0xff9b463b, TEAL=0xff387468;

    public TrialScreen(TrialMenu menu, Inventory inv, Component title) {
        super(menu,inv,title);
        imageWidth=260; imageHeight=178;
    }

    @Override protected void init() {
        super.init();
        for (int i=0;i<actions.length;i++) {
            int index=i;
            actions[i]=addRenderableWidget(DaoStyle.button(Component.empty(),leftPos+10+i*81,topPos+147,78,20,
                    () -> {
                        if (menu.ready() && displayedBase == menu.buttonId(0) && actions[index].active)
                            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,displayedBase + index);
                    }));
        }
        update();
    }

    private void update() {
        if (!menu.ready()) {
            for (var action : actions) action.visible = action.active = false;
            return;
        }
        displayedBase = menu.buttonId(0);
        var labels=menu.trial().labels(menu.stage());
        for(int i=0;i<actions.length;i++) {
            actions[i].visible=i<labels.size();
            if (actions[i].visible) actions[i].setMessage(Component.literal(labels.get(i)));
            actions[i].active=actions[i].visible && (menu.trial().mode!=SceneTrial.Mode.ALIGN || i==2 ||
                    menu.stage()==0 && (i==0 ? menu.offset()>-2 : menu.offset()<2));
        }
    }

    @Override public void render(GuiGraphics g,int mx,int my,float partial) {
        update();
        super.render(g,mx,my,partial);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my) {
        DaoStyle.panel(g,leftPos,topPos,imageWidth,imageHeight);
        g.fill(leftPos+8,topPos+30,leftPos+252,topPos+139,PAPER);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my) {
        g.drawString(font,title,12,11,DaoStyle.GOLD,false);
        if (!menu.ready()) {
            caption(g,"正在同步试炼…",130,78);
            return;
        }
        var t=menu.trial(); int stage=menu.stage();
        g.drawString(font,(stage+1)+" / "+t.prompts.size(),218,11,DaoStyle.MUTED,false);
        g.drawWordWrap(font,Component.literal(t.prompts.get(stage)),15,38,230,INK);
        switch(t.mode) {
            case STITCH -> {
                g.fill(36,70,127,101,0xff627f75); g.fill(133,70,224,101,0xff627f75);
                for(int i=0;i<3;i++) {
                    int y=74+i*10;
                    g.fill(115,y,119,y+3,INK); g.fill(141,y,145,y+3,INK);
                    if(i<stage) g.fill(118,y+1,142,y+3,PAPER);
                }
                caption(g,"裂袖左襟",82,104); caption(g,"裂袖右襟",178,104);
            }
            case ALIGN -> {
                int x=130+menu.offset()*12;
                g.fill(64,84,196,86,FAINT);
                if(t==SceneTrial.SEAL) {
                    g.fill(109,68,151,71,RED); g.fill(109,68,112,84,RED); g.fill(148,68,151,84,RED);
                    g.fill(x-21,87,x-18,100,RED); g.fill(x+18,87,x+21,100,RED); g.fill(x-21,99,x+21,102,RED);
                } else {
                    for(int i=-3;i<=3;i++) {
                        g.fill(129+12*i, i==0 ? 66 : 75,132+12*i,83,i==0 ? RED : INK);
                        g.fill(x-1+12*i,87,x+2+12*i,i==0 ? 104 : 95,i==0 ? RED : INK);
                    }
                }
                caption(g,"横向偏移  " + menu.offset(),130,107);
            }
            case ROSTER -> {
                g.renderOutline(28,67,90,35,INK); g.renderOutline(142,67,90,35,INK);
                caption(g,"乘客 · 十七人",73,73); caption(g,"阵眼",187,73);
                caption(g,stage==0 ? "掌灯人" : "手中名签 · 掌灯人",stage==0 ? 187 : 130,stage==0 ? 88 : 105);
            }
            case WAVE -> {
                int tick= minecraft.player.tickCount/3;
                for(int i=0;i<36;i++) {
                    int y=85+(int)(Math.sin((i-tick)*.43)*(stage==0 ? 5 : 2));
                    g.fill(40+i*5,y,45+i*5,y+3,TEAL);
                }
                caption(g,t==SceneTrial.WAVE2 ? "假岸的两页账上留着同一个墨圈" : t==SceneTrial.WAVE1 ? "绳振 · 一下" : "绳振 · 两下",130,105);
            }
            default -> {
                var labels=t.labels(stage);
                for(int i=0;i<labels.size();i++) {
                    int x=130+(i*2-labels.size()+1)*36;
                    g.renderOutline(x-32,71,64,26,i<stage ? TEAL : FAINT);
                    caption(g,labels.get(i),x,80);
                }
            }
        }
        if(menu.retry()) g.drawWordWrap(font,Component.literal(t.retry),15,117,231,RED);
    }
    private void caption(GuiGraphics g,String text,int x,int y) {
        g.drawString(font,text,x-font.width(text)/2,y,INK,false);
    }
}

