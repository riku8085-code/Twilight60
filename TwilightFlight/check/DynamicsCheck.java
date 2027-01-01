package dev.twilightflight;

import static dev.twilightflight.FlightDynamics.*;
import static java.lang.Math.*;

/** Deterministic regression flights using the actual game integrator. No render or game dependencies. */
public final class DynamicsCheck {
    static void require(boolean test,String why){if(!test)throw new AssertionError(why);}
    static final class Sim{
        final FlightDynamics sim=new FlightDynamics();
        final Type type;
        final Equipment equipment;
        double x,y,z,bank,power,path,maxPitch,lowest=90;
        boolean ground=true,stall,ready;
        int airborne,stalls;
        Step step=new Step(0,0,0,0,0,false,false);
        Sim(Type t,double engine){
            type=t;
            equipment=new Equipment((t==TWIN?.0275:t==SEA?.0335:.0321)*engine,1,1,1,1,1,0,1.03,1);
        }
        double speed(){return hypot(step.vx(),step.vz());}
        void tick(double throttle,double pitch,double turn,double brake) {
            power+=(throttle-power)*.061;
            bank=bank(type,bank,turn,1,ground);
            step=sim.step(type,new Air(step.vx(),step.vy(),step.vz(),step.yaw(),step.pitch(),bank,ground),
                    new Controls(turn,pitch,brake,power,throttle),equipment,0,0);
            x+=step.vx();z+=step.vz();y=max(0,y+step.vy());path+=speed();
            ground=y<=0;
            if(!ground)airborne++;
            if(step.stall()&&!stall)stalls++;
            stall=step.stall();ready=step.ready();
            maxPitch=max(maxPitch,step.pitch());lowest=min(lowest,step.pitch());
            require(Double.isFinite(y+x+z+step.pitch()+step.yaw()+bank)&&speed()<=2,"finite");
        }
    }
    public static void main(String[] args){
        for(Type t:new Type[]{TWIN,SCARLET,SEA}){
            String label=t==TWIN?"economy":t==SEA?"savoia":"scarlet";
            for(double engine:new double[]{.8,1,1.3}){
                Sim s=new Sim(t,engine);
                for(int i=0;i<100;i++)s.tick(0,1,1,0);
                require(s.airborne==0&&s.step.yaw()==0&&s.path==0,"idle");
                for(int i=0;i<200;i++)s.tick(1,0,0,0);
                require(s.airborne==0&&s.ready,"uncommanded lift or insufficient power");
                for(int i=0;i<140;i++)s.tick(0,0,0,1);
                require(s.speed()<.001,"brake");
                s=new Sim(t,engine);
                int takeoff=-1;
                double runway=0,climb=0;
                for(int i=1;i<520;i++){
                    s.tick(1,i<=takeoff+12||takeoff<0?1:0,0,0);
                    if(!s.ground&&takeoff<0){takeoff=i;runway=s.path;}
                    if(i==takeoff+45)climb=s.y;
                }
                System.out.printf("%s %.1fx rotation tick=%d distance=%.2f climb=%.2f cruise=%.1f km/h%n",label,engine,takeoff,runway,climb,s.speed()*72);
                require(takeoff>25&&takeoff<165&&runway>6&&climb>.75&&!s.ground,"takeoff");
                s.y=60;
                double v=s.speed();
                s.tick(1,0,1,0);
                require(s.bank>0&&s.bank<t.bankLimit()*.22,"instant bank");
                for(int i=0;i<31;i++)s.tick(1,0,1,0);
                double turn=s.step.yaw(),bank=s.bank;
                System.out.printf("  turn %.2f height %.2f speed %.4f -> %.4f%n",turn,s.y,v,s.speed());
                require(turn>10&&s.y<60&&s.speed()<v,"banked turn");
                for(int i=0;i<85;i++)s.tick(1,0,0,0);
                require(abs(s.bank)<.1&&s.step.yaw()>turn,"rollout");
                double before=s.path,alt=s.y;
                for(int i=0;i<160;i++)s.tick(0,0,0,1);
                System.out.printf("  bank=%.1f turn=%.1f glide=%.1f drop=%.1f%n",bank,turn,s.path-before,alt-s.y);
                require(s.path-before>40&&s.y<alt-4&&s.y>alt-40&&s.speed()>.2,"glide");
                for(int i=0;i<850&&!s.ground;i++)s.tick(0,0,0,0);
                require(s.ground,"touchdown");
                for(int i=0;i<120;i++)s.tick(0,0,0,1);
                require(s.ground&&s.speed()<.001,"rollout stop");
            }
            Sim s=new Sim(t,1);
            s.ground=false;s.y=200;s.step=new Step(0,0,.68,0,0,false,false);
            for(int i=0;i<65;i++)s.tick(0,0,0,0);
            double glide=s.speed();
            System.out.printf("glide y %.2f horizontal %.3f vertical %.3f%n",s.y,glide,s.step.vy());
            require(s.y<198&&glide>.72,"no glide acceleration");
            for(int i=0;i<21;i++)s.tick(0,-1,0,0);
            double dive=hypot(s.speed(),s.step.vy());
            require(dive>glide+.055,"no dive acceleration");
            for(int i=0;i<66;i++)s.tick(0,i<55?1:0,0,0);
            System.out.printf("%s glide %.1f -> %.1f, dive %.1f, pull up %.1f km/h%n",label,72*.68,72*glide,72*dive,72*hypot(s.speed(),s.step.vy()));
            require(s.step.vy()>0&&hypot(s.speed(),s.step.vy())<dive,"pull up");
            s=new Sim(t,1);
            s.y=110;s.ground=false;s.step=new Step(0,0,.69,0,0,false,false);
            for(int i=0;i<145&&!s.stall;i++)s.tick(.65,1,0,0);
            require(s.stall,"stall trigger");
            double peak=s.y;
            for(int i=0;i<155;i++){
                s.tick(1,i<10?-1:0,0,0);
                if(args.length>0&&i%8==0)System.out.printf("%d pitch=%.1f y=%.1f speed=%.3f vy=%.3f stall=%b%n",i,s.step.pitch(),s.y,s.speed(),s.step.vy(),s.stall);
            }
            System.out.printf("%s stalls=%d recovery loss=%.2f end speed=%.2f%n",label,s.stalls,peak-s.y,s.speed());
            require(!s.stall&&s.stalls==1&&s.lowest<0&&!s.ground&&s.speed()>.6&&peak-s.y<20,"recovery");
            s=new Sim(t,1);
            s.y=120;s.ground=false;s.step=new Step(0,0,.8,0,0,false,false);
            for(int i=0;i<3000&&!s.ground;i++)s.tick(0,0,0,0);
            require(s.ground,"unpowered energy gain");
        }
        System.out.println("PASS fixed-step dynamics");
    }
}
