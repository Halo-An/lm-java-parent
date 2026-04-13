package com.zxf.lm.core.utils;

import lombok.extern.slf4j.Slf4j;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;

/**
 * 签名工具类
 *
 * @author dl
 * @since 2024-8-10 17:51:47
 */
@Slf4j
public class SignUtil {

    /**
     * 签名方法
     *
     * @param data 签名数据
     * @param key 密钥
     * @param timestamp 时间戳
     * @return
     * @throws Exception
     */
    public static String sign(String data, String key, long timestamp) throws Exception {

        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update((data + key + timestamp).getBytes());

        return Base64.getEncoder().encodeToString(md.digest());
    }

    /**
     * 校验方法
     *
     * @param data 签名数据
     * @param key 密钥
     * @param signature 签名
     * @param timestamp 时间戳
     * @return 验签是否成功
     * @throws Exception 异常信息
     */
    public static boolean verify(String data, String key, String signature, long timestamp) throws Exception {
        // 时间不能超过1分钟
        long timeDiff = Math.abs(Instant.now().getEpochSecond() - timestamp);
        if (timeDiff > 60) {
            return false;
        }
        String newSignature = sign(data, key, timestamp);
        return newSignature.equals(signature);
    }


    /**
     * 门店运营-验签处理
     *
     * @param orgId 机构ID
     * @param userId 用户ID
     * @param signature 签名
     * @param signKey 签名秘钥
     * @param nonce 随机数
     * @return 验签结果
     */
    public static boolean verifyOpsSign(Long orgId, Long userId, String signature, String signKey, Long nonce) {
        boolean isVerified = false;

        // 验签处理
        String originalMessage = "enterpriseId:" + orgId + ",userId:" + userId;
        try {
            isVerified = SignUtil.verify(originalMessage, signKey, signature, nonce);
            if (isVerified) {
                log.info("SignUtil#verifyOpsSign:闂傘劌绨垫潻鎰儉-缁涙儳鎮曟宀冪槈閹存劕濮涢敍涔穜iginalMessage:{},orgId:{},userId:{},signature:{},signKey:{},nonce:{}",
                        originalMessage, orgId, userId, signature, signKey, nonce);
            } else {
                log.error("SignUtil#verifyOpsSign:闂傘劌绨垫潻鎰儉-缁涙儳鎮曟宀冪槈婢惰精瑙﹂敍涔穜iginalMessage:{},orgId:{},userId:{},signature:{},signKey:{},nonce:{}",
                        originalMessage, orgId, userId, signature, signKey, nonce);
            }
        } catch (Exception e) {
            log.error("SignUtil#verifyOpsSign:闂傘劌绨垫潻鎰儉-缁涙儳鎮曟宀冪槈瀵倸鐖堕敍涔穜iginalMessage:{},orgId:{},userId:{},signature:{},signKey:{},nonce:{}",
                    originalMessage, orgId, userId, signature, signKey, nonce, e);
        }

        return isVerified;
    }

    // 测试方法
    public static void main(String[] args) throws Exception {

        String key = "secretkey-qh-20231129";

        long currentTime = Instant.now().getEpochSecond();
        System.out.println(currentTime);

        String appId = "1";
        String signature = sign(appId, key, currentTime);

        System.out.println(signature);

        // 结果为true
        Thread.sleep(3000);
        // 结果为false
//        Thread.sleep(78000);

        boolean isValid = verify(appId, key, signature, currentTime);

        System.out.println("Signature Valid? " + isValid);

    }

}
