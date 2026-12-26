package dev.warppipes;

import java.util.*;
import buildcraft.api.v2.*;
import buildcraft.api.v2.energy.*;
import buildcraft.lib.internal.mj.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.items.*;

public final class Port extends BlockEntity implements MenuProvider,MjPortProvider,MjDemandPort {
    static final long MJ=MjAmount.MICRO_MJ_PER_MJ, CAP=10_000*MJ, BURST=128*MJ;
    static final int OFF=30000, RETURN=30001;
    private static final Direction[] SIDES=Direction.values();
    private static final MjPortDescriptor INPUT=new MjPortDescriptor(
        net.minecraft.resources.ResourceLocation.parse("buildcraft:mj"),
        Set.of(MjPortRole.CONNECTOR,MjPortRole.CONSUMER,MjPortRole.REDSTONE_RECEIVER,MjPortRole.READABLE),
        MjAmount.ofMicro(CAP),MjAmount.ZERO);
    public final boolean power;
    boolean receiver, hold;
    int frequency=-1;
    private boolean registered,removed;
    private long energy;
    private int slot, peer, face;
    long lastMove=-100L;
    int state=0;

    public Port(BlockPos pos,BlockState bs){
        super(WarpPipes.TILE.get(),pos,bs);
        power=bs.is(WarpPipes.POWER.get());
    }
    private final class Cargo extends ItemStackHandler {
        private boolean internal;
        Cargo(){super(9);}
        @Override protected void onContentsChanged(int i){setChanged();}
        @Override public boolean isItemValid(int i,ItemStack s){return !power&&(internal||!receiver)&&frequency>=0&&!removed;}
        @Override public ItemStack insertItem(int i,ItemStack s,boolean simulate){
            if(!isItemValid(i,s)||level==null||level.isClientSide||isRemoved())return s;
            return super.insertItem(i,s,simulate);
        }
        @Override public ItemStack extractItem(int i,int count,boolean simulate){
            if(!receiver||removed||level==null||level.isClientSide||isRemoved())return ItemStack.EMPTY;
            return super.extractItem(i,count,simulate);
        }
        ItemStack deposit(ItemStack s,boolean simulate){
            internal=true;
            try{
                for(int i=0;i<getSlots()&&!s.isEmpty();i++)s=super.insertItem(i,s,simulate);
                return s;
            }finally{internal=false;}
        }
        void consume(int i,int count){super.extractItem(i,count,false);}
    }
    private final Cargo contents=new Cargo();
    final IItemHandler goods=new IItemHandler(){
        @Override public int getSlots(){return contents.getSlots();}
        @Override public int getSlotLimit(int i){return contents.getSlotLimit(i);}
        @Override public ItemStack getStackInSlot(int i){return contents.getStackInSlot(i).copy();}
        @Override public boolean isItemValid(int i,ItemStack s){return contents.isItemValid(i,s);}
        @Override public ItemStack insertItem(int i,ItemStack s,boolean sim){return contents.insertItem(i,s,sim);}
        @Override public ItemStack extractItem(int i,int count,boolean sim){return contents.extractItem(i,count,sim);}
    };
    int count(){
        int total=0;
        for(int i=0;i<9;i++)total+=contents.getStackInSlot(i).getCount();
        return total;
    }
    int selection(){return frequency<0?OFF:frequency+(receiver?10000:hold?20000:0);}
    int key(){return frequency<0||hold?-1:frequency+(power?10000:0);}
    int partners(){
        return key()<0||!(level instanceof ServerLevel sl)?0:Links.get(sl).peers(key(),receiver).size();
    }
    boolean usable(Player p){
        return !removed&&!isRemoved()&&p.level()==level&&level.getBlockEntity(worldPosition)==this
            &&p.distanceToSqr(worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5)<=64
            &&!p.isSpectator()&&p.mayBuild()&&level.mayInteract(p,worldPosition);
    }
    public boolean configure(int selection){
        if(!(level instanceof ServerLevel sl)||removed||selection<0||selection>OFF||(!power&&selection>=20000&&selection<OFF))return false;
        if(selection==selection())return true;
        frequency=selection==OFF?-1:selection%10000;
        receiver=selection/10000==1;
        hold=selection/10000==2;
        peer=face=state=0;
        lastMove=-100;
        register(sl);
        setChanged();
        level.invalidateCapabilities(worldPosition);
        level.updateNeighborsAt(worldPosition,getBlockState().getBlock());
        return true;
    }
    private void register(ServerLevel sl){
        Links.get(sl).set(worldPosition,key(),receiver);
        registered=true;
    }
    @Override public Component getDisplayName(){return getBlockState().getBlock().getName();}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player player){return new WarpMenu(id,inv,this);}
    void withdraw(Player p){
        for(int i=0;i<9;i++){
            ItemStack s=contents.getStackInSlot(i).copy();
            if(s.isEmpty())continue;
            p.getInventory().add(s);
            contents.setStackInSlot(i,s);
        }
    }
    void detach(ServerLevel sl){
        if(removed)return;
        removed=true;
        Links.get(sl).set(worldPosition,-1,false);
        for(int i=0;i<9;i++){
            var s=contents.getStackInSlot(i);
            if(!s.isEmpty()){
                contents.setStackInSlot(i,ItemStack.EMPTY);
                Containers.dropItemStack(sl,worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5,s);
            }
        }
    }

    // The MJ API reports accepted energy. The legacy pipe capability reports the unused remainder.
    final IMjRedstoneReceiver bridge=new IMjRedstoneReceiver(){
        public boolean canConnect(IMjConnector c){return power&&!removed;}
        public boolean canReceive(){return canInsert();}
        public long getPowerRequested(){return requested().microMj();}
        public long receivePower(long offer,FluidAction mode){
            return offer<=0?offer:offer-insert(MjAmount.ofMicro(offer),mode.simulate()?OperationMode.SIMULATE:OperationMode.EXECUTE)
                    .transferred().microMj();
        }
    };
    @Override public Optional<MjPort> mjPort(Direction s){return canInsert()?Optional.of(this):Optional.empty();}
    @Override public Optional<MjPortDescriptor> mjPortDescriptor(Direction s){return canInsert()?Optional.of(INPUT):Optional.empty();}
    @Override public boolean canInsert(){return power&&!receiver&&!removed&&!isRemoved()&&frequency>=0;}
    @Override public boolean canExtract(){return false;}
    @Override public MjAmount stored(){return MjAmount.ofMicro(energy);}
    @Override public MjAmount capacity(){return MjAmount.ofMicro(CAP);}
    @Override public MjAmount requested(){return MjAmount.ofMicro(canInsert()?CAP-energy:0);}
    @Override public MjTransferResult extract(MjAmount n,OperationMode mode){return MjTransferResult.none(n);}
    @Override public MjTransferResult insert(MjAmount n,OperationMode mode){
        if(!canInsert()||level==null||level.isClientSide)return MjTransferResult.none(n);
        long add=Math.min(n.microMj(),CAP-energy);
        if(add<=0)return MjTransferResult.none(n);
        if(!mode.isSimulation()){energy+=add;setChanged();}
        return MjTransferResult.of(n,MjAmount.ofMicro(add));
    }
    private long supply(ServerLevel sl,long available){
        var api=BuildCraftApi.service(BuildCraftServices.ENERGY);
        for(int i=0;i<6;i++){
            Direction d=SIDES[(face+i)%6];
            var at=worldPosition.relative(d);
            if(!sl.hasChunkAt(at)||sl.getBlockEntity(at) instanceof Port)continue;
            Direction side=d.getOpposite();
            var sink=api.port(sl,at,side).orElse(null);
            if(sink==null||!sink.canInsert())continue;
            long amount=available;
            if(sink instanceof MjDemandPort demand)amount=Math.min(amount,demand.requested().microMj());
            if(amount<=0)continue;
            long limit=sink.insert(MjAmount.ofMicro(amount),OperationMode.SIMULATE).transferred().microMj();
            if(limit<=0)continue;
            long moved=sink.insert(MjAmount.ofMicro(Math.min(limit,amount)),OperationMode.EXECUTE).transferred().microMj();
            if(moved>0){face=(face+i+1)%6;return moved;}
        }
        return 0;
    }
    // Direct delivery uses only the accepted portion. Never fire cargo into an unknown pipe route.
    private int deliver(ServerLevel sl,ItemStack in){
        boolean pull=false;
        for(int i=0;i<6;i++){
            Direction d=SIDES[(face+i)%6];
            var at=worldPosition.relative(d);
            if(!sl.hasChunkAt(at)||sl.getBlockEntity(at) instanceof Port)continue;
            Direction side=d.getOpposite();
            var pipe=BuildCraftApi.service(BuildCraftServices.PIPES).pipe(sl,at).orElse(null);
            if(pipe!=null){
                String id=pipe.typeId().getPath();
                if(pipe.connectedSides().contains(side)&&(id.equals("wood_item")||id.equals("diamond_wood_item")||id.equals("emerald_item")))pull=true;
                continue;
            }
            var h=sl.getCapability(Capabilities.ItemHandler.BLOCK,at,side);
            if(h==null)continue;
            int offered=in.getCount()-ItemHandlerHelper.insertItemStacked(h,in.copy(),true).getCount();
            if(offered<=0)continue;
            var left=ItemHandlerHelper.insertItemStacked(h,in.copyWithCount(offered),false);
            int accepted=offered-left.getCount();
            if(accepted>0){face=(face+i+1)%6;return accepted;}
        }
        if(pull)return in.getCount()-contents.deposit(in.copy(),false).getCount();
        return 0;
    }
    void tick(ServerLevel sl){
        if(removed)return;
        if(!registered)register(sl);
        if(frequency<0||hold||receiver)return;
        long now=sl.getGameTime();
        if(!power && now%4!=0)return;
        if(power && energy==0){state=0;return;}
        if(!power){
            int i=0;
            while(i++<9&&contents.getStackInSlot(slot).isEmpty())slot=(slot+1)%9;
            if(contents.getStackInSlot(slot).isEmpty()){state=0;return;}
        }
        var destinations=Links.get(sl).peers(key(),false);
        int total=destinations.size();
        if(total==0){state=0;return;}
        if(state==2 && now%8!=0)return;
        long budget=Math.min(energy,BURST);
        int initial=peer%total;
        int firstNext=-1;
        for(int i=0;i<total;i++){
            int index=(initial+i)%total;
            var pos=destinations.get(index);
            if(!sl.hasChunkAt(pos)||!(sl.getBlockEntity(pos) instanceof Port to)||!to.receiver
                    ||to.removed||to.isRemoved()||to.key()!=key())continue;
            if(power){
                if(budget<=0)break;
                long moved=to.supply(sl,budget);
                if(moved<=0)continue;
                energy-=moved;budget-=moved;
            }else{
                int moved=to.deliver(sl,contents.getStackInSlot(slot));
                if(moved<=0)continue;
                contents.consume(slot,moved);
            }
            if(firstNext<0)firstNext=(index+1)%total;
            lastMove=to.lastMove=now;
            to.state=1;
            setChanged();
            if(!power)break;
        }
        if(firstNext>=0){state=1;peer=firstNext;}else state=2;
        if(!power)slot=(slot+1)%9;
    }
    @Override protected void saveAdditional(CompoundTag n,HolderLookup.Provider lookup){
        super.saveAdditional(n,lookup);
        n.putInt("Selection",selection());n.putLong("MicroMJ",energy);
        n.put("Cargo",contents.serializeNBT(lookup));
        n.putInt("Peer",peer);n.putInt("Face",face);n.putInt("Slot",slot);
    }
    @Override protected void loadAdditional(CompoundTag n,HolderLookup.Provider lookup){
        super.loadAdditional(n,lookup);
        int setting=n.contains("Selection")?n.getInt("Selection"):OFF;
        if(setting<0||setting>=OFF||(!power&&setting>=20000))setting=OFF;
        frequency=setting==OFF?-1:setting%10000;
        receiver=setting/10000==1;hold=setting/10000==2;
        energy=power?Math.clamp(n.getLong("MicroMJ"),0L,CAP):0;
        if(n.contains("Cargo")&&!power){
            var cargo=n.getCompound("Cargo").copy();
            cargo.putInt("Size",9);
            contents.deserializeNBT(lookup,cargo);
        }
        face=Math.floorMod(n.getInt("Face"),6);slot=Math.floorMod(n.getInt("Slot"),9);
        peer=Math.max(0,n.getInt("Peer"));registered=false;
    }
}
