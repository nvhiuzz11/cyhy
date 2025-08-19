package evan.wang;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.hyll.Activity.MainActivity;
import com.hyll.Utils.UtilsApp;
import com.hyll.cyhy2.R;
import evan.wang.view.ClipViewLayout;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;

/* loaded from: classes2.dex */
public class ClipImageActivity extends Activity implements View.OnClickListener {
    private static final String TAG = "ClipImageActivity";
    private ImageView back;
    private TextView btnCancel;
    private TextView btnOk;
    private ClipViewLayout clipViewLayout1;
    private ClipViewLayout clipViewLayout2;
    private int type;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_clip_image);
        this.type = getIntent().getIntExtra("type", 1);
        initView();
    }

    public void initView() {
        this.clipViewLayout1 = (ClipViewLayout) findViewById(R.id.clipViewLayout1);
        this.clipViewLayout2 = (ClipViewLayout) findViewById(R.id.clipViewLayout2);
        int i = UtilsApp.gsSwap().getInt("clip.width");
        int i2 = UtilsApp.gsSwap().getInt("clip.height");
        if (i > 0 && i2 > 0) {
            this.clipViewLayout2.setRate(i / i2);
        }
        this.btnCancel = (TextView) findViewById(R.id.btn_cancel);
        this.btnOk = (TextView) findViewById(R.id.bt_ok);
        this.btnCancel.setOnClickListener(this);
        this.btnOk.setOnClickListener(this);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        if (this.type == 1) {
            this.clipViewLayout1.setVisibility(0);
            this.clipViewLayout2.setVisibility(8);
            this.clipViewLayout1.setImageSrc(getIntent().getData());
        } else {
            this.clipViewLayout2.setVisibility(0);
            this.clipViewLayout1.setVisibility(8);
            this.clipViewLayout2.setImageSrc(getIntent().getData());
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) throws IOException {
        int id = view.getId();
        if (id == R.id.bt_ok) {
            generateUriAndReturn();
        } else {
            if (id != R.id.btn_cancel) {
                return;
            }
            finish();
        }
    }

    private void generateUriAndReturn() throws IOException {
        Bitmap bitmapClip;
        Bitmap.CompressFormat compressFormat;
        Uri uriFromFile;
        if (this.type == 1) {
            bitmapClip = this.clipViewLayout1.clip();
        } else {
            bitmapClip = this.clipViewLayout2.clip();
        }
        if (bitmapClip == null) {
            Log.e("android", "zoomedCropBitmap == null");
            return;
        }
        if (this.type == 1) {
            compressFormat = Bitmap.CompressFormat.JPEG;
            uriFromFile = Uri.fromFile(new File(getCacheDir(), "cropped_" + System.currentTimeMillis() + ".jpg"));
        } else {
            compressFormat = Bitmap.CompressFormat.PNG;
            uriFromFile = Uri.fromFile(new File(getFilesDir(), "/" + UtilsApp.gsSwap().get("clip.name") + ".png"));
        }
        if (uriFromFile != null) {
            OutputStream outputStreamOpenOutputStream = null;
            try {
                try {
                    try {
                        outputStreamOpenOutputStream = getContentResolver().openOutputStream(uriFromFile);
                        if (outputStreamOpenOutputStream != null) {
                            bitmapClip.compress(compressFormat, 90, outputStreamOpenOutputStream);
                        }
                        if (outputStreamOpenOutputStream != null) {
                            outputStreamOpenOutputStream.close();
                        }
                    } catch (IOException e) {
                        Log.e("android", "Cannot open file: " + uriFromFile, e);
                        if (outputStreamOpenOutputStream != null) {
                            outputStreamOpenOutputStream.close();
                        }
                    }
                } catch (IOException e2) {
                    e2.printStackTrace();
                }
                if (this.type == 2) {
                    MainActivity.setLocalImg();
                }
                Intent intent = new Intent();
                intent.setData(uriFromFile);
                setResult(-1, intent);
                finish();
            } catch (Throwable th) {
                if (0 != 0) {
                    try {
                        outputStreamOpenOutputStream.close();
                    } catch (IOException e3) {
                        e3.printStackTrace();
                    }
                }
                throw th;
            }
        }
    }
}
