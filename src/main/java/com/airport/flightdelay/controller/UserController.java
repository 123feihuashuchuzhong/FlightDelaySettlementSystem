package com.airport.flightdelay.controller;

import cn.hutool.core.bean.BeanUtil;
import com.airport.flightdelay.annotation.AuthCheck;
import com.airport.flightdelay.common.BaseResponse;
import com.airport.flightdelay.common.DeleteRequest;
import com.airport.flightdelay.common.ResultUtils;
import com.airport.flightdelay.constant.UserConstant;
import com.airport.flightdelay.exception.BusinessException;
import com.airport.flightdelay.exception.ErrorCode;
import com.airport.flightdelay.exception.ThrowUtils;
import com.airport.flightdelay.model.dto.user.*;
import com.airport.flightdelay.model.entity.User;
import com.airport.flightdelay.model.vo.LoginUserVO;
import com.airport.flightdelay.service.UserService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;


@RestController
@RequestMapping("/user")
@Slf4j
// 整个Controller生效
@CrossOrigin(origins = "*", maxAge = 3600)
@Api(tags = "用户管理接口")
public class UserController {

    @Resource
    private UserService userService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    @ApiOperation(value = "用户注册", notes = "根据用户账号和密码注册新用户")
    @ApiImplicitParam(name = "userRegisterRequest", value = "注册请求参数", required = true, paramType = "body", dataType = "UserRegisterRequest")
    @ApiResponse(code = 200, message = "成功", response = Long.class)
    public BaseResponse<Long> userRegister(@RequestBody UserRegisterRequest userRegisterRequest) {
        ThrowUtils.throwIf(userRegisterRequest == null, ErrorCode.PARAMS_ERROR);
        String userAccount = userRegisterRequest.getUserAccount();
        String userPassword = userRegisterRequest.getUserPassword();
        String checkPassword = userRegisterRequest.getCheckPassword();
        long result = userService.userRegister(userAccount, userPassword, checkPassword);
        return ResultUtils.success(result);
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    @ApiOperation(value = "用户登录", notes = "根据用户账号和密码登录，返回登录用户的登录信息")
    @ApiImplicitParam(name = "userLoginRequest", value = "登录请求参数", required = true, paramType = "body", dataType = "UserLoginRequest")
    @ApiResponse(code = 200, message = "成功", response = LoginUserVO.class)
    public BaseResponse<LoginUserVO> userLogin(@RequestBody UserLoginRequest userLoginRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(userLoginRequest == null, ErrorCode.PARAMS_ERROR);
        String userAccount = userLoginRequest.getUserAccount();
        String userPassword = userLoginRequest.getUserPassword();
        LoginUserVO loginUserVO = userService.userLogin(userAccount, userPassword, request);
        return ResultUtils.success(loginUserVO);
    }

    /**
     * 获取当前登录用户
     */
    @GetMapping("/get/login")
    @ApiOperation(value = "获取当前登录用户", notes = "获取当前登录用户的登录信息，仅登录用户可访问")
    @ApiResponse(code = 200, message = "成功", response = LoginUserVO.class)
    public BaseResponse<LoginUserVO> getLoginUser(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(userService.getLoginUserVO(loginUser));
    }


//用户登出
    @PostMapping("/logout")
    @ApiOperation(value = "用户登出", notes = "用户登出，仅登录用户可访问")
    @ApiResponse(code = 200, message = "成功", response = Boolean.class)
    public BaseResponse<Boolean> userLogout(HttpServletRequest request) {
        ThrowUtils.throwIf(request == null, ErrorCode.PARAMS_ERROR);
        boolean result = userService.userLogout(request);
        return ResultUtils.success(result);
    }

    /**
     * 创建用户
     */
    @PostMapping("/add")
    @ApiOperation(value = "创建用户", notes = "根据用户信息创建新用户，仅管理员角色可访问")
    @ApiImplicitParam(name = "userAddRequest", value = "创建用户请求参数", required = true, paramType = "body", dataType = "UserAddRequest")
    @ApiResponse(code = 200, message = "成功", response = Long.class)
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Long> addUser(@RequestBody UserAddRequest userAddRequest) {
        ThrowUtils.throwIf(userAddRequest == null, ErrorCode.PARAMS_ERROR);
        User user = new User();
        BeanUtil.copyProperties(userAddRequest, user);
        // 默认密码
        final String DEFAULT_PASSWORD = "12345678";
        String encryptPassword = userService.getEncryptPassword(DEFAULT_PASSWORD);
        user.setUserPassword(encryptPassword);
        // 插入数据库
        boolean result = userService.save(user);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(user.getUserId());
    }

    /**
     * 根据 id 获取用户（仅管理员）
     */
    @GetMapping("/get")
    @ApiOperation(value = "根据 id 获取用户（仅管理员）", notes = "根据用户ID获取用户信息，仅管理员角色可访问")
    @ApiImplicitParam(name = "id", value = "用户ID", required = true, paramType = "path", dataType = "long")
    @ApiResponse(code = 200, message = "成功", response = User.class)
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<User> getUserById(long id) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        User user = userService.getById(id);
        ThrowUtils.throwIf(user == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(user);
    }

    /**
     * 根据 id 获取包装类
     */
    @GetMapping("/get/vo")
    @ApiOperation(value = "根据 id 获取包装类", notes = "根据用户ID获取用户包装类，仅管理员角色可访问")
    @ApiImplicitParam(name = "id", value = "用户ID", required = true, paramType = "path", dataType = "long")
    @ApiResponse(code = 200, message = "成功", response = UserVO.class)
    public BaseResponse<UserVO> getUserVOById(long id) {
        BaseResponse<User> response = getUserById(id);
        User user = response.getData();
        return ResultUtils.success(userService.getUserVO(user));
    }

    /**
     * 删除用户
     */
    @PostMapping("/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @ApiOperation(value = "删除用户", notes = "根据用户ID删除用户，仅管理员角色可访问")
    @ApiImplicitParam(name = "deleteRequest", value = "删除请求参数", required = true, paramType = "body", dataType = "DeleteRequest")
    @ApiResponse(code = 200, message = "成功", response = Boolean.class)
    public BaseResponse<Boolean> deleteUser(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean b = userService.removeById(deleteRequest.getId());
        return ResultUtils.success(b);
    }

    /**
     * 更新用户
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @ApiOperation(value = "更新用户", notes = "根据用户ID更新用户信息，仅管理员角色可访问")
    @ApiImplicitParam(name = "userUpdateRequest", value = "更新请求参数", required = true, paramType = "body", dataType = "UserUpdateRequest")
    @ApiResponse(code = 200, message = "成功", response = Boolean.class)
    public BaseResponse<Boolean> updateUser(@RequestBody UserUpdateRequest userUpdateRequest) {
        if (userUpdateRequest == null || userUpdateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User user = new User();
        BeanUtils.copyProperties(userUpdateRequest, user);
        boolean result = userService.updateById(user);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

    /**
     * 分页获取用户封装列表（仅管理员）
     *
     * @param userQueryRequest 查询请求参数
     */
    @PostMapping("/list/page/vo")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @ApiOperation(value = "分页获取用户封装列表", notes = "根据查询条件分页获取用户列表，仅管理员角色可访问")
    @ApiImplicitParam(name = "userQueryRequest", value = "查询请求参数", required = true, paramType = "body", dataType = "UserQueryRequest")
    @ApiResponse(code = 200, message = "成功", response = Page.class)
    public BaseResponse<Page<UserVO>> slistUerVOByPage(@RequestBody UserQueryRequest userQueryRequest) {
        // 参数校验：检查userQueryRequest是否为null
        ThrowUtils.throwIf(userQueryRequest == null, ErrorCode.PARAMS_ERROR);
        // 获取分页参数：当前页码和每页大小
        long current = userQueryRequest.getCurrent();
        long pageSize = userQueryRequest.getPageSize();
        // 执行分页查询：根据查询条件获取用户分页数据
        Page<User> userPage = userService.page(new Page<>(current, pageSize),
                userService.getQueryWrapper(userQueryRequest));
        // 构建返回分页对象：设置分页参数和总记录数
        Page<UserVO> userVOPage = new Page<>(current, pageSize, userPage.getTotal());
        // 转换数据：将User列表转换为UserVO列表
        List<UserVO> userVOList = userService.getUserVOList(userPage.getRecords());
        // 设置返回数据：将转换后的列表设置到分页对象中
        userVOPage.setRecords(userVOList);
        // 返回成功结果：包装分页数据为统一响应格式
        return ResultUtils.success(userVOPage);
    }



}
