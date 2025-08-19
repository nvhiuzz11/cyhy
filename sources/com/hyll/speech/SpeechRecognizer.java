package com.hyll.speech;

import com.hyll.Utils.MyApplication;
import java.util.TreeMap;

/* loaded from: classes2.dex */
public class SpeechRecognizer {
    public static TreeMap<String, speechCreator> _creators = new TreeMap<>();
    private static String mode = "";
    private static ISpeechRecognizer speech;

    public interface speechCreator {
        ISpeechRecognizer newObject();
    }

    public static void register(String str, speechCreator speechcreator) {
        _creators.put(str, speechcreator);
    }

    public static void init() {
        if (_creators.isEmpty()) {
            MyApplication.getInstance().initSpeech(_creators);
        }
        if (speech != null || _creators.isEmpty()) {
            return;
        }
        speech = _creators.firstEntry().getValue().newObject();
        mode = _creators.firstEntry().getKey();
        speech.init();
    }

    public static String getMode() {
        return mode;
    }

    public static void begin() {
        init();
        ISpeechRecognizer iSpeechRecognizer = speech;
        if (iSpeechRecognizer != null) {
            iSpeechRecognizer.begin();
        }
    }

    public static void finish() {
        init();
        ISpeechRecognizer iSpeechRecognizer = speech;
        if (iSpeechRecognizer != null) {
            iSpeechRecognizer.finish();
        }
    }

    public static void cancel() {
        ISpeechRecognizer iSpeechRecognizer = speech;
        if (iSpeechRecognizer != null) {
            iSpeechRecognizer.cancel();
        }
    }

    public static void destory() {
        ISpeechRecognizer iSpeechRecognizer = speech;
        if (iSpeechRecognizer != null) {
            iSpeechRecognizer.destory();
        }
    }
}
