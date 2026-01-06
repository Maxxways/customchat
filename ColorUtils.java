package com.yourname.customchat;

public class ColorUtils {

    // Конвертация hex строки в int цвет
    public static int parseColor(String colorStr) {
        if (colorStr.startsWith("#")) {
            colorStr = colorStr.substring(1);
        }

        try {
            if (colorStr.length() == 6) {
                return Integer.parseInt(colorStr, 16);
            } else if (colorStr.length() == 8) {
                // С альфа-каналом
                return (int) Long.parseLong(colorStr, 16);
            }
        } catch (NumberFormatException e) {
            // Если не число, возвращаем белый
        }

        return 0xFFFFFF; // Белый по умолчанию
    }

    // Конвертация десятичного числа в цвет
    public static int parseColor(int decimal) {
        return decimal;
    }

    // Получение компонентов цвета
    public static float getRed(int color) {
        return ((color >> 16) & 0xFF) / 255.0f;
    }

    public static float getGreen(int color) {
        return ((color >> 8) & 0xFF) / 255.0f;
    }

    public static float getBlue(int color) {
        return (color & 0xFF) / 255.0f;
    }

    public static float getAlpha(int color) {
        return ((color >> 24) & 0xFF) / 255.0f;
    }
}