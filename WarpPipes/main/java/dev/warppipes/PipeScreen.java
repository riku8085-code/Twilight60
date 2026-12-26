package dev.warppipes;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import java.util.Locale;

@EventBusSubscriber(modid=WarpPipes.ID,value=Dist.CLIENT)
public final class PipeScreen extends AbstractContainerScreen<WarpMenu> {
    @SubscribeEvent public static void register(RegisterMenuScreensEvent e){
        e.register(WarpPipes.MENU.get(),PipeScreen::new);
    }
    static final int LIGHT=0xfff1f5f1, SOFT=0xffbbccd2;
    private final int accent;
    private EditBox freq;
    private Button role,apply,extra;
    private int mode;
    private String draft;
    public PipeScreen(WarpMenu m,Inventory inv,Component title){
        super(m,inv,title);
        imageWidth=236;imageHeight=194;
        accent=m.power?0xffffc35a:0xff62e9d6;
        int choice=m.value(0);
        mode=choice==Port.OFF?0:choice/10000;
        draft=Integer.toString(choice%10000);
    }
    Button button(int x,int y,int w,String name,Runnable r){
        return addRenderableWidget(Button.builder(Component.literal(name),b->r.run())
            .bounds(leftPos+x,topPos+y,w,19).build());
    }
    static String mode(int i){return i==1?"受信":i==2?"蓄電":"送信";}
    @Override protected void init(){
        super.init();
        freq=addRenderableWidget(new EditBox(font,leftPos+14,topPos+56,83,17,Component.literal("周波数")));
        freq.setMaxLength(4);
        freq.setFilter(v->v.matches("[0-9]{0,4}"));
        freq.setValue(draft);
        freq.setResponder(s->draft=s);
        role=button(104,55,58,mode(mode),()->{mode=(mode+1)%2;});
        apply=button(166,55,57,"適用",this::apply);
        button(13,158,62,"切断",()->send(Port.OFF));
        extra=button(78,158,83,menu.power?"蓄電する":"荷物を回収",()->{
            if(!menu.power){send(Port.RETURN);return;}
            mode=menu.value(0)/10000==2?0:2;
            apply();
        });
        button(165,158,58,"閉じる",this::onClose);
    }
    private void send(int code){minecraft.gameMode.handleInventoryButtonClick(menu.containerId,code);}
    private void apply(){if(!draft.isEmpty())send(10000*mode+Integer.parseInt(draft));}
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(key==257||key==335){apply();return true;}
        if(freq.isFocused()&&key!=256){freq.keyPressed(key,scan,mods);return true;}
        return super.keyPressed(key,scan,mods);
    }
    @Override public void render(GuiGraphics g,int x,int y,float dt){
        int v=menu.value(0);
        role.setMessage(Component.literal(mode(mode)));
        boolean valid=!draft.isEmpty();
        apply.active=valid&&v!=mode*10000+Integer.parseInt(draft);
        extra.active=menu.power?valid:menu.value(2)>0;
        if(menu.power)extra.setMessage(Component.literal(v/10000==2?"送信を再開":"蓄電する"));
        super.render(g,x,y,dt);
        renderTooltip(g,x,y);
    }
    private void text(GuiGraphics g,String s,int x,int y,int c){g.drawString(font,s,leftPos+x,topPos+y,c,false);}
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override protected void renderBg(GuiGraphics g,float dt,int x,int y){
        int a=leftPos,b=topPos,v=menu.value(0),other=menu.value(1),count=menu.value(2),flow=menu.value(4);
        int m=v/10000;
        g.fill(a-2,b-2,a+238,b+196,0xff080f14);
        g.fill(a,b,a+236,b+194,0xff1d3039);
        g.fill(a,b,a+236,b+28,0xff0f212a);
        g.fill(a,b,a+4,b+28,accent);
        text(g,title.getString(),13,10,LIGHT);
        String badge=v==Port.OFF?"未接続":String.format(Locale.ROOT,"%04d  %s",v%10000,mode(m));
        text(g,badge,223-font.width(badge),10,accent);
        text(g,"周波数  0 ～ 9999",13,39,SOFT);
        text(g,"動作",105,39,SOFT);
        text(g,"接続先   "+other+" 台",13,87,LIGHT);
        String status=m==3?"設定待ち":m==2?"蓄電中":other==0?"相手なし":
            flow==2?"出力待ち":flow==1?"転送中":"待機中";
        text(g,status,223-font.width(status),87,accent);
        g.fill(a+13,b+102,a+223,b+103,0xff435963);
        String amount=menu.power?String.format(Locale.ROOT,"%,d.%02d / 10,000 MJ",count,menu.value(3)):count+" 個";
        text(g,menu.power?"内部電力":"保管中",13,112,SOFT);
        text(g,amount,223-font.width(amount),112,LIGHT);
        g.fill(a+13,b+126,a+223,b+130,0xff0b1d26);
        g.fill(a+13,b+126,a+13+Math.min(210,count*210/(menu.power?10000:576)),b+130,accent);
        String tip=m==3?"周波数と動作を選んで適用":
            m==2?"送信を再開するまで電力を保存":
            m==1?(menu.power?"機械か木製エネルギーパイプへ":"チェストを隣に設置"):
            menu.power?"エンジンかMJパイプから入力":"輸送パイプかホッパーで入力";
        text(g,tip,13,138,SOFT);
        text(g,"同じ世界・同じ種類の回線で共有",13,181,SOFT);
    }
}
