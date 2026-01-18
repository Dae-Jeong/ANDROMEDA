package me.daejeong.andromeda.common.service.user.impl;

import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.user.LoginCommand;
import me.daejeong.andromeda.common.dto.user.LoginInfo;
import me.daejeong.andromeda.common.dto.user.RefreshTokenCommand;
import me.daejeong.andromeda.common.dto.user.TokenInfo;
import me.daejeong.andromeda.common.dto.user.UserInfo;
import me.daejeong.andromeda.common.repository.user.UserRepository;
import me.daejeong.andromeda.common.service.user.AuthService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 인증 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

  private final UserRepository userRepository;

  @Override
  public LoginInfo login(LoginCommand command) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void logout(ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public TokenInfo refresh(RefreshTokenCommand command) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public UserInfo getCurrentUser(ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
