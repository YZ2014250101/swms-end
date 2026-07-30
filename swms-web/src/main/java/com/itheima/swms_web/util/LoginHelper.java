package com.itheima.swms_web.util;

import com.itheima.swms_web.entity.Person;
import java.util.function.Function;

public class LoginHelper {
    private LoginHelper() {
    }

    public static <T extends Person> T login(String username, String password, Function<String, T> findByUsername) {
        T user = findByUsername.apply(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }
}