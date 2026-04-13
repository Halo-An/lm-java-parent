package com.zxf.lm.core.utils;

import cn.hutool.core.text.CharSequenceUtil;
import com.zxf.lm.core.exception.BusinessException;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.Security;
import java.util.Base64;

/**
 * AES操作类
 *
 * @author xjr
 */
public class AesUtils {

    /**
     * 填充类型
     */
    private static final String ALGORITHM = "AES/CBC/PKCS5PADDING";

    /**
     * AES加密密钥
     */
    private static final String AES_ENCRYPT_KEY = "vak6rprLg!RVrWS7CP@ky0F1Peq#XoZ9";

    /**
     * TODO 密钥存储方式
     * 加密密钥
     */
    private static final byte[] KEY = "boSecretPassword".getBytes(StandardCharsets.UTF_8);

    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    /**
     * 加密
     *
     * @param initVector iv值
     * @param data       待加密数据
     * @return 加密结果
     */
    public static String encrypt(String initVector, String data) {
        IvParameterSpec iv = new IvParameterSpec(initVector.getBytes(StandardCharsets.UTF_8));
        SecretKeySpec keySpec = new SecretKeySpec(KEY, "AES");
        Cipher cipher;
        byte[] encrypted;
        try {
            cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, iv);

            encrypted = cipher.doFinal(data.getBytes());
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new BusinessException("AES decrypt failed", e);
        }
    }

    /**
     * 解密
     *
     * @param initVector iv值
     * @param encrypted  待解密数据
     * @return 解密结果
     */
    public static String decrypt(String initVector, String encrypted) {
        IvParameterSpec iv = new IvParameterSpec(initVector.getBytes(StandardCharsets.UTF_8));
        SecretKeySpec keySpec = new SecretKeySpec(KEY, "AES");
        Cipher cipher;
        byte[] original;
        try {
            cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, iv);
            original = cipher.doFinal(Base64.getDecoder().decode(encrypted));
        } catch (Exception e) {
            throw new BusinessException("AES decrypt failed", e);
        }

        return new String(original);
    }
    /**
     * AES加密ECB模式PKCS7Padding填充方式 4.0版本拿过来的
     * @param str 字符串
     * @param key 密钥
     * @return 加密字符串
     * @throws Exception 异常信息
     */
    public static String aes256ECBPkcs7PaddingEncrypt(String str, String key) {
        try {
            if (CharSequenceUtil.isEmpty(key)) {
                key = AES_ENCRYPT_KEY;
            }
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS7Padding");
            byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(keyBytes, "AES"));
            byte[] doFinal = cipher.doFinal(str.getBytes(StandardCharsets.UTF_8));
            return new String(Base64.getEncoder().encode(doFinal));
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return null;
    }

    public static void main(String[] args) {
        String encrypted = encrypt("boSecretPassword", "{\"username\":\"zhang\",\"password\":\"123456\"}");
//        String encrypted = "zA1Nvzku+VAC50RlRN44PvhmOl0rwjiQBL/98JDJAyHddjrvpf3LKdjOYF84sLaK";
        String boSecretPassword = decrypt("boSecretPassword", encrypted);
        System.out.println(boSecretPassword);

    }


}


