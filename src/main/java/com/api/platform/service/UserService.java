package com.api.platform.service;

import com.api.platform.dto.LoginDTO;
import com.api.platform.dto.LoginVO;
import com.api.platform.dto.RegisterDTO;
import com.api.platform.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.servlet.http.HttpServletRequest;

public interface UserService extends IService<User> {

    void register(RegisterDTO registerDTO);

    LoginVO login(LoginDTO loginDTO, HttpServletRequest request);

    User getByUsername(String username);

}
