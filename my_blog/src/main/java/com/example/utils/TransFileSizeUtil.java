package com.example.utils;

public class TransFileSizeUtil {

    public static String transFileSize(Long fileSize) {
        if(fileSize == null || fileSize <= 0){
            return "0 B";
        }

        if(fileSize < 1024){
            return fileSize + "B";
        }else if(fileSize < 1024 * 1024){
            return String.format("%.2f KB", fileSize / 1024.0);
        }else if(fileSize < 1024 * 1024 * 1024){
            return String.format("%.2f MB", fileSize / 1024.0 / 1024.0);
        }else{
            return String.format("%.2f GB", fileSize / 1024.0 / 1024 / 1024.0);
        }
    }
}
