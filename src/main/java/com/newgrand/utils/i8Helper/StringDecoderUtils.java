package com.newgrand.utils.i8Helper;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author JiaMinquan
 * @version 1.0
 * @description: TODO URL解码工具类，安全处理包含非法字符的URL编码字符串
 * @date 2025/8/5 16:43
 */
public class StringDecoderUtils {

    // 匹配合法的URL编码格式：%后面跟两位十六进制数
    private static final Pattern VALID_HEX_PATTERN = Pattern.compile("%[0-9a-fA-F]{2}");

    // 匹配可能导致解码异常的特殊字符
    private static final Pattern DANGEROUS_CHARS_PATTERN = Pattern.compile("[\\x00-\\x1F\\x7F\\u0080-\\u009F<>\"'\\\\]");

    // 默认字符集
    private static final String DEFAULT_CHARSET = "UTF-8";

    /**
     * 私有构造函数，防止实例化工具类
     */
    private StringDecoderUtils() {
        throw new AssertionError("工具类不允许实例化");
    }

    /**
     * 使用默认字符集(UTF-8)安全解码URL字符串
     *
     * @param input 待解码的字符串
     * @return 解码后的字符串，若输入为null则返回null
     */
    public static String decode(String input) {
        return decode(input, DEFAULT_CHARSET);
    }

    /**
     * 安全解码URL字符串
     *
     * @param input   待解码的字符串
     * @param charset 字符集
     * @return 解码后的字符串，若输入为null则返回null
     */
    public static String decode(String input, String charset) {
        // 空字符串直接返回
        if (input == null || input.isEmpty()) {
            return input;
        }

        // 初步清理危险字符
        String preCleaned = removeDangerousCharacters(input);

        try {
            // 尝试正常解码
            return URLDecoder.decode(preCleaned, charset);
        } catch (IllegalArgumentException e) {
            // 解码失败，清理非法URL编码字符后重试
            String cleanedInput = removeIllegalUrlEncodingCharacters(preCleaned);
            try {
                return URLDecoder.decode(cleanedInput, charset);
            } catch (IllegalArgumentException | UnsupportedEncodingException ex) {
                // 仍然失败则返回清理后的字符串
                return cleanedInput;
            }
        } catch (UnsupportedEncodingException e) {
            // 不支持的字符集，使用默认字符集重试
            if (!DEFAULT_CHARSET.equals(charset)) {
                return decode(input, DEFAULT_CHARSET);
            }
            // 仍然失败则返回清理后的字符串
            return preCleaned;
        }
    }

    /**
     * 移除可能导致解码异常的危险字符
     *
     * @param input 输入字符串
     * @return 清理后的字符串
     */
    private static String removeDangerousCharacters(String input) {
        return DANGEROUS_CHARS_PATTERN.matcher(input).replaceAll("");
    }

    /**
     * 移除字符串中的非法URL编码字符
     *
     * @param input 输入字符串
     * @return 清理后的字符串
     */
    private static String removeIllegalUrlEncodingCharacters(String input) {
        StringBuilder sb = new StringBuilder();
        int index = 0;
        int length = input.length();

        while (index < length) {
            char c = input.charAt(index);

            if (c == '%') {
                // 检查是否有足够的字符构成合法的%XX格式
                if (index + 2 < length) {
                    String hexPart = input.substring(index, index + 3);
                    Matcher matcher = VALID_HEX_PATTERN.matcher(hexPart);
                    if (matcher.matches()) {
                        // 合法的编码，保留
                        sb.append(hexPart);
                        index += 3;
                        continue;
                    }
                }
                // 非法的%编码，跳过此%
                index++;
            } else {
                // 非%字符直接添加
                sb.append(c);
                index++;
            }
        }

        return sb.toString();
    }

    /**
     * 测试方法
     */
    public static void main(String[] args) {
        // 测试用例，包含各种特殊字符和非法编码
        String[] testCases = {
                "水泥%",                  // 包含非法%
                "test%20string",          // 合法编码
                "invalid%G1",             // 包含非法十六进制字符
                "混合%E6%B0%B4%E6%9C%A8", // 部分合法部分可能非法
                "another%case",           // 不完整的编码
                "危险字符<>&\"'",         // 包含XML/HTML特殊字符
                "控制字符\u0001\u0002测试",   // 包含控制字符
                "高ASCII\u0080\u009F字符" // 包含高ASCII控制字符
        };

        for (String testCase : testCases) {
            String result = decode(testCase);
            System.out.printf("原始字符串: %-30s 处理结果: %s%n",
                    testCase.replaceAll("[\u0000-\u001F\u007F-\u009F]", "?"),
                    result);
        }
        String result1 = decode("水泥%混合%E6%B0%B4%E6%9C%A8123+");
        System.out.println("result1 = " + result1);
    }

}
