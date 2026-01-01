package com.example.final_assignment.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 日期工具类
 * 提供日期格式化方法
 */
public class DateUtil {

    // 日期时间格式
    private static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm";

    // 日期格式
    private static final String DATE_FORMAT = "yyyy-MM-dd";

    // 时间格式
    private static final String TIME_FORMAT = "HH:mm";

    /**
     * 获取当前日期时间字符串
     * @return 格式化后的日期时间 (yyyy-MM-dd HH:mm)
     */
    public static String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat(DATETIME_FORMAT, Locale.CHINA);
        return sdf.format(new Date());
    }

    /**
     * 获取当前日期字符串
     * @return 格式化后的日期 (yyyy-MM-dd)
     */
    public static String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.CHINA);
        return sdf.format(new Date());
    }

    /**
     * 获取当前时间字符串
     * @return 格式化后的时间 (HH:mm)
     */
    public static String getCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat(TIME_FORMAT, Locale.CHINA);
        return sdf.format(new Date());
    }

    /**
     * 格式化日期对象为字符串
     * @param date 日期对象
     * @return 格式化后的日期时间
     */
    public static String formatDateTime(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat(DATETIME_FORMAT, Locale.CHINA);
        return sdf.format(date);
    }

    /**
     * 从年月日时分构建日期字符串
     * @param year 年
     * @param month 月 (0-11)
     * @param day 日
     * @param hour 时
     * @param minute 分
     * @return 格式化后的日期时间
     */
    public static String buildDateTime(int year, int month, int day, int hour, int minute) {
        return String.format(Locale.CHINA, "%04d-%02d-%02d %02d:%02d",
                year, month + 1, day, hour, minute);
    }
}