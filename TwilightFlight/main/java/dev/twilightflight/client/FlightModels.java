package dev.twilightflight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.twilightflight.Airframe;
import immersive_aircraft.entity.EngineVehicle;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.Objects;
import net.conczin.man_of_many_planes.entity.EconomyPlaneEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Baked quads for the installed aircraft. Dogs and pilots are normal live passengers. */
public final class FlightModels {
    private static final ResourceLocation PAINT=ResourceLocation.fromNamespaceAndPath("twilightflight","textures/entity/airframes.png");
    private static final RenderType SOLID=RenderType.entityCutout(PAINT);
    private static final RenderType GLASS=RenderType.entityTranslucentCull(PAINT);
    private static final Part[] ECONOMY=read("economy"),SCARLET=read("scarlet"),SAVOIA=read("savoia");
    private static final int STRIDE=23;
    private record Part(int type,float x,float y,float z,int[] colors,float[] quads) {}

    private static Part[] read(String model) {
        try (var in=new DataInputStream(new BufferedInputStream(Objects.requireNonNull(
                FlightModels.class.getResourceAsStream(model+".mesh"),model)))) {
            if(in.readInt()!=0x54464131)throw new IOException("Bad airframe header");
            int n=in.readInt();
            if(n<2||n>5)throw new IOException("Bad part count");
            var parts=new Part[n];
            for(int p=0;p<n;p++){
                int type=in.readUnsignedByte();
                float x=in.readFloat(),y=in.readFloat(),z=in.readFloat();
                int count=in.readInt();
                if(type>3||count<=0||count>10000)throw new IOException("Bad part data");
                var colors=new int[count];
                var quads=new float[count*STRIDE];
                for(int i=0,at=0;i<count;i++){
                    colors[i]=in.readInt();
                    for(int j=0;j<STRIDE;j++)quads[at++]=in.readFloat();
                }
                parts[p]=new Part(type,x,y,z,colors,quads);
            }
            if(in.read()!=-1)throw new IOException("Unexpected airframe data");
            return parts;
        } catch(IOException e) { throw new IllegalStateException("Could not load "+model,e); }
    }

    public static void draw(EngineVehicle plane,float partial,PoseStack pose,MultiBufferSource buffers,int light) {
        boolean twin=plane instanceof EconomyPlaneEntity;
        boolean boat=plane instanceof dev.twilightflight.FlyingBoat;
        Airframe body=boat?Airframe.SAVOIA:twin?Airframe.ECONOMY:Airframe.SCARLET;
        int dye=plane.getDyeColor();
        var mc=Minecraft.getInstance();
        boolean cockpit=(twin || boat) && mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity()!=null
            && mc.getCameraEntity()==plane.getPassengerInSeat(0);
        float spin=plane.engineRotation.getSmooth(partial)*36;
        float health=Mth.clamp(plane.getHealth(),0,1);
        pose.pushPose();
        pose.mulPose(Axis.XP.rotationDegrees(body.pitch));
        pose.scale(body.width,body.height,body.length);
        for(Part part:boat?SAVOIA:twin?ECONOMY:SCARLET){
            if(part.type==3&&cockpit)continue;
            if(part.type==1){
                pose.pushPose();
                pose.translate(part.x,part.y,part.z);
                pose.mulPose(Axis.ZP.rotationDegrees(part.x<0?-spin:spin));
                pose.translate(-part.x,-part.y,-part.z);
            }
            int alpha=part.type==2&&cockpit?70:255;
            drawPart(part,pose.last(),buffers.getBuffer(part.type==2?GLASS:SOLID),light,dye,health,alpha);
            if(part.type==1)pose.popPose();
        }
        pose.popPose();
    }
    private static void drawPart(Part part,PoseStack.Pose frame,VertexConsumer out,int light,int dye,float health,int alpha){
        float[] q=part.quads;
        float red=.4f+.6f*health,gb=.6f+.4f*health;
        for(int i=0,k=0;i<part.colors.length;i++){
            int c=part.colors[i],mask=c&255;
            int r=c>>>24,g=(c>>>16)&255,b=(c>>>8)&255;
            if(mask!=0&&dye>=0){
                r=((dye>>>16)&255)*mask/255;
                g=((dye>>>8)&255)*mask/255;
                b=(dye&255)*mask/255;
            }
            int color=(alpha<<24)|((int)(r*red)<<16)|((int)(g*gb)<<8)|(int)(b*gb);
            float nx=q[k++],ny=q[k++],nz=q[k++];
            for(int j=0;j<4;j++,k+=5){
                out.addVertex(frame,q[k],q[k+1],q[k+2]).setColor(color).setUv(q[k+3],q[k+4])
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(frame,nx,ny,nz);
            }
        }
    }
    private FlightModels(){}
}
