package com.itheima.swms_web.util;

import com.itheima.swms_web.entity.Person;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("LoginHelper 登录工具类测试")
class LoginHelperTest {

    @Test
    @DisplayName("登录成功：用户名和密码都正确")
    void loginSuccess() {
        Person mockUser = new Person();
        mockUser.setUsername("testUser");
        mockUser.setPassword("testPass");

        Person result = LoginHelper.login("testUser", "testPass", username -> {
            if ("testUser".equals(username)) {
                return mockUser;
            }
            return null;
        });

        assertNotNull(result);
        assertEquals("testUser", result.getUsername());
        assertEquals("testPass", result.getPassword());
    }

    @Test
    @DisplayName("登录失败：密码错误")
    void loginFailWrongPassword() {
        Person mockUser = new Person();
        mockUser.setUsername("testUser");
        mockUser.setPassword("correctPass");

        Person result = LoginHelper.login("testUser", "wrongPass", username -> mockUser);

        assertNull(result);
    }

    @Test
    @DisplayName("登录失败：用户名不存在")
    void loginFailUserNotFound() {
        Person result = LoginHelper.login("nonExistent", "password", username -> null);

        assertNull(result);
    }

    @Test
    @DisplayName("登录失败：用户对象为null")
    void loginFailNullUser() {
        Person result = LoginHelper.login("testUser", "testPass", username -> null);

        assertNull(result);
    }
}