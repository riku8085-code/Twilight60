package dev.traildogs;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import doggytalents.DoggyAccessoryTypes;
import doggytalents.api.registry.Accessory;
import doggytalents.api.registry.AccessoryInstance;
import doggytalents.client.entity.model.dog.DogModel;
import doggytalents.common.entity.Dog;
import doggytalents.common.entity.accessory.DyeableAccessory.DyeableAccessoryInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/** DTN supplies the animation rig (including Dog Moods); only our own geometry is drawn. */
public final class TrailModel extends DogModel {
    private final Section[][] mesh;
    private final Breed breed;
    private float size=1f;
    private int mode, dye=-1;
    private float time, blink, moving;
    private boolean tame, close;

    public TrailModel(Breed breed) {
        super(DogModel.createBodyLayer().bakeRoot());
        setAccessoryState(AccessoryState.SOME_WILL_FIT);
        this.breed=breed;
        mesh = Section.load(breed);
    }

    // DTN uses this value before setupAnim, both for the mesh and for the ground shadow.
    @Override public boolean hasDefaultScale() { return true; }
    @Override public float getDefaultScale() {
        return LifeSize.factor(breed,doggytalents.api.feature.DogGender.UNISEX);
    }

    @Override public void setupAnim(Dog dog, float walk, float amount, float age, float yaw, float pitch) {
        super.setupAnim(dog,walk,amount,age,yaw,pitch);
        size=LifeSize.factor(breed,dog.getGender())/getDefaultScale();
        mode = switch (dog.getDogPose()) {
            case REST, LYING_2, FAINTED, FAINTED_2, REST_BELLY -> 2;
            case SIT -> 1;
            default -> dog.isInSittingPose()?1:0;
        };
        time=age + (dog.getId() & 127);
        moving=Mth.clamp(amount,0,1);
        blink=mode==2?.075f:Mth.clamp(Math.abs((time%87f)-4f)*.68f,.075f,1f);
        var player=Minecraft.getInstance().player;
        close=player==null || dog.distanceToSqr(player)<144;
        tame=dog.isTame();
        dye=-1;
        for (var a:dog.getAccessories())
            if(a.ofType(DoggyAccessoryTypes.COLLAR) && a instanceof DyeableAccessoryInstance c)
                dye=c.getColorInteger()&0xffffff;
    }

    // The stock accessory/armor meshes are cut for the vanilla DTN wolf. Leave their gameplay intact.
    @Override public boolean acessoryShouldRender(Dog dog, AccessoryInstance a) { return false; }
    @Override public boolean armorShouldRender(Dog dog) { return false; }
    @Override public boolean warnAccessory(Dog dog, Accessory a) { return true; }
    @Override public boolean scaleBabyDog() { return false; }

    private static void pivot(PoseStack s, Section p, float x, float y, float z) {
        s.translate(p.x,p.y,p.z);
        if (z!=0)s.mulPose(Axis.ZP.rotation(z));
        if (y!=0)s.mulPose(Axis.YP.rotation(y));
        if (x!=0)s.mulPose(Axis.XP.rotation(x));
        s.translate(-p.x,-p.y,-p.z);
    }
    private static float delta(float n,float base) {return Mth.clamp(n-base,-2.7f,2.7f)/16f;}

    @Override public void renderToBuffer(PoseStack s, VertexConsumer buf, int light, int overlay, int tint) {
        if(wetShade<1f)tint=FastColor.ARGB32.multiply(tint, FastColor.ARGB32.colorFromFloat(1,wetShade,wetShade,wetShade));
        Section[] q=mesh[mode];
        boolean rest=mode==2, sit=mode==1;
        float breath=Mth.sin(time*.125f)*.005f;
        float drop=mode==0?delta(mane.y,mane.getInitialPose().y):0;
        s.pushPose();
        s.translate(0,1.5f,0);
        s.scale(size,size,size);
        pivotRoot(s);
        s.translate(0,-1.5f,0);
        for(int i=0;i<q.length;i++) {
            if(i==2&&!tame)continue;
            Section p=q[i];
            s.pushPose();
            switch(i) {
                case 0 -> {
                    s.translate(delta(body.x,body.getInitialPose().x),drop*.31f+breath,0);
                    pivot(s,p,drop*.78f,0,Mth.clamp(body.zRot,-.16f,.16f));
                }
                case 1,2 -> s.translate(delta(mane.x,mane.getInitialPose().x),drop+breath,0);
                case 3,4,5,6,7,8 -> {
                    if(!rest){
                        var h=head.getInitialPose();
                        s.translate(delta(head.x,h.x),delta(head.y,h.y)+breath,delta(head.z,h.z));
                        pivot(s,q[3],Mth.clamp(head.xRot,-.86f,.98f),
                            Mth.clamp(head.yRot,-1.48f,1.48f),Mth.clamp(realHead.zRot+head.zRot,-.83f,.83f));
                    }
                    if(i==4)pivot(s,p,rest?-.22f:.04f*Mth.sin(time*.45f),0,0);
                    if(i==5||i==6){
                        s.translate(0,p.y,0); s.scale(1f,blink,1f); s.translate(0,-p.y,0);
                    }
                    if((i==7||i==8)&&!rest){
                        var ear=(i==7?earRight:earLeft).orElse(null);
                        float flick=ear==null?0:ear.zRot-ear.getInitialPose().zRot;
                        float flop=Mth.sin(time*.58f)*(.018f+.105f*moving);
                        pivot(s,p,flop,0,flick+(i==7?-1:1)*flop*.55f);
                    }
                }
                case 9 -> {
                    float wag=rest?.025f*Mth.sin(time*.1f):Mth.clamp(tail.yRot,-1,1)*.67f+.09f*Mth.sin(time*.26f);
                    pivot(s,p,mode!=0?0:Mth.clamp((tail.xRot-1.2f)*.17f,-.11f,.23f),sit?.26f*wag:wag,0);
                }
                default -> {
                    if(!rest && (!sit||i<=11)){
                        ModelPart leg=switch(i){case 10->legFrontRight;case 11->legFrontLeft;case 12->legBackRight;default->legBackLeft;};
                        float angle=leg.xRot-leg.getInitialPose().xRot+(sit?.471239f:0);
                        if (i<=11)s.translate(0,drop*.82f,0);
                        pivot(s,p,Mth.clamp(angle,-1.43f,1.12f),0,Mth.clamp(leg.zRot,-.48f,.48f));
                    }
                }
            }
            p.draw(s,buf,light,overlay,tint,dye,close);
            s.popPose();
        }
        s.popPose();
    }

    private void pivotRoot(PoseStack s) {
        var neutral=root.getInitialPose();
        s.translate((root.x-neutral.x)/16,(root.y-neutral.y)/16,(root.z-neutral.z)/16);
        if(root.yRot!=neutral.yRot)s.mulPose(Axis.YP.rotation(root.yRot-neutral.yRot));
        if(root.xRot!=neutral.xRot)s.mulPose(Axis.XP.rotation(root.xRot-neutral.xRot));
        if(root.zRot!=neutral.zRot)s.mulPose(Axis.ZP.rotation(root.zRot-neutral.zRot));
    }
}
