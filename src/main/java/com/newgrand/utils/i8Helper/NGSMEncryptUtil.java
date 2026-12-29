package com.newgrand.utils.i8Helper;

import cn.hutool.core.util.HexUtil;
import cn.hutool.crypto.CipherMode;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.SM2;
import cn.hutool.crypto.symmetric.SM4;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;


/**
 * 国密帮助类
 */
@Component
@Slf4j
public class NGSMEncryptUtil {
    /**
     * 私钥
     */
    private static final String privateKeyHex = "f66e7342e648af68d9452ecaf9ae4524394c56cffb381bac4fe8d33110ca4bca";
    /**
     * 公钥
     */
    private static final String publicKeyHex = "0473d7cc14c50426b2c0f6ac9d418303df3226e615c083a2baa7eff81b694a9e45279bd8b118f1e4e00d371c4b5b275fae3b6850264d55cdcdf60821d300d30cd6";

    /**
     * sm4秘钥
     */
    private static final String sm4KeyHex = "a8bb543474acf5f064d22acfb0875350";
    /**
     * 前端会缺失这个前缀，会导致解密失败
     */
    private static final String preFix = "04";

    /**
     * sm2加密
     * @param text 明文
     * @return 加密后字符串
     */
    public static String sm2Encrypt(String text) throws Exception {
        // 1. 创建SM2实例
        SM2 sm2 = new SM2(privateKeyHex, publicKeyHex);
        // 2. 设置加密模式（必须与前端一致）
        sm2.setMode(org.bouncycastle.crypto.engines.SM2Engine.Mode.C1C3C2);
        try {
            byte[] encrypted = sm2.encrypt(text, "UTF-8", KeyType.PublicKey);
            return HexUtil.encodeHexStr(encrypted);
        } catch (Exception e) {
            log.error("国密加密失败: {}", e.getMessage());
            throw new Exception("国密加密失败:" + e.getMessage());
        }
    }

    /**
     * 后端本身加密数据的sm2解密
     * @param decryptInfo 待解密字符串
     * @return 明文
     */
    public static String sm2Decrypt(String decryptInfo) throws Exception {
        try {
            SM2 sm2 = new SM2(privateKeyHex, publicKeyHex);
            sm2.setMode(org.bouncycastle.crypto.engines.SM2Engine.Mode.C1C3C2);
            // 5. 解密（使用私钥）
            byte[] decrypted = sm2.decrypt(decryptInfo, KeyType.PrivateKey);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("国密解密失败: {}", e.getMessage());
            throw new Exception("国密解密失败:" + e.getMessage());
        }
    }

    /**
     * 解密前端传递过来的sm2密文
     * 前端传递过来会缺失04的前缀
     * @param decryptInfo 待解密字符串
     * @return 明文
     */
    public static String sm2FrontDecrypt(String decryptInfo) throws Exception {
        try {
            SM2 sm2 = new SM2(privateKeyHex, publicKeyHex);
            sm2.setMode(org.bouncycastle.crypto.engines.SM2Engine.Mode.C1C3C2);
            // 5. 解密（使用私钥）
            byte[] decrypted = sm2.decrypt(preFix + decryptInfo, KeyType.PrivateKey);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("国密sm2FrontDecrypt解密失败: {}", e.getMessage());
            throw new Exception("国密sm2FrontDecrypt解密失败:" + e.getMessage());
        }
    }

    /**
     * sm4加密处理
     * @param info 明文
     * @return 加密后字符串
     */
    public static String sm4Encrypt(String info) {
        SM4 sm4 = new SM4(HexUtil.decodeHex(sm4KeyHex));
        sm4.setMode(CipherMode.encrypt);
        byte[] decrypt = sm4.encrypt(info);
        return HexUtil.encodeHexStr(decrypt);
    }

    /**
     * sm4解密
     * @param decryptInfo 密文
     * @return 解密后数据
     */
    public static String sm4Decrypt(String decryptInfo) throws Exception {
        try {
            SM4 sm4 = new SM4(HexUtil.decodeHex(sm4KeyHex));
            sm4.setMode(CipherMode.decrypt);
            byte[] decrypt = sm4.decrypt(decryptInfo);
            return new String(decrypt, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("国密sm4Decrypt解密失败: {}", e.getMessage());
            throw new Exception("国密sm4Decrypt解密失败:" + e.getMessage());
        }
    }

    @Deprecated
    public static void main(String[] args) throws Exception {
        //测试
        //NGSMEncryptUtil util = new NGSMEncryptUtil();
        //util.generalKeyPair();
        //String text = "510122198712011913";
        //String text = "{sdfjsdfosdjfsdpofkjsdofjpo2w395u903246utolsd!@#$%^&^*&)_++((*       kgfjlsdJ#)(*@)%$8023985023850235892国家大人05}";
        //String encrypt = util.sm2Encrypt(text);
        //System.out.println(encrypt);
        //String info = util.sm2Decrypt(encrypt);
        //System.out.println(info);

                //<!-- i8保存接口加密解码依赖 -->
                //<dependency>
                //<groupId>org.bouncycastle</groupId>
                //<artifactId>bcprov-jdk15on</artifactId>
                //<version>1.70</version>
                //</dependency>

        //加密
        String s = "510122198712011913";
        System.out.println(sm4Encrypt(s));
        //解码
        String info = sm4Decrypt("3731c5c94332b894cdbcdd114f5ca589");
        System.out.println("info = " + info);
    }
}
