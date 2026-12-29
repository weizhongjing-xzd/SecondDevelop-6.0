package com.newgrand.utils;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * @author: jiaxin
 * @date: 2021/9/2 13:41
 */
public class DateUtil {

    private static final DateTimeFormatter API_DATETIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String API_DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /**
     * CGI/交工接口用日期时间：统一为 {@code yyyy-MM-dd HH:mm:ss}（不含 ISO 的 T）。
     * MyBatis {@code Map} 中 datetime 常为 {@link LocalDateTime}，不能直接 {@link String#valueOf(Object)}。
     */
    public static String formatDateTimeForApi(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Date) {
            return new SimpleDateFormat(API_DATETIME_PATTERN).format((Date) value);
        }
        if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value).format(API_DATETIME);
        }
        if (value instanceof LocalDate) {
            return ((LocalDate) value).atStartOfDay().format(API_DATETIME);
        }
        String s = String.valueOf(value).trim();
        if (s.isEmpty()) {
            return "";
        }
        if (s.length() >= 19 && s.charAt(10) == 'T') {
            return s.substring(0, 19).replace('T', ' ');
        }
        return s;
    }

    /**
     * 获取今年
     *
     * @return
     */
    public static int getYear() {
        LocalDateTime nowDateTime = new Date(System.currentTimeMillis())
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        return nowDateTime.getYear();
    }

    /**
     * 计算推迟n年后的日期
     *
     * @param source
     * @param years
     * @return
     */
    public static Date plusYears(Date source, int years) {
        LocalDateTime nowDateTime = source.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        nowDateTime = nowDateTime.plusYears(years);
        return Date.from(nowDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 计算推迟n天后的日期
     *
     * @param source
     * @param days
     * @return
     */
    public static Date plusDays(Date source, int days) {
        LocalDateTime nowDateTime = source.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        nowDateTime = nowDateTime.plusDays(days);
        return Date.from(nowDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 计算两个时间相差天数（后期时间 >= 早期时间）
     *
     * @param before 早期时间
     * @param after  后期时间
     * @return
     */
    public static int differentDays(Date before, Date after) {
        Calendar bCalendar = Calendar.getInstance();
        bCalendar.setTime(before);

        Calendar aCalendar = Calendar.getInstance();
        aCalendar.setTime(after);

        int bDay = bCalendar.get(Calendar.DAY_OF_YEAR);
        int aDay = aCalendar.get(Calendar.DAY_OF_YEAR);
        int bYear = bCalendar.get(Calendar.YEAR);
        int aYear = aCalendar.get(Calendar.YEAR);
        if (bYear != aYear) { //不同年
            int timeDistance = 0;
            for (int i = bYear; i < aYear; i++) {
                if (i % 4 == 0 && i % 100 != 0 || i % 400 == 0) { //闰年
                    timeDistance += 366;
                } else {
                    timeDistance += 365;
                }
            }
            return timeDistance + (aDay - bDay);
        } else {
            return aDay - bDay;
        }
    }

    /**
     * 获取今年有多少天
     *
     * @return
     */
    public static int getDaysOfYear() {
        return new GregorianCalendar().isLeapYear(getYear()) ? 366 : 365;
    }

    public static String dateToString(Date date, String pattern) {
        SimpleDateFormat formatter = new SimpleDateFormat(pattern);
        String dateString = formatter.format(date);
        return dateString;
    }
}
