package com.realestate.controller;

import com.realestate.common.Result;
import com.realestate.entity.User;
import com.realestate.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Api(tags = "用户接口")
@RestController
@RequestMapping("/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @ApiOperation("更新用户信息")
    @PutMapping("/profile")
    public Result<String> updateProfile(@RequestAttribute("userId") Long userId, @RequestBody User user) {
        user.setId(userId);
        // 清除敏感信息
        user.setPassword(null);
        user.setUsername(null);
        user.setRole(null);
        
        boolean success = userService.updateUser(user);
        if (success) {
            return Result.success("更新成功");
        }
        return Result.error("更新失败");
    }
    
    @ApiOperation("修改密码")
    @PutMapping("/password")
    public Result<String> updatePassword(@RequestAttribute("userId") Long userId, @RequestBody Map<String, String> passwordData) {
        String oldPassword = passwordData.get("oldPassword");
        String newPassword = passwordData.get("newPassword");
        
        boolean success = userService.updatePassword(userId, oldPassword, newPassword);
        if (success) {
            return Result.success("密码修改成功");
        }
        return Result.error("原密码错误");
    }
    
    @ApiOperation("根据ID获取用户信息")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user != null) {
            user.setPassword(null);
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }
}