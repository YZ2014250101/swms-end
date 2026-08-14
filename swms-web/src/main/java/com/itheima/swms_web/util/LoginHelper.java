package com.itheima.swms_web.util;

import com.itheima.swms_web.entity.Person;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class LoginHelper {
    private LoginHelper() {
    }

    /**
     * 校验账号密码（原有方法，保持兼容）
     */
    public static <T extends Person> T login(String username, String password, Function<String, T> findByUsername) {
        T user = findByUsername.apply(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    /**
     * 校验账号密码并签发JWT token
     * @param username       用户名
     * @param password       密码
     * @param findByUsername 按用户名查询的函数
     * @param idExtractor    从用户对象中提取ID的函数（因Person无id字段，由子类提供）
     * @param role           角色（student / teacher / admin）
     * @return 包含 user、token、role 的Map，登录失败返回null
     */
    public static <T extends Person> Map<String, Object> loginWithToken(
            String username,
            String password,
            Function<String, T> findByUsername,
            Function<T, Integer> idExtractor,
            String role) {
        T user = login(username, password, findByUsername);
        if (user == null) {
            return null;
        }
        System.out.println(user);
        
        // 校验通过，签发JWT token
        String token = JwtUtil.generateToken(idExtractor.apply(user), role);
        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("token", token);
        result.put("role", role);
        
        return result;
    }
}