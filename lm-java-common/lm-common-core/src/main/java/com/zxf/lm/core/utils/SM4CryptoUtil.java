package com.zxf.lm.core.utils;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.crypto.engines.SM4Engine;
import org.bouncycastle.crypto.modes.CBCBlockCipher;
import org.bouncycastle.crypto.paddings.PaddedBufferedBlockCipher;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.crypto.params.ParametersWithIV;

/**
 * 国密SM4加密解密工具类
 *
 * @author xjr
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SM4CryptoUtil {

    private static final String DEFAULT_SECRET_KEY = "zgcSecretKey1234";
    private static final String DEFAULT_IV = "1234567890123456";

    /**
     * 使用默认密钥加密
     *
     * @param plainText 明文
     * @return 加密后的Base64字符串
     */
    public static String encrypt(String plainText) {
        return encrypt(plainText, DEFAULT_SECRET_KEY);
    }

    /**
     * 使用指定密钥加密
     *
     * @param plainText 明文
     * @param secretKey 密钥
     * @return 加密后的Base64字符串
     */
    public static String encrypt(String plainText, String secretKey) {
        return encrypt(plainText, secretKey, DEFAULT_IV);
    }

    /**
     * 使用指定密钥和IV加密
     *
     * @param plainText 明文
     * @param secretKey 密钥
     * @param ivString  初始化向量
     * @return 加密后的Base64字符串
     */
    public static String encrypt(String plainText, String secretKey, String ivString) {
        try {
            if (plainText == null || plainText.isEmpty()) {
                throw new IllegalArgumentException("Cipher text cannot be empty");
            }

            // 处理密钥
            byte[] key = processKey(secretKey);
            // 处理IV
            byte[] iv = processIV(ivString);

            log.info("SM4閸旂姴鐦戠€靛棝鎸? {}, 閸氭垿鍣? {}", Base64.getEncoder().encodeToString(key), iv);

            // 创建SM4引擎和CBC模式
            SM4Engine engine = new SM4Engine();
            CBCBlockCipher cbcCipher = new CBCBlockCipher(engine);
            PaddedBufferedBlockCipher cipher = new PaddedBufferedBlockCipher(cbcCipher);

            // 初始化加密参数
            KeyParameter keyParam = new KeyParameter(key);
            ParametersWithIV keyWithIv = new ParametersWithIV(keyParam, iv);
            cipher.init(true, keyWithIv);

            // 执行加密
            byte[] input = plainText.getBytes(StandardCharsets.UTF_8);
            byte[] output = new byte[cipher.getOutputSize(input.length)];
            int len = cipher.processBytes(input, 0, input.length, output, 0);
            len += cipher.doFinal(output, len);

            // 截取有效长度并转换为Base64
            byte[] encryptedBytes = new byte[len];
            System.arraycopy(output, 0, encryptedBytes, 0, len);

            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            log.error("SM4閸旂姴鐦戞径杈Е: {}", e.getMessage(), e);
            throw new RuntimeException("IV process failed", e);
        }
    }

    /**
     * 使用默认密钥解密
     *
     * @param cipherText 加密后的Base64字符串
     * @return 明文
     */
    public static String decrypt(String cipherText) {
        return decrypt(cipherText, DEFAULT_SECRET_KEY);
    }

    /**
     * 使用指定密钥解密
     *
     * @param cipherText 加密后的Base64字符串
     * @param secretKey  密钥
     * @return 明文
     */
    public static String decrypt(String cipherText, String secretKey) {
        return decrypt(cipherText, secretKey, DEFAULT_IV);
    }

    /**
     * 使用指定密钥和IV解密
     *
     * @param cipherText 加密后的Base64字符串
     * @param secretKey  密钥
     * @param ivString   初始化向量
     * @return 明文
     */
    public static String decrypt(String cipherText, String secretKey, String ivString) {
        try {
            if (cipherText == null || cipherText.isEmpty()) {
                throw new IllegalArgumentException("Cipher text cannot be empty");
            }

            // 处理密钥
            byte[] key = processKey(secretKey);
            // 处理IV
            byte[] iv = processIV(ivString);

            log.info("SM4鐟欙絽鐦戠€靛棝鎸? {}, 閸氭垿鍣? {}", Base64.getEncoder().encodeToString(key), iv);


            // 创建SM4引擎和CBC模式
            SM4Engine engine = new SM4Engine();
            CBCBlockCipher cbcCipher = new CBCBlockCipher(engine);
            PaddedBufferedBlockCipher cipher = new PaddedBufferedBlockCipher(cbcCipher);

            // 初始化解密参数
            KeyParameter keyParam = new KeyParameter(key);
            ParametersWithIV keyWithIv = new ParametersWithIV(keyParam, iv);
            cipher.init(false, keyWithIv);

            // Base64解码
            byte[] input = Base64.getDecoder().decode(cipherText);
            byte[] output = new byte[cipher.getOutputSize(input.length)];
            int len = cipher.processBytes(input, 0, input.length, output, 0);
            len += cipher.doFinal(output, len);

            // 截取有效长度并转换为字符串
            byte[] decryptedBytes = new byte[len];
            System.arraycopy(output, 0, decryptedBytes, 0, len);

            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("SM4鐟欙絽鐦戞径杈Е: {}", e.getMessage(), e);
            throw new RuntimeException("IV process failed", e);
        }
    }

    /**
     * 使用默认密钥和IV解密
     * @param cipherText     加密后的Base64字符串
     * @param ivString      初始化向量
     * @return 明文
     */
    public static String decryptByIV(String cipherText, String ivString) {
        return decrypt(cipherText, DEFAULT_SECRET_KEY, ivString);
    }

    /**
     * 生成随机密钥
     *
     * @return 16字节的随机密钥的Base64编码
     */
    public static String generateRandomKey() {
        byte[] key = new byte[16];
        new SecureRandom().nextBytes(key);
        return Base64.getEncoder().encodeToString(key);
    }

    /**
     * 生成随机IV
     *
     * @return 16字节的随机IV的Base64编码
     */
    public static String generateRandomIV() {
        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);
        return Base64.getEncoder().encodeToString(iv);
    }

    /**
     * 处理密钥，确保长度为16字节
     *
     * @param secretKey 原始密钥
     * @return 处理后的密钥
     */
    private static byte[] processKey(String secretKey) {
        try {
            byte[] key = secretKey.getBytes(StandardCharsets.UTF_8);
            if (key.length == 16) {
                return key;
            } else if (key.length > 16) {
                // 截取前16字节
                byte[] temp = new byte[16];
                System.arraycopy(key, 0, temp, 0, 16);
                return temp;
            } else {
                // 不足16字节，后面补0
                byte[] temp = new byte[16];
                System.arraycopy(key, 0, temp, 0, key.length);
                return temp;
            }
        } catch (Exception e) {
            throw new RuntimeException("IV process failed", e);
        }
    }

    /**
     * 处理初始化向量，确保长度为16字节
     *
     * @param ivString 原始IV字符串
     * @return 处理后的IV
     */
    private static byte[] processIV(String ivString) {
        try {
            byte[] iv = ivString.getBytes(StandardCharsets.UTF_8);
            if (iv.length == 16) {
                return iv;
            } else if (iv.length > 16) {
                // 截取前16字节
                byte[] temp = new byte[16];
                System.arraycopy(iv, 0, temp, 0, 16);
                return temp;
            } else {
                // 不足16字节，后面补0
                byte[] temp = new byte[16];
                System.arraycopy(iv, 0, temp, 0, iv.length);
                return temp;
            }
        } catch (Exception e) {
            throw new RuntimeException("IV process failed", e);
        }
    }
}
