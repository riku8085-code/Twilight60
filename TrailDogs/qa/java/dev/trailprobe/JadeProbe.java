package dev.trailprobe;

import doggytalents.common.entity.Dog;
import snownee.jade.api.*;
import snownee.jade.api.ui.IElement;

@WailaPlugin
public final class JadeProbe implements IWailaPlugin {
    static int lastId=-1;
    static String title="";
    static String ability="";
    @Override public void registerClient(IWailaClientRegistration registration){
        registration.addAfterRenderCallback((box,rect,graphics,accessor)->{
            if(!(accessor instanceof EntityAccessor a)||!(a.getEntity() instanceof Dog d))return;
            var tooltip=box.getTooltip();
            ability="";
            for (int i=0;i<tooltip.size();i++)for(var el:tooltip.get(i,IElement.Align.LEFT)){
                if ("traildogs:ability".equals(String.valueOf(el.getTag()))) ability=String.valueOf(el.getMessage());
            }
            for(int i=0;i<tooltip.size();i++){
                var row=tooltip.get(i,IElement.Align.LEFT);
                if(!row.stream().anyMatch(t->JadeIds.CORE_OBJECT_NAME.equals(t.getTag())))continue;
                var line=new StringBuilder();
                for(var el:row)line.append(el.getMessage());
                title=line.toString();
                lastId=d.getId();
                break;
            }
        });
    }
}
