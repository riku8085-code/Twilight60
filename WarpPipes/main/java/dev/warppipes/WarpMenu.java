package dev.warppipes;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class WarpMenu extends AbstractContainerMenu {
    private final Port port;
    final boolean power;
    private final ContainerData data;
    WarpMenu(int id,Inventory inv,RegistryFriendlyByteBuf buf){
        this(id,null,buf.readBoolean(),buf.readInt());
    }
    WarpMenu(int id,Inventory inv,Port p){
        this(id,p,p.power,p.selection());
    }
    private WarpMenu(int id,Port p,boolean power,int initial){
        super(WarpPipes.MENU.get(),id);
        this.port=p;this.power=power;
        if(p==null){
            data=new SimpleContainerData(5);
            data.set(0,initial);
        }else data=new ContainerData(){
            public int getCount(){return 5;}
            public void set(int i,int v){}
            public int get(int i){return switch(i){
                case 0->p.selection();
                case 1->Math.min(p.partners(),32767);
                case 2->power?(int)(p.stored().microMj()/Port.MJ):p.count();
                case 3->power?(int)(p.stored().microMj()%Port.MJ*100/Port.MJ):0;
                case 4->p.state==2?2:p.getLevel().getGameTime()-p.lastMove<25?1:0;
                default->0;
            };}
        };
        addDataSlots(data);
    }
    public int value(int n){return data.get(n);}
    @Override public boolean stillValid(Player p){return port==null||port.usable(p);}
    @Override public ItemStack quickMoveStack(Player p,int i){return ItemStack.EMPTY;}
    @Override public boolean clickMenuButton(Player player,int action){
        if(port==null||player.containerMenu!=this||!stillValid(player))return false;
        if(action==Port.RETURN&&!power){port.withdraw(player);broadcastChanges();return true;}
        if(!port.configure(action))return false;
        broadcastChanges();
        return true;
    }
}
