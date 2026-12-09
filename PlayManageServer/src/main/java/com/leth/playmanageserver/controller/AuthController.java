package com.leth.playmanageserver.controller;

import com.leth.playmanageserver.common.Result;
import com.leth.playmanageserver.common.ResultCode;
import com.leth.playmanageserver.dto.LoginRequest;
import com.leth.playmanageserver.entity.SysAdmin;
import com.leth.playmanageserver.entity.SysUser;
import com.leth.playmanageserver.exception.BusinessException;
import com.leth.playmanageserver.mapper.SysAdminMapper;
import com.leth.playmanageserver.mapper.SysUserMapper;
import com.leth.playmanageserver.security.JwtTokenProvider;
import com.leth.playmanageserver.vo.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Tag(name = "认证中心", description = "管理员与C端用户登录/注册接口")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysAdminMapper adminMapper;
    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Operation(summary = "管理员登录")
    @PostMapping("/admin/login")
    public Result<LoginResponse> adminLogin(@Valid @RequestBody LoginRequest req) {
        SysAdmin admin = adminMapper.findByAccount(req.getAccount());
        if (admin == null || !passwordEncoder.matches(req.getPassword(), admin.getPassword())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "管理员账号或密码错误");
        }
        if (admin.getStatus() == 0) {
            throw new BusinessException(ResultCode.FORBIDDEN, "该管理员账号已被禁用");
        }
        adminMapper.updateLastLogin(admin.getId());
        String token = jwtTokenProvider.generateToken(admin.getId(), admin.getAccount(), admin.getRole());
        return Result.success(LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(admin.getId())
                .account(admin.getAccount())
                .nickname(admin.getNickname())
                .role(admin.getRole())
                .build());
    }

    @Operation(summary = "C端用户登录")
    @PostMapping("/user/login")
    public Result<LoginResponse> userLogin(@Valid @RequestBody LoginRequest req) {
        SysUser user = userMapper.findByAccount(req.getAccount());
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "账号或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被封禁");
        }
        String token = jwtTokenProvider.generateToken(user.getId(), user.getAccount(), "USER");
        return Result.success(LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .account(user.getAccount())
                .nickname(user.getNickname())
                .role("USER")
                .build());
    }

    @Operation(summary = "C端用户注册")
    @PostMapping("/user/register")
    public Result<Long> userRegister(@Valid @RequestBody LoginRequest req) {
        if (userMapper.findByAccount(req.getAccount()) != null) {
            throw new BusinessException(ResultCode.CONFLICT, "该账号已被注册");
        }
        SysUser user = new SysUser();
        user.setAccount(req.getAccount());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setNickname(req.getAccount());
        user.setAvatarUrl("");
        user.setStatus(1);
        userMapper.insertUser(user);
        return Result.success(user.getId());
    }
}
