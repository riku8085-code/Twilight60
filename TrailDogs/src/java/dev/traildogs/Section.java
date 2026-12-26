package dev.traildogs;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.FastColor;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;

/** A rigid joint with pre-baked quads. No per-vertex or per-cube allocations during rendering. */
final class Section {
    final float x,y,z;
    private final int mainFaces;
    private final float[] vertices;
    private final int[] colors, dye;
    private final Vector3f normal = new Vector3f();

    static Section[][] load(String model) {
        String name = "/assets/traildogs/models/" + model + ".mesh";
        var raw = Section.class.getResourceAsStream(name);
        if (raw == null) throw new IllegalStateException(name);
        try (var stream = new DataInputStream(new BufferedInputStream(raw))) {
            if (stream.readInt()!=0x54443132) throw new IOException("Mesh format");
            var out = new Section[3][17];
            for (var pose : out) for (int j=0;j<pose.length;j++) pose[j] = new Section(stream);
            if (stream.read()!=-1) throw new IOException("Trailing mesh data");
            return out;
        } catch (IOException e) {
            throw new IllegalStateException(name,e);
        }
    }

    private Section(DataInputStream in) throws IOException {
        x=in.readFloat(); y=in.readFloat(); z=in.readFloat();
        mainFaces=in.readUnsignedShort();
        int n=mainFaces+in.readUnsignedShort();
        vertices=new float[n*15];
        colors=new int[n]; dye=new int[n];
        for(int i=0;i<n;i++) {
            colors[i]=in.readInt()|0xff000000;
            dye[i]=in.readUnsignedShort();
            for(int k=i*15;k<(i+1)*15;k++) vertices[k]=in.readFloat();
        }
    }

    private static int dyed(int rgb, int shade) {
        int base=shade>>>8, scale=(shade&255)-base;
        return 0xff000000 | ((base+(rgb>>>16&255)*scale/255)<<16)
            | ((base+(rgb>>>8&255)*scale/255)<<8) | (base+(rgb&255)*scale/255);
    }
    void draw(PoseStack stack, VertexConsumer buffer, int light, int overlay, int tint, int collar, boolean close) {
        var pose=stack.last();
        Matrix4f m=pose.pose();
        int count=close?colors.length:mainFaces;
        for(int i=0,k=0;i<count;i++) {
            int c=dye[i]!=0 && collar!=-1 ? dyed(collar,dye[i]) : colors[i];
            if(tint!=-1)c=FastColor.ARGB32.multiply(tint,c);
            pose.transformNormal(vertices[k++],vertices[k++],vertices[k++],normal);
            for(int end=k+12;k<end;) {
                float a=vertices[k++], b=vertices[k++], d=vertices[k++];
                buffer.addVertex(m.m00()*a+m.m10()*b+m.m20()*d+m.m30(),
                    m.m01()*a+m.m11()*b+m.m21()*d+m.m31(),
                    m.m02()*a+m.m12()*b+m.m22()*d+m.m32(),
                    c,.5f,.5f,overlay,light,normal.x,normal.y,normal.z);
            }
        }
    }
}
