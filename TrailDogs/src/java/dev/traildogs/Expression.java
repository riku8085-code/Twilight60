package dev.traildogs;

import doggytalents.common.entity.Dog;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Items;

/** Local pose weights. Never store the dog in this value: its key is weak. */
final class Expression {
    private float last=-1000, curiosity, effort, started;
    private boolean interested;
    private int side;
    private final float lag;
    Expression(Dog dog) {
        int seed=dog.getUUID().hashCode();
        side=(seed&1)==0?1:-1;
        lag=(seed>>>1)&3;
    }
    float eyes, tilt, sniff, left, right, earL, earR, pant;

    private static float smooth(float x) {
        x=Mth.clamp(x,0,1);
        return x*x*(3-2*x);
    }
    private static float beat(float t,float peak,float in,float out) {
        return smooth(1-Math.abs(t-peak)/(t<peak?in:out));
    }
    private static boolean hasBone(Dog dog) {
        if(!dog.isTame())return false;
        var owner=dog.getOwner();
        return owner!=null && owner.isAlive() && dog.distanceToSqr(owner)<36
            && (owner.getMainHandItem().is(Items.BONE)||owner.getOffhandItem().is(Items.BONE));
    }
    void update(Dog dog,int mode,float speed,boolean near) {
        float now=dog.tickCount+Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        float dt=now-last;
        if(dt>7||dt<0){curiosity=effort=0;interested=false;dt=0;}
        last=now;
        if(mode==2||!near){
            interested=false;
            curiosity=effort=tilt=sniff=left=right=earL=earR=pant=0;
            eyes=mode==2?.075f:1;
            return;
        }
        boolean look=hasBone(dog);
        if(look&&!interested){started=now+lag;side=-side;}
        interested=look;
        curiosity=Mth.approach(curiosity,look&&now>=started?1:0,dt*(look?.14f:.09f));
        boolean running=mode==0 && speed>.55f && !dog.isInWater();
        effort=Mth.approach(effort,running?1:0,dt*(running?.067f:.022f));
        float phase=now+(dog.getUUID().hashCode()&2047);
        float cycle=phase%268;
        // Irregular gaps, a slow blink and an occasional double blink.
        float blink=beat(cycle,16,1.4f,2.4f)+beat(cycle,92,2,3.8f)
            +beat(cycle,152,1.5f,2.3f)+beat(cycle,160,1.4f,2.5f)+beat(cycle,237,1.3f,2.3f);
        float focus=smooth(curiosity)*(1-.8f*speed);
        float t=now-started;
        float perk=focus*(.28f+.72f*beat(t,9,8,32));
        float twitch=phase%147;
        earL=.3f*beat(twitch,34,1.8f,5)+.14f*beat(twitch,41,1.6f,4)+.27f*perk;
        earR=.31f*beat(twitch,113,2,5)+.21f*perk;
        float idle=phase%173;
        float listen=beat(idle,75,7,16)*(1-focus)*(1-speed);
        tilt=side*perk*.265f+.079f*listen;
        sniff=.054f*(beat(t,12,3,4)+beat(t,20,3,5))*focus+.035f*listen;
        left=(side<0?.032f:.012f)*perk+.014f*listen-.015f*blink;
        right=(side>0?.032f:.012f)*perk-.015f*blink;
        eyes=1-.93f*blink;
        pant=smooth((effort-.15f)/.85f)*(.87f+.13f*Mth.sin(phase*.56f));
        if(dog.isInWater()||!dog.isAlive())pant=effort=0;
    }
}
