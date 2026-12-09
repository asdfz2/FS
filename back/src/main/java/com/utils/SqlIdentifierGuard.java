package com.utils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * SQL 标识符白名单校验。
 *
 * MyBatis 的 ${} 是纯文本替换，绝不能把用户输入直接拼进 SQL。
 * 这里只允许「字母/下划线开头 + 字母数字下划线」的合法标识符，
 * 且表名必须在业务表白名单内，从而彻底杜绝空格、引号、括号、分号等注入字符。
 */
public final class SqlIdentifierGuard {

    private static final Set<String> ALLOWED_TABLES = new HashSet<String>(Arrays.asList(
            "config", "defaultuser", "discussmeishijianshang", "meishijianshang",
            "storeup", "wodehaoyou", "yonghu"
    ));

    private static final Set<String> FORBIDDEN = new HashSet<String>(Arrays.asList(
            "information_schema", "mysql", "performance_schema", "sys",
            "select", "union", "insert", "update", "delete", "drop", "alter",
            "create", "from", "where", "group", "order", "having", "join",
            "and", "or", "not", "null", "case", "when", "then", "else", "end"
    ));

    private SqlIdentifierGuard() {
    }

    public static String requireSafeIdentifier(String value, String label) {
        if (value == null || !value.matches("^[A-Za-z_][A-Za-z0-9_]{0,63}$")) {
            throw new IllegalArgumentException(label + "含非法字符");
        }
        if (FORBIDDEN.contains(value.toLowerCase())) {
            throw new IllegalArgumentException(label + "不是合法的数据库标识符");
        }
        return value;
    }

    public static String requireAllowedTable(String table) {
        String safe = requireSafeIdentifier(table, "表名");
        if (!ALLOWED_TABLES.contains(safe.toLowerCase())) {
            throw new IllegalArgumentException("不允许访问该数据表");
        }
        return safe;
    }
}
