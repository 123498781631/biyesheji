package com.bilibili.service;

import com.bilibili.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户服务单元测试
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
public class UserServiceTest {
    
    @Autowired
    private UserService userService;
    
    /**
     * 测试用户注册功能
     */
    @Test
    public void testRegister() {
        User user = new User();
        user.setUsername("testuser" + System.currentTimeMillis());
        user.setPassword("123456");
        user.setEmail("test" + System.currentTimeMillis() + "@example.com");
        
        boolean result = userService.register(user);
        assertTrue(result, "用户注册失败");
        assertNotNull(user.getId(), "用户ID未生成");
    }
    
    /**
     * 测试用户登录功能
     */
    @Test
    public void testLogin() {
        // 首先注册一个测试用户
        String username = "testlogin" + System.currentTimeMillis();
        String password = "123456";
        String email = "testlogin" + System.currentTimeMillis() + "@example.com";
        
        User registerUser = new User();
        registerUser.setUsername(username);
        registerUser.setPassword(password);
        registerUser.setEmail(email);
        userService.register(registerUser);
        
        // 测试登录
        User loginUser = userService.login(username, password);
        assertNotNull(loginUser, "用户登录失败");
        assertEquals(username, loginUser.getUsername(), "用户名不匹配");
        
        // 测试错误密码登录
        User failedLoginUser = userService.login(username, "wrongpassword");
        assertNull(failedLoginUser, "错误密码登录成功，不符合预期");
    }
    
    /**
     * 测试根据用户名获取用户信息
     */
    @Test
    public void testGetByUsername() {
        // 首先注册一个测试用户
        String username = "testgetuser" + System.currentTimeMillis();
        String password = "123456";
        String email = "testgetuser" + System.currentTimeMillis() + "@example.com";
        
        User registerUser = new User();
        registerUser.setUsername(username);
        registerUser.setPassword(password);
        registerUser.setEmail(email);
        userService.register(registerUser);
        
        // 测试根据用户名获取用户
        User user = userService.getByUsername(username);
        assertNotNull(user, "根据用户名获取用户失败");
        assertEquals(username, user.getUsername(), "用户名不匹配");
        
        // 测试获取不存在的用户
        User notExistUser = userService.getByUsername("notexistuser");
        assertNull(notExistUser, "获取不存在的用户成功，不符合预期");
    }
    
    /**
     * 测试根据邮箱获取用户信息
     */
    @Test
    public void testGetByEmail() {
        // 首先注册一个测试用户
        String username = "testgetemail" + System.currentTimeMillis();
        String password = "123456";
        String email = "testgetemail" + System.currentTimeMillis() + "@example.com";
        
        User registerUser = new User();
        registerUser.setUsername(username);
        registerUser.setPassword(password);
        registerUser.setEmail(email);
        userService.register(registerUser);
        
        // 测试根据邮箱获取用户
        User user = userService.getByEmail(email);
        assertNotNull(user, "根据邮箱获取用户失败");
        assertEquals(email, user.getEmail(), "邮箱不匹配");
        
        // 测试获取不存在的邮箱
        User notExistUser = userService.getByEmail("notexist@example.com");
        assertNull(notExistUser, "获取不存在的邮箱成功，不符合预期");
    }
}