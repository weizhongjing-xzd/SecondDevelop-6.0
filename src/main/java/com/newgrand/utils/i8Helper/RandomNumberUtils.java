package com.newgrand.utils.i8Helper;

import java.util.Random;

/**
 * @author JiaMinquan
 * @version 1.0
 * @description: TODO 随机生成邮箱,手机号
 * @date 2024/4/23 9:30
 */

public class RandomNumberUtils {

    private static final Random RANDOM = new Random();
    private static final String[] OPERATOR_PREFIXES = {"134", "135", "136", "137", "138", "139", "145", "147", "150", "151", "152", "153", "155", "156", "157", "158", "159", "176", "180", "181", "182", "183", "184", "185", "186", "187", "188", "189", "198"}; // 这里仅列出部分常见的前缀，实际情况可能更多
    private static final String[] DOMAINS = {"gmail.com", "yahoo.com", "outlook.com", "163.com", "qq.com"}; // 常见的邮箱域名
    private static final int USERNAME_LENGTH = 8; // 用户名长度，可以根据需要调整
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"; // 用户名可包含的字符集


    /**
     * @Description: TODO 生成随机合法的手机号
     * @Param: []
     * @return: java.lang.String
     * @Author: JiaMinquan
     * @Date: 2024/4/23 9:34
     */
    public static String getRandomTel() {

        if (OPERATOR_PREFIXES.length == 0) {
            throw new IllegalStateException("No operator prefixes provided");
        }

        // 随机选择一个运营商前缀
        String operatorPrefix = OPERATOR_PREFIXES[RANDOM.nextInt(OPERATOR_PREFIXES.length)];

        // 生成中间四位地区码，这里简化处理，使用随机数生成
        StringBuilder areaCode = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            areaCode.append(RANDOM.nextInt(10));
        }

        // 生成最后四位用户号，同样使用随机数生成
        StringBuilder subscriberNumber = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            subscriberNumber.append(RANDOM.nextInt(10));
        }

        // 拼接完整的手机号
        return operatorPrefix + areaCode.toString() + subscriberNumber.toString();
    }

    /**
     * @Description: TODO 生成随机合法的邮箱
     * @Param: []
     * @return: java.lang.String
     * @Author: JiaMinquan
     * @Date: 2024/4/23 9:35
     */
    public static String getRandomEmail() {
        // 生成随机用户名
        StringBuilder username = new StringBuilder();
        for (int i = 0; i < USERNAME_LENGTH; i++) {
            int index = RANDOM.nextInt(ALPHABET.length());
            username.append(ALPHABET.charAt(index));
        }

        // 随机选择一个域名
        String domain = DOMAINS[RANDOM.nextInt(DOMAINS.length)];

        // 拼接完整的邮箱号
        return username.toString() + "@" + domain;
    }

    public static String getRandomNumber(String sing) {
        String number = "";
        try {
            number = "";
            if ("tel".equals(sing)) {
                number = getRandomTel();
            } else if ("email".equals(sing)) {
                number = getRandomEmail();
            }
        } catch (Exception e) {
            System.out.println("程序异常 = " + e.getMessage());
            throw new RuntimeException(e);
        }
        return number;
    }


}
