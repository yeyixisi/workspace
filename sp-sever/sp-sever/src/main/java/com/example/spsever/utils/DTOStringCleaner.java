package com.example.spsever.utils;

import java.lang.reflect.Field;

public class DTOStringCleaner {

    /**
     * 清理对象中所有 String 类型字段：
     * - 如果字段为 null，忽略
     * - 如果字段值是空白字符串（如 "   "），置为 null
     * - 否则去掉前后空格（可选）
     *
     * @param dto 需要清理的 DTO 对象
     * @param trimNonEmpty 是否对非空字符串进行 trim（默认建议为 true）
     */
    public static void clean(Object dto, boolean trimNonEmpty) {
        if (dto == null) return;

        Field[] fields = dto.getClass().getDeclaredFields();
        for (Field field : fields) {
            if (field.getType().equals(String.class)) {
                field.setAccessible(true);
                try {
                    String value = (String) field.get(dto);
                    if (value != null) {
                        String trimmed = value.trim();
                        if (trimmed.isEmpty()) {
                            field.set(dto, null);
                        } else if (trimNonEmpty && !trimmed.equals(value)) {
                            field.set(dto, trimmed);
                        }
                    }
                } catch (IllegalAccessException e) {
                    // 可以使用日志记录错误
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 重载：默认开启对非空字符串的 trim
     */
    public static void clean(Object dto) {
        clean(dto, true);
    }
}