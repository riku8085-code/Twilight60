package dev.traildogs;

import doggytalents.common.entity.Dog;
import doggytalents.common.entity.texture.DogSkinData;
import java.util.HashMap;
import java.util.Map;

public record Coat(Breed breed, int tier, String model, String label, String hash) {
    private static final class Index {
        static final Map<String,Coat> byHash=new HashMap<>();
        static final Coat[][] variants=new Coat[Breed.values().length][3];
        static {
            for(Coat c:CoatTable.ALL){
                if(byHash.put(c.hash,c)!=null || variants[c.breed.ordinal()][c.tier]!=null)
                    throw new IllegalStateException(c.model);
                variants[c.breed.ordinal()][c.tier]=c;
            }
        }
    }
    public static Coat of(Breed b,int tier){return Index.variants[b.ordinal()][tier];}
    public static Coat find(String hash){return Index.byHash.get(hash);}
    public static Coat current(Dog d){return find(d.getSkinData().getHash());}
    public DogSkinData skin(){return new DogSkinData(hash,DogSkinData.Version.VERSION_1);}
    public static int wildTier(int n){return n<85?0:n<99?1:2;}
    public static int inherit(int tier,int n){return n==0?2:tier;}
    public static boolean allowed(Dog dog,DogSkinData incoming){
        Coat lock=((Breed.Carrier)dog).traildogs$coat();
        String hash=incoming==null?"":incoming.getHash();
        return lock==null?find(hash)==null:lock.hash.equals(hash);
    }
}
