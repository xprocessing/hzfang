package com.realestate.controller;

import com.realestate.common.Result;
import com.realestate.entity.User;
import com.realestate.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Api(tags = "认证接口")
@RestController
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @ApiOperation("用户注册")
    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody @Validated User user) {
        boolean success = userService.register(user);
        if (success) {
            Map<String, Object> data = new HashMap<>();
            data.put("userId", user.getId());
            return Result.success(data);
        }
        return Result.error("注册失败，用户名已存在");
    }
    
    @ApiOperation("用户登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        
        String token = userService.login(username, password);
        if (token != null) {
            User user = userService.getUserByUsername(username);
            
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", user);
            
            return Result.success(data);
        }
        return Result.error("登录失败，用户名或密码错误");
    }
    
    @ApiOperation("获取当前用户信息")
    @GetMapping("/me")
    public Result<User> getCurrentUser(@RequestAttribute("userId") Long userId) {
        User user = userService.getUserById(userId);
        if (user != null) {
            // 清除密码信息
            user.setPassword(null);
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }
}