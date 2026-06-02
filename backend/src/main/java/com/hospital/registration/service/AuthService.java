package com.hospital.registration.service;

import com.hospital.registration.common.ApiException;
import com.hospital.registration.domain.User;
import com.hospital.registration.dto.AuthDtos.AuthRequest;
import com.hospital.registration.dto.AuthDtos.UserResponse;
import com.hospital.registration.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
  private final UserRepository userRepository;

  public AuthService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Transactional
  public UserResponse register(AuthRequest request) {
    // 账号唯一，避免同一邮箱或手机号重复注册。
    if (userRepository.existsByAccount(request.account())) {
      throw new ApiException(HttpStatus.CONFLICT, "账号已存在");
    }
    User user = new User();
    user.setAccount(request.account());
    user.setPassword(request.password());
    return Mapper.toUser(userRepository.save(user));
  }

  public UserResponse login(AuthRequest request) {
    // 示例项目中直接比对明文密码，真实系统应替换为 BCrypt 等加密校验。
    User user =
        userRepository
            .findByAccount(request.account())
            .filter(u -> u.getPassword().equals(request.password()))
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "账号或密码错误"));
    return Mapper.toUser(user);
  }
}
