package com.hyll.Utils;

import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import com.hyll.Activity.MainActivity;
import com.hyll.export.UtilsDialog;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

/* loaded from: classes2.dex */
public class UtilsZip {
    static final int BUFFER_SIZE = 65536;
    static Handler h1 = new Handler(new Handler.Callback() { // from class: com.hyll.Utils.UtilsZip.1
        @Override // android.os.Handler.Callback
        public boolean handleMessage(Message message) {
            MainActivity._mainAct.finish();
            return true;
        }
    });

    protected static int expDefFile(Context context, String str) throws IOException {
        String path = UtilsFile.getPath(str);
        try {
            InputStream inputStreamOpen = context.getResources().getAssets().open("default.zip");
            if (!unZip(inputStreamOpen, path)) {
                UtilsDialog.showAlert("lang.common.alert.unzip", h1);
            }
            inputStreamOpen.close();
            return 0;
        } catch (IOException e) {
            Log.e("lzhAssetsUtil", "default.zip");
            e.printStackTrace();
            return 0;
        }
    }

    protected static int checkFiles(String str, String str2) throws IOException {
        byte[] bArr = new byte[65536];
        try {
            FileInputStream fileInputStream = new FileInputStream(str2);
            int i = fileInputStream.read(bArr, 0, 65536);
            String str3 = "";
            if (i != -1) {
                str3 = "" + new String(bArr, 0, i);
                fileInputStream.read(bArr, 0, 65536);
            }
            if (str3.isEmpty()) {
                return -1;
            }
            String[] strArrSplit = str3.split("\n");
            for (int i2 = 0; i2 < strArrSplit.length; i2++) {
                if (!strArrSplit[i2].isEmpty() && !strArrSplit[i2].equals(FileUtils.FILE_EXTENSION_SEPARATOR) && !strArrSplit[i2].equals("..") && !new File(str + strArrSplit[i2]).exists()) {
                    return -1;
                }
            }
            return 0;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return -1;
        } catch (IOException e2) {
            e2.printStackTrace();
            return -1;
        }
    }

    public static boolean unZip(InputStream inputStream, String str) throws IOException {
        try {
            ZipInputStream zipInputStream = new ZipInputStream(inputStream);
            while (true) {
                ZipEntry nextEntry = zipInputStream.getNextEntry();
                if (nextEntry == null) {
                    return true;
                }
                if (nextEntry.isDirectory()) {
                    File file = new File(str + nextEntry.getName());
                    if (!file.exists()) {
                        file.mkdirs();
                    }
                } else {
                    String name = nextEntry.getName();
                    int iIndexOf = name.indexOf(47);
                    while (iIndexOf > 0) {
                        File file2 = new File(str + name.substring(0, iIndexOf));
                        if (!file2.exists()) {
                            file2.mkdirs();
                        }
                        name = name.substring(iIndexOf);
                        iIndexOf = name.indexOf(47);
                    }
                    try {
                        FileOutputStream fileOutputStream = new FileOutputStream(new String(str + nextEntry.getName()));
                        byte[] bArr = new byte[65536];
                        while (true) {
                            int i = zipInputStream.read(bArr, 0, 65536);
                            if (i == -1) {
                                break;
                            }
                            fileOutputStream.write(bArr, 0, i);
                        }
                        fileOutputStream.close();
                    } catch (Exception unused) {
                        System.out.println("there is a problem");
                    }
                }
                zipInputStream.closeEntry();
            }
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean unZip(File file, String str) throws Throwable {
        ZipFile zipFile;
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (!file.exists()) {
            throw new RuntimeException(file.getPath() + "所指文件不存在");
        }
        ZipFile zipFile2 = null;
        try {
            try {
                zipFile = new ZipFile(file);
            } catch (ZipException unused) {
            } catch (Exception unused2) {
            } catch (Throwable th) {
                th = th;
            }
            try {
                Enumeration<? extends ZipEntry> enumerationEntries = zipFile.entries();
                while (enumerationEntries.hasMoreElements()) {
                    ZipEntry zipEntryNextElement = enumerationEntries.nextElement();
                    System.out.println("解压" + zipEntryNextElement.getName());
                    if (zipEntryNextElement.isDirectory()) {
                        new File(str + "/" + zipEntryNextElement.getName()).mkdirs();
                    } else {
                        File file2 = new File(str + "/" + zipEntryNextElement.getName());
                        if (!file2.getParentFile().exists()) {
                            file2.getParentFile().mkdirs();
                        }
                        file2.createNewFile();
                        InputStream inputStream = zipFile.getInputStream(zipEntryNextElement);
                        FileOutputStream fileOutputStream = new FileOutputStream(file2);
                        byte[] bArr = new byte[65536];
                        while (true) {
                            int i = inputStream.read(bArr);
                            if (i == -1) {
                                break;
                            }
                            fileOutputStream.write(bArr, 0, i);
                        }
                        fileOutputStream.close();
                        inputStream.close();
                    }
                }
                System.out.println("解压完成，耗时：" + (System.currentTimeMillis() - jCurrentTimeMillis) + " ms");
                zipFile.close();
            } catch (ZipException unused3) {
                zipFile2 = zipFile;
                if (zipFile2 == null) {
                    return true;
                }
                zipFile2.close();
                return true;
            } catch (Exception unused4) {
                zipFile2 = zipFile;
                if (zipFile2 != null) {
                    try {
                        zipFile2.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                return false;
            } catch (Throwable th2) {
                th = th2;
                zipFile2 = zipFile;
                if (zipFile2 != null) {
                    try {
                        zipFile2.close();
                    } catch (IOException e2) {
                        e2.printStackTrace();
                    }
                }
                throw th;
            }
            return true;
        } catch (IOException e3) {
            e3.printStackTrace();
            return true;
        }
    }

    public static int unzip(String str, String str2) throws IOException {
        try {
            ZipFile zipFile = new ZipFile(str2);
            Enumeration<? extends ZipEntry> enumerationEntries = zipFile.entries();
            while (enumerationEntries.hasMoreElements()) {
                ZipEntry zipEntryNextElement = enumerationEntries.nextElement();
                InputStream inputStream = zipFile.getInputStream(zipEntryNextElement);
                FileOutputStream fileOutputStream = new FileOutputStream(new File(str + "/" + zipEntryNextElement.getName()));
                byte[] bArr = new byte[8192];
                while (true) {
                    int i = inputStream.read(bArr, 0, 8192);
                    if (i != -1) {
                        fileOutputStream.write(bArr, 0, i);
                    }
                }
            }
        } catch (IOException unused) {
        }
        return 0;
    }
}
