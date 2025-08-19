package evan.wang.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.Xfermode;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import com.hyll.Activity.MainActivity;

/* loaded from: classes2.dex */
public class ClipView extends View {
    float _rate;
    private Paint borderPaint;
    private int clipBorderWidth;
    private int clipHeight;
    private int clipRadiusHeight;
    private int clipRadiusWidth;
    private ClipType clipType;
    private int clipWidth;
    private float mHorizontalPadding;
    private Paint paint;
    private Xfermode xfermode;

    public enum ClipType {
        CIRCLE,
        RECTANGLE
    }

    public void setRate(float f) {
        this._rate = f;
        int i = (int) (this.clipWidth / f);
        this.clipHeight = i;
        if (i > MainActivity._app_height) {
            int i2 = MainActivity._app_height;
            this.clipHeight = i2;
            int i3 = (int) (i2 * f);
            this.clipWidth = i3;
            this.clipRadiusWidth = i3 / 2;
        }
        this.clipRadiusHeight = this.clipHeight / 2;
        Log.e("clipRadiusHeight s2", this.clipRadiusHeight + " " + this.clipRadiusWidth);
        invalidate();
    }

    public ClipView(Context context) {
        this(context, null);
    }

    public ClipView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ClipView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.paint = new Paint();
        this.borderPaint = new Paint();
        this.clipType = ClipType.CIRCLE;
        this._rate = 1.0f;
        this.paint.setAntiAlias(true);
        this.borderPaint.setStyle(Paint.Style.STROKE);
        this.borderPaint.setColor(-1);
        this.borderPaint.setStrokeWidth(this.clipBorderWidth);
        this.borderPaint.setAntiAlias(true);
        this.xfermode = new PorterDuffXfermode(PorterDuff.Mode.DST_OUT);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.saveLayer(0.0f, 0.0f, getWidth(), getHeight(), null, 31);
        canvas.drawColor(Color.parseColor("#a8000000"));
        this.paint.setXfermode(this.xfermode);
        if (this.clipType == ClipType.CIRCLE) {
            canvas.drawCircle(getWidth() / 2, getHeight() / 2, this.clipRadiusWidth, this.paint);
            canvas.drawCircle(getWidth() / 2, getHeight() / 2, this.clipRadiusWidth, this.borderPaint);
        } else if (this.clipType == ClipType.RECTANGLE) {
            Log.e("clipRadiusHeight g", this.clipRadiusHeight + " " + this.clipRadiusWidth);
            if (this.clipRadiusHeight == 0) {
                this.clipRadiusHeight = this.clipRadiusWidth;
            }
            canvas.drawRect(this.mHorizontalPadding, (getHeight() / 2) - this.clipRadiusHeight, getWidth() - this.mHorizontalPadding, (getHeight() / 2) + this.clipRadiusHeight, this.paint);
            canvas.drawRect(this.mHorizontalPadding, (getHeight() / 2) - this.clipRadiusHeight, getWidth() - this.mHorizontalPadding, (getHeight() / 2) + this.clipRadiusHeight, this.borderPaint);
        }
        canvas.restore();
    }

    public Rect getClipRect() {
        Rect rect = new Rect();
        rect.left = (getWidth() / 2) - this.clipRadiusWidth;
        rect.right = (getWidth() / 2) + this.clipRadiusWidth;
        rect.top = (getHeight() / 2) - this.clipRadiusHeight;
        rect.bottom = (getHeight() / 2) + this.clipRadiusHeight;
        return rect;
    }

    public void setClipBorderWidth(int i) {
        this.clipBorderWidth = i;
        this.borderPaint.setStrokeWidth(i);
        invalidate();
    }

    public void setmHorizontalPadding(float f) {
        this.mHorizontalPadding = f;
        int screenWidth = ((int) (getScreenWidth(getContext()) - (f * 2.0f))) / 2;
        this.clipRadiusWidth = screenWidth;
        this.clipRadiusHeight = screenWidth;
        int i = screenWidth * 2;
        this.clipWidth = i;
        this.clipHeight = i;
        Log.e("clipRadiusHeight s", this.clipRadiusHeight + " " + this.clipRadiusWidth);
    }

    public static int getScreenWidth(Context context) {
        WindowManager windowManager = (WindowManager) context.getSystemService("window");
        DisplayMetrics displayMetrics = new DisplayMetrics();
        windowManager.getDefaultDisplay().getMetrics(displayMetrics);
        return displayMetrics.widthPixels;
    }

    public void setClipType(ClipType clipType) {
        this.clipType = clipType;
    }
}
