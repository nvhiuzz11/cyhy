package com.hyll.crypto;

import com.alipay.sdk.m.n.d;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import javax.crypto.Cipher;

/* loaded from: classes2.dex */
public class RSAHelper {
    public static KeyPair generateRSAKeyPair(int i) throws NoSuchAlgorithmException {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(d.a);
            keyPairGenerator.initialize(i);
            return keyPairGenerator.genKeyPair();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void test(String[] strArr) throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(d.a);
        keyPairGenerator.initialize(1024);
        KeyPair keyPairGenerateKeyPair = keyPairGenerator.generateKeyPair();
        RSAPublicKey rSAPublicKey = (RSAPublicKey) keyPairGenerateKeyPair.getPublic();
        RSAPrivateKey rSAPrivateKey = (RSAPrivateKey) keyPairGenerateKeyPair.getPrivate();
        Cipher cipher = Cipher.getInstance(d.a);
        byte[] bytes = "我们都很好！邮件：@sina.com".getBytes();
        cipher.init(1, rSAPublicKey);
        byte[] bArrDoFinal = cipher.doFinal(bytes);
        cipher.init(2, rSAPrivateKey);
        System.out.println(new String(cipher.doFinal(bArrDoFinal)));
    }
}
