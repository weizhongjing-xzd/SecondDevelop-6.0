package com.newgrand.utils.i8Helper;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.DES;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESedeKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.security.Key;
import java.util.Random;
/**
 * @author JiaMinquan
 * @version 1.0
 * @description: TODO i8参数加密工具
 * @date 2024/10/23 12:01
 */

public class NGEncodeUtil {

    private static final String DESKEY = "d(3D0;Ia";
    private static final char[] numbersAndLetters = "0123456789abcdefghijklmnopqrstuvwxyz0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
    private static final Random randGen = new Random();
    private static long id = 0L;
    private static final String prefix = randomString(5) + "-";

    //public static void main(String[] args) throws Exception {
    //    String message = "25431b2cec1bf8c5a5975d91203b31de7ad6569681c28dab6799397d56b9f36c43d7354eaec70c825a83eca61e6fd6f70655d38aa068e58c270f80af040dd43321ccacb827fead31b6d1468f798e530eb3f2b1785b8cc345e1d9850eaf0ba54f1e69a75b81dbb25fa89154f35d499cd5bda9a995b457326027e45bee65b637f3952136ceedbe3233118139e04232b302771963728adfe12b5ca575fe813e0e38f65e3c2fbe802a751c08715b421dfc3750863b40929f589f6f67648fe8ff81e53be197f0445d55cc023e67439be39daca40cacc9b2995203f9f61f03df5f40d14a28505c82cf0b0e0c3f71872659c0f73c6aa12b5b5762afd7b535027ea438ed5af41b1d81cbf205db6625dbf9a1b6cd83696135c510f0e523a4b94a6a29a979c4da6912e2a2eb0140c781ab41c01d193e445126578cb5dd9e2b1f870955577d7e31906707920ef90a3f1ac80a00dc5ecb3c49f3c368c01f0d197c78262164670d677c33a3de50291de7d9811a0945bf424e06cd75bca49a1f978093259a1f4fe7cf4f46f39bb7e7ee6c3e3062f8f8ac7f72b84e3d8f21b6952136ceedbe3233748b4a3f234665bae60aeef9568e0f8beb934f14bd1e077360250d7fb4d40789e60aeef9568e0f8b7a48a50488c30b0a1e9d1f52565dbf6b47155c9ec3b5badc39f944a7ac0d5d181f8b0dae6884a812f0d4ce7a75e1ecf61295650a8d6e4d3e4815c407ad892a89bdaaaf5803af440703b9ff46c1d85917940229670131108e9c16c711c1f44a279b9359aec82d346e404a1cd492e309e586139b023f5bdf3ddd5ac8b3d6a9e2ffa8e06cc68b38ff5162852b64e7a4626dd9571ec9f81dfd38696e4ec9147e78ccbd51743e9ee8269e15ea8eb92ac8ceaad60d37e2257bff40633b0231e268cb67343b4fa880efd03739f944a7ac0d5d185e47855383c89e5bbe126b4b216ba6d003a47ead77cba3166e4a74fa3f8be5c3f014cb2f15b92c07064b05b39ec1f676c4da6912e2a2eb019d426b674d38e06a3b6ba61eaf7824b6b1a47b72ceae36cb40202591fba14cbb6877dc13a3cabdd41ac7d28a888a51bc9a50703a3aa6467a08136a191c345501ff41511ff25748bde82b473d64e81b6fb6135900d48c0a2e65971231b1bc005e2283aa6af2e9357d4db707b61931123e3ee9089b300d2df761a3e6338b1937341de7f9498aaaae83b9cddd5dc9cd49d2822753cc8a6f0fdb8ed7dea8d742b258e0024ad8fbe73383f0495a79d8b61257199e5385330bdeabade790113579add8ee0332d9130cdd4a1de7d9811a0945bf68c92765da797f09c54e732470590be8";
    //    String decrypt = desDecryptFromHexString(message);
    //    System.out.println(decrypt);
    //    String encrypt = desEncryptToHexString("胡志理");
    //    System.out.println(encrypt);
    //}


