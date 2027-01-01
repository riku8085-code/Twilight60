package dev.twilightflight;

import static java.lang.Math.*;

/**
 * Fixed 20 Hz flight model. Distances in blocks, angles in degrees, velocity per tick.
 * Positive pitch here means nose up relative to the model's parked attitude.
 * Independent of Minecraft so the same integrator can be exercised off-line.
 */
public final class FlightDynamics {
    public record Type(double rotationSpeed,double bankLimit,double bankResponse,
                       double pitchRate,double trimResponse,double drag,double thrust,
                       double tireBrake,double glidePitch) {}
    public static final Type TWIN=new Type(.48,31,.092,.85,.088,.0101,.385,.017,9.3);
    public static final Type SCARLET=new Type(.413,43,.145,1.21,.074,.0094,.391,.021,9.5);
    public static final Type SEA=new Type(.457,39,.124,1.10,.081,.0097,.406,.015,9.0);
    private static final double G=.027;
    public record Controls(double turn,double pull,double brake,double power,double throttle) {}
    public record Equipment(double motor,double lift,double yaw,double pitch,
                            double glide,double braking,double stabilizer,double mass,double friction) {}
    public record Air(double vx,double vy,double vz,double yaw,double pitch,double bank,boolean ground) {}
    public record Step(double vx,double vy,double vz,double yaw,double pitch,boolean ready,boolean stall) {}
    private static double unit(double a){return max(0,min(1,a));}
    private static double smooth(double x){x=unit(x);return x*x*(3-2*x);}
    private static double clamp(double v,double low,double high){return max(low,min(high,v));}
    private static double approach(double from,double to,double maxChange){
        return from+clamp(to-from,-maxChange,maxChange);
    }
    private static double radians(double r){return atan2(sin(r),cos(r));}
    public static double bank(Type type,double previous,double turn,double rollScale,boolean ground){
        double goal=ground?0:clamp(turn,-1,1)*min(52,type.bankLimit*rollScale);
        double next=previous+(goal-previous)*(ground?.23:type.bankResponse);
        return abs(next)<.035?0:next;
    }
    private double elevatorRate;
    private boolean stalled;
    public void reset(){elevatorRate=0;stalled=false;}
    public Step step(Type t,Air a,Controls c,Equipment e,double gustX,double gustZ){
        double horizontal=hypot(a.vx,a.vz);
        double heading=toRadians(a.yaw);
        double forward=a.vz*cos(heading)-a.vx*sin(heading);
        double course=horizontal<1e-6?heading:atan2(-a.vx,a.vz);
        double mass=clamp(e.mass,.72,1.55);
        double vr=t.rotationSpeed*sqrt(mass/clamp(e.lift,.62,1.7));
        double power=unit(c.power);
        double thrust=t.thrust*max(0,e.motor)*pow(power,1.55)/mass;
        double pitchScale=clamp(e.pitch,.35,1.75),yawScale=clamp(e.yaw,.4,1.6);
        double pull=clamp(c.pull,-1,1);
        double dragScale=clamp(e.friction,.6,1.8);
        if(a.ground){
            reset();
            // Rudder/nose-wheel steering needs motion. Steering fades as the ground roll speeds up.
            double steer=unit(abs(forward)/.088)/(1+2.65*horizontal);
            double yaw=a.yaw+c.turn*steer*(t==SEA?1.78:2.28)*yawScale*signum(forward);
            double taxi=power<.18&&c.throttle<.1?max(-pull,0)*.0062*unit(1-horizontal/.138):0;
            double brakes=unit(c.brake)*t.tireBrake*clamp(e.braking,.5,1.75)*unit(1.35-c.throttle*2);
            double resistance=.00155+.0067*horizontal*horizontal*dragScale+brakes;
            // Displacement drag peaks before the step lifts clear. Floats slide sideways more than wheels.
            if(t==SEA)resistance+=.0011+.0029*sin(PI*unit(horizontal/vr));
            double along=approach(forward+taxi+thrust*.94,0,resistance);
            double side=(a.vx*cos(heading)+a.vz*sin(heading))*(t==SEA?.74:.41);
            double dir=toRadians(yaw);
            double x=-sin(dir)*along+cos(dir)*side, z=cos(dir)*along+sin(dir)*side;
            boolean ready=along>=vr;
            double authority=smooth((along/vr-.74)/.35);
            double wanted=authority*max(0,pull)*11;
            double pitch=approach(clamp(a.pitch,-10,16),wanted,t.pitchRate*pitchScale);
            boolean rotate=ready && pitch>3.0 && pull>.05;
            // A small downward component maintains contact for the normal block collision path.
            double y=rotate?max(.022,along*sin(toRadians(pitch))*.88):-.018;
            return new Step(x,y,z,yaw,pitch,ready&&!rotate,false);
        }
        double speed=hypot(horizontal,a.vy);
        double gamma=atan2(a.vy,max(.04,horizontal));
        double slip=radians(course-heading);
        double alignment=max(0,cos(slip));
        double relative=speed*alignment/vr;
        double angle=a.pitch-toDegrees(gamma);
        // Hysteresis avoids switching in and out of a stall every tick. Pitch down to recover.
        if(!stalled && ((angle>16&&a.pitch>4)||(relative<.79&&a.pitch>5)))stalled=true;
        if(stalled&&relative>1.1&&angle<9&&a.pitch<8)stalled=false;
        double authority=.24+.76*smooth((relative-.45)/.91);
        double trim=-t.glidePitch*unit(1-power/.72)/clamp(e.glide,.7,1.55);
        double desired=pull*t.pitchRate*pitchScale*authority;
        // Release eases the pitch toward cruise trim. With no power it trims for a descent.
        double trimRate=t.trimResponse+clamp(e.stabilizer,0,.22);
        desired+=clamp((trim-a.pitch)*trimRate,-1.5,1.5)*(1-abs(pull)*.97);
        if(stalled)desired=clamp((min(-15,toDegrees(gamma)+4)-a.pitch)*.29,-3.2,1.1)+min(pull,0)*.42;
        elevatorRate+=(desired-elevatorRate)*(t==TWIN?.205:.295);
        double pitch=clamp(a.pitch+elevatorRate+gustX*.42,-43,36);
        double aoa=clamp(pitch-toDegrees(gamma),-75,75);
        double q=min(12,relative*relative);
        // Lift is perpendicular to the flight path. Dynamic pressure, incidence and bank all matter.
        double trimLift=min(.78,1/max(.01,q));
        double liftRatio=q*clamp(trimLift+aoa*.043,-.56,1.27);
        double separation=smooth((abs(aoa)-12)/13);
        liftRatio=clamp(liftRatio*(1-.72*separation),-1.65,2.6);
        if(stalled)liftRatio*=.91-.39*separation;
        double lift=G*liftRatio;
        double bank=toRadians(a.bank);
        double turn=toDegrees(atan2(lift*sin(bank),max(.29,horizontal)));
        double yaw=a.yaw+clamp(turn*yawScale,-3.6,3.6)+gustZ*.41;
        // Direction of travel lags the fuselage slightly in a turn. Bleed energy in a skid.
        double newCourse=course+radians(toRadians(yaw)-course)*(t==TWIN?.19:.26);
        double induced=.00082*liftRatio*liftRatio/max(.5,q*.62);
        // Closing the throttle feathers the prop. A clean, shallow glide builds airspeed up
        // to an equilibrium. A steeper descent trades altitude for more speed. Form drag
        // rises again near the limit, so a long dive cannot accelerate indefinitely.
        double feather=smooth((.62-power)/.58);
        double form=t.drag*(1-.72*feather)*speed*speed;
        double overspeed=max(0,speed-1.16);
        double drag=(.00050+form+.027*overspeed*overspeed+induced)*dragScale;
        drag+=.008*separation+.017*(1-alignment)+.0048*sin(bank)*sin(bank);
        if(stalled)drag+=.003;
        // Integrate tangential and normal acceleration separately to avoid gaining energy in turns.
        double along=thrust*cos(toRadians(aoa))-drag-G*sin(gamma);
        // A small centered integration correction accounts for the changing flight path
        // within this tick (notably at the start of a pitch-down or a pull-up).
        double normal=lift*cos(bank)+thrust*sin(toRadians(aoa))-G*cos(gamma);
        double nextPath=clamp(gamma+atan2(normal,max(.17,speed)),toRadians(-72),toRadians(43));
        along-=G*(sin((gamma+nextPath)*.5)-sin(gamma));
        double nextSpeed=clamp(speed+along,0,1.92);
        double h=nextSpeed*cos(nextPath);
        double sink=nextSpeed*sin(nextPath);
        if(speed<.14&&sink> a.vy-G*.78)sink=a.vy-G*.78;
        return new Step(-sin(newCourse)*h+gustX*.006,sink,cos(newCourse)*h+gustZ*.006,yaw,pitch,false,stalled);
    }
}
