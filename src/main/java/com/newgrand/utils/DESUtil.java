package com.newgrand.utils;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class DESUtil {

    private static final String ALGORITHM = "DES";
    private static final String TRANSFORMATION = "DES/ECB/PKCS5Padding";
    private static final String SECRET_KEY = "d(3D0;Ia"; // 8字节DES密钥

    /**
     * 加密（与JavaScript的encryptByDESModeEBC方法匹配）
     */
    public static String encrypt(String message) throws Exception {
        SecretKeySpec keySpec = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), ALGORITHM);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, keySpec);
        byte[] encryptedBytes = cipher.doFinal(message.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(encryptedBytes); // 返回16进制字符串
    }

    /**
     * 解密（与JavaScript的decryptByDESModeEBC方法匹配）
     */
    public static String decrypt(String cipherText) throws Exception {
        SecretKeySpec keySpec = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), ALGORITHM);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, keySpec);
        byte[] decryptedBytes = cipher.doFinal(hexToBytes(cipherText));
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }

    // 16进制字符串转字节数组
    private static byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }

    // 字节数组转16进制字符串
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        // 测试用例
        String original = "{\"table\":{\"key\":\"PhId\"}}";

        // 加密
        String encrypted = encrypt(original);
        System.out.println("加密结果: " + encrypted);

        // 解密
        String decrypted = decrypt(encrypted);
        System.out.println("解密结果: " + decrypted);
        System.out.println("匹配结果: " + original.equals(decrypted));
    }
}