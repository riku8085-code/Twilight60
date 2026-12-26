package dev.traildogs.mixin;

import dev.traildogs.Coat;
import doggytalents.client.DogTextureManager;
import doggytalents.client.entity.skin.DogSkin;
import doggytalents.client.screen.DogNewInfoScreen.element.view.StyleView.view.SkinView.SkinView;
import doggytalents.common.entity.Dog;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Filter only this dog's picker. The global atlas must still resolve all 36 saved hashes.
@Mixin(value=SkinView.class,remap=false)
public abstract class SkinViewMixin {
    @Shadow Dog dog;
    @Shadow int activeSkinId;
    @Inject(method="filterValidDogSkin",at=@At("RETURN"),cancellable=true)
    private void traildogs$filter(List<DogSkin> input,CallbackInfoReturnable<List<DogSkin>> cb){
        var old=cb.getReturnValue();
        var current=dog.getClientSkin();
        if(Coat.current(dog)!=null){
            activeSkinId=0;
            cb.setReturnValue(List.of(current));
        }else{
            var visible=old.stream().filter(s->Coat.find(DogTextureManager.INSTANCE.getHash(s))==null).toList();
            if(activeSkinId==old.indexOf(current))activeSkinId=Math.max(0,visible.indexOf(current));
            cb.setReturnValue(visible);
        }
    }
}