    public static String EncodeStringNG(String aPassword, int aLen) {
        StringBuilder sPassword = new StringBuilder();
        if (aPassword == null) {
            return "";
        } else {
            int iLen = aPassword.length();
            if (iLen == 0) {
                return "";
            } else {
                Random rn = new Random();

                char c;
                int i;
                for(i = 0; i < aLen - iLen - 1; ++i) {
                    int j;
                    if (i == 0) {
                        j = rn.nextInt(34) + 1;
                    } else {
                        j = rn.nextInt(44) + 1;
                    }

                    if (j > 35) {
                        if (iLen == 1) {
                            c = aPassword.charAt(0);
                        } else {
                            c = aPassword.charAt(rn.nextInt(iLen - 1));
                        }
                    } else if (j > 25) {
                        c = (char)(48 + j - 26);
                    } else {
                        c = (char)(97 + j - 1);
                    }

                    sPassword.append(c);
                }

                sPassword.append('a');

                for(i = 0; i < iLen; ++i) {
                    int j = aPassword.charAt(i);
                    if (j >= 'A' && j <= 'Z') {
                        sPassword.append('1');
                    } else {
                        sPassword.append('0');
                    }
                }

                int iOff = sPassword.charAt(0) - 40;
                aPassword = aPassword.toLowerCase();
                StringBuffer sb = new StringBuffer(sPassword.toString());

                for(i = 0; i < iLen; ++i) {
                    c = aPassword.charAt(i);
                    sb.deleteCharAt(iOff - 1);
                    sb.insert(iOff - 1, c);
                    iOff += 3;
                }

                sPassword = new StringBuilder(sb.toString());
                return sPassword.toString();
            }
        }
    }

    public static String decodeStringNG(String aPassword, int aLen) {
        if (aPassword == null) {
            aPassword = "";
        }

        if (aPassword.length() != aLen) {
            return aPassword;
        } else {
            int iLen = aPassword.lastIndexOf(97) + 1;
            String sCaption = aPassword.substring(iLen);
            int iOff = aPassword.charAt(0) - 40;
            StringBuilder sPassword = new StringBuilder();

            String s;
            int i;
            for(i = 0; i < aLen - iLen; ++i) {
                s = aPassword.substring(iOff - 1, iOff);
                sPassword.append(s);
                iOff += 3;
            }

            StringBuffer sPasswordBuffer = new StringBuffer(sPassword.toString());

            for(i = 0; i < aLen - iLen; ++i) {
                s = sCaption.substring(i, i + 1);
                if ("1".equals(s)) {
                    s = Character.toString(sPasswordBuffer.charAt(i));
                    sPasswordBuffer.deleteCharAt(i);
                    sPasswordBuffer.insert(i, s.toUpperCase());
                }
            }

            return sPasswordBuffer.toString();
        }
    }

    public static synchronized String nextID() {
        return prefix + id++;
    }

    public static String randomString(int length) {
        if (length < 1) {
            return null;
        } else {
            char[] randBuffer = new char[length];

            for(int i = 0; i < randBuffer.length; ++i) {
                randBuffer[i] = numbersAndLetters[randGen.nextInt(71)];
            }

            return new String(randBuffer);
        }
    }

    /**
    * @Description: TODO 加密
    * @Param: [toEncrypt]
    * @return: java.lang.String
    * @Author: JiaMinquan
    * @Date: 2024/10/25 2:56
    */
    public static String desEncryptToHexString(String toEncrypt) {
        if (StrUtil.isBlank(toEncrypt)) {
            return toEncrypt;
        } else {
            DES des = SecureUtil.des(DESKEY.getBytes());
            String encryptHex = des.encryptHex(toEncrypt);
            return encryptHex;
        }
    }

    /**
    * @Description: TODO 解码
    * @Param: [toDecrypt]
    * @return: java.lang.String
    * @Author: JiaMinquan
    * @Date: 2024/10/25 2:55
    */
    public static String desDecryptFromHexString(String toDecrypt) {
        if (StrUtil.isBlank(toDecrypt)) {
            return toDecrypt;
        } else {
            DES des = SecureUtil.des(DESKEY.getBytes());
            String decryptStr = des.decryptStr(toDecrypt);
            return decryptStr;
        }
    }

    public static byte[] des3EncodeCbc(byte[] key, byte[] keyiv, byte[] data) throws Exception {
        DESedeKeySpec spec = new DESedeKeySpec(key);
        SecretKeyFactory keyfactory = SecretKeyFactory.getInstance("desede");
        Key deskey = keyfactory.generateSecret(spec);
        Cipher cipher = Cipher.getInstance("desede/CBC/PKCS5Padding");
        IvParameterSpec ips = new IvParameterSpec(keyiv);
        cipher.init(1, deskey, ips);
        return cipher.doFinal(data);
    }

    public static byte[] des3DecodeCbc(byte[] key, byte[] keyiv, byte[] data) throws Exception {
        DESedeKeySpec spec = new DESedeKeySpec(key);
        SecretKeyFactory keyfactory = SecretKeyFactory.getInstance("desede");
        Key deskey = keyfactory.generateSecret(spec);
        Cipher cipher = Cipher.getInstance("desede/CBC/PKCS5Padding");
        IvParameterSpec ips = new IvParameterSpec(keyiv);
        cipher.init(2, deskey, ips);
        return cipher.doFinal(data);
    }



}
