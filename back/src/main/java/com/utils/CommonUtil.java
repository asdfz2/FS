package com.utils;

import java.security.SecureRandom;

public class CommonUtil {

	// java.util.Random 是 48 位 LCG，种子可由时间推导，已签发的 token 足以逆推状态。
	// 鉴权 token 必须使用密码学安全随机源。
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	/**
     * 获取密码学安全随机字符串
     *
     * @param num
     * @return
     */
    public static String getRandomString(Integer num) {
        String base = "abcdefghijklmnopqrstuvwxyz0123456789";
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < num; i++) {
            int number = SECURE_RANDOM.nextInt(base.length());
            sb.append(base.charAt(number));
        }
        return sb.toString();
    }
}
