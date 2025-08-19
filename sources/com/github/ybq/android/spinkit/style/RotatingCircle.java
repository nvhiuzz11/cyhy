package com.github.ybq.android.spinkit.style;

import android.animation.ValueAnimator;
import com.autonavi.amap.mapcore.AMapEngineUtils;
import com.github.ybq.android.spinkit.animation.SpriteAnimatorBuilder;
import com.github.ybq.android.spinkit.sprite.CircleSprite;

/* loaded from: classes.dex */
public class RotatingCircle extends CircleSprite {
    @Override // com.github.ybq.android.spinkit.sprite.CircleSprite, com.github.ybq.android.spinkit.sprite.Sprite
    public ValueAnimator onCreateAnimation() {
        float[] fArr = {0.0f, 0.5f, 1.0f};
        SpriteAnimatorBuilder spriteAnimatorBuilder = new SpriteAnimatorBuilder(this);
        Integer numValueOf = Integer.valueOf(AMapEngineUtils.MIN_LONGITUDE_DEGREE);
        return spriteAnimatorBuilder.rotateX(fArr, 0, numValueOf, numValueOf).rotateY(fArr, 0, 0, numValueOf).duration(1200L).easeInOut(fArr).build();
    }
}
