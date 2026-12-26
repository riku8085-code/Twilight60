package dev.warppipes;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.common.world.chunk.TicketHelper;

// Each ServerLevel owns a separate address book. No references to unloaded worlds or block entities.
final class Links extends SavedData {
    private static final Factory<Links> FACTORY=new Factory<>(Links::new,Links::load);
    private record End(int key, boolean output) {}
    private static final class Group {
        final ArrayList<BlockPos> sources=new ArrayList<>(), sinks=new ArrayList<>();
        List<BlockPos> side(boolean output){return output?sinks:sources;}
        boolean paired(){return !sources.isEmpty()&&!sinks.isEmpty();}
    }
    private final Map<BlockPos,End> index=new HashMap<>();
    private final Map<Integer,Group> channels=new HashMap<>();
    private final Set<BlockPos> pinned=new HashSet<>(), changed=new HashSet<>();
    static Links get(ServerLevel l){return l.getDataStorage().computeIfAbsent(FACTORY,"warppipes_links");}

    List<BlockPos> peers(int key,boolean output){
        var group=channels.get(key);
        return group==null?List.of():group.side(!output);
    }
    boolean live(BlockPos pos){
        var e=index.get(pos);
        return e!=null && channels.get(e.key).paired();
    }
    void set(BlockPos pos,int key,boolean output){
        End old=index.get(pos);
        End next=key<0?null:new End(key,output);
        if(Objects.equals(old,next))return;
        if(old!=null){
            Group g=channels.get(old.key);
            g.side(old.output).remove(pos);
            index.remove(pos);
            changed.add(pos);
            if(g.sinks.isEmpty()&&g.sources.isEmpty())channels.remove(old.key);
            else changed.addAll(g.side(!old.output));
        }
        if(next!=null){
            Group group=channels.computeIfAbsent(key,k->new Group());
            group.side(output).add(pos);
            index.put(pos,next);
            changed.add(pos);
            changed.addAll(group.side(!output));
        }
        setDirty();
    }
    // Delay changes until after the level tick to avoid nested chunk loads inside block callbacks.
    void refresh(ServerLevel level){
        if(changed.isEmpty())return;
        var todo=List.copyOf(changed);
        changed.clear();
        for(var pos:todo){
            boolean keep=live(pos);
            if(keep==pinned.contains(pos))continue;
            WarpPipes.TICKETS.forceChunk(level,pos,pos.getX()>>4,pos.getZ()>>4,keep,true);
            if(keep)pinned.add(pos);else pinned.remove(pos);
        }
    }
    void audit(ServerLevel l){
        for(var p:List.copyOf(pinned)){
            if(!l.hasChunkAt(p))continue;
            if(l.getBlockEntity(p) instanceof Port port)set(p,port.key(),port.receiver);
            else set(p,-1,false);
        }
    }
    static void validate(ServerLevel l,TicketHelper tickets){
        var data=get(l);
        for(var entry:new HashMap<>(tickets.getBlockTickets()).entrySet()){
            var p=entry.getKey();
            var set=entry.getValue();
            if(data.live(p)&&set.ticking().size()==1&&set.ticking().contains(new ChunkPos(p).toLong())
                    &&set.nonTicking().isEmpty())data.pinned.add(p);
            else tickets.removeAllTickets(p);
        }
    }
    static Links load(CompoundTag n,HolderLookup.Provider lookup){
        var d=new Links();
        for(Tag value:n.getList("Ports",Tag.TAG_COMPOUND)){
            CompoundTag entry=(CompoundTag)value;
            int k=entry.getInt("Key");
            if(k>=0&&k<20000)d.set(BlockPos.of(entry.getLong("Pos")),k,entry.getBoolean("Output"));
        }
        d.setDirty(false);
        return d;
    }
    @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider lookup){
        ListTag list=new ListTag();
        index.forEach((pos,e)->{
            var tag=new CompoundTag();
            tag.putLong("Pos",pos.asLong());tag.putInt("Key",e.key);tag.putBoolean("Output",e.output);
            list.add(tag);
        });
        n.put("Ports",list);
        return n;
    }
}
