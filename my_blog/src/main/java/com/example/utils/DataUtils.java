package com.example.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DataUtils {

    public static String getCurrentDataTime(){
        LocalDateTime now = LocalDateTime.now(); //获取当前时间
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"); //定义格式
        return now.format(formatter);
    }
}
