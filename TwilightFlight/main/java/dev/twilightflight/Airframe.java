package dev.twilightflight;

import com.google.gson.JsonObject;

/** Maps the aircraft study to IA local coordinates. Same transform on the server and the renderer. */
public enum Airframe {
    SAVOIA(0,1,1,1,1.28f,1.4f,1.28f,.05f),
    ECONOMY(6.0f, .83f, .88f, .86f, 2.35f, 2.38f, 1.93f, .19f),
    SCARLET(5.75f, .82f, .85f, .86f, 2.39f, .78f, 2.39f, -.81f);

    public final float pitch, width, height, length;
    private final float frontY,frontZ,rearY,rearZ;
    Airframe(float pitch,float width,float height,float length,float frontY,float frontZ,float rearY,float rearZ) {
        this.pitch=pitch;
        this.width=width;
        this.height=height;
        this.length=length;
        this.frontY=frontY;this.frontZ=frontZ;
        this.rearY=rearY;this.rearZ=rearZ;
    }
    public void position(JsonObject seat, boolean rear) {
        // Both studies stand flat on their three wheels. IA's parked attitude is nose up.
        double r=Math.toRadians(pitch);
        double y=height*(rear?rearY:frontY),z=length*(rear?rearZ:frontZ);
        seat.addProperty("x",0);
        seat.addProperty("y",y*Math.cos(r)-z*Math.sin(r));
        seat.addProperty("z",y*Math.sin(r)+z*Math.cos(r));
    }
}
