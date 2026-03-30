package com.example.volunteer.service;

import com.example.volunteer.dto.AuthRequest;
import com.example.volunteer.dto.AuthResponse;
import com.example.volunteer.config.AuthWebProperties;
import com.example.volunteer.mapper.RoleMapper;
import com.example.volunteer.model.Role;
import com.example.volunteer.model.User;
import com.example.volunteer.utils.JwtUtils;
import com.example.volunteer.utils.WechatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 认证服务类，实现登录和微信授权登录逻辑
 */
@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private static final Set<String> WEB_ROLE_CODES = new HashSet<>(Arrays.asList("SUPER_ADMIN", "OPS_ADMIN", "EDITOR", "ADMIN"));

    private final UserService userService;
    private final UserRoleService userRoleService;
    private final WechatUtils wechatUtils;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;
    private final RoleMapper roleMapper;
    private final AuthWebProperties authWebProperties;

    private final Set<String> webInviteCodeSet;
    private final String webDefaultRegisterRole;

    @Autowired
    public AuthService(
            UserService userService,
            UserRoleService userRoleService,
            WechatUtils wechatUtils,
            JwtUtils jwtUtils,
            PasswordEncoder passwordEncoder,
            RoleMapper roleMapper,
            AuthWebProperties authWebProperties
    ) {
        this.userService = userService;
        this.userRoleService = userRoleService;
        this.wechatUtils = wechatUtils;
        this.jwtUtils = jwtUtils;
        this.passwordEncoder = passwordEncoder;
        this.roleMapper = roleMapper;
        this.authWebProperties = authWebProperties;
        this.webInviteCodeSet = parseInviteCodes(authWebProperties.getInviteCodes());
        this.webDefaultRegisterRole = normalizeRoleCode(authWebProperties.getDefaultRegisterRole());

        initWebRoles();
    }

    private Set<String> parseInviteCodes(String raw) {
        Set<String> set = new HashSet<>();
        if (raw == null || raw.trim().isEmpty()) {
            return set;
        }
        Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .forEach(set::add);
        return set;
    }

    private String normalizeRoleCode(String roleCodeOrName) {
        if (roleCodeOrName == null) {
            return "";
        }
        String v = roleCodeOrName.trim();
        if (v.equalsIgnoreCase("管理员") || v.equalsIgnoreCase("Admin")) {
            return "SUPER_ADMIN";
        }
        if (v.equalsIgnoreCase("志愿者") || v.equalsIgnoreCase("Volunteer")) {
            return "VOLUNTEER";
        }
        return v.toUpperCase(Locale.ROOT);
    }

    private boolean isWebRole(String roleCodeOrName) {
        return WEB_ROLE_CODES.contains(normalizeRoleCode(roleCodeOrName));
    }

    private boolean hasWebRole(List<String> roles) {
        if (roles == null || roles.isEmpty()) {
            return false;
        }
        for (String role : roles) {
            if (isWebRole(role)) {
                return true;
            }
        }
        return false;
    }

    private void initWebRoles() {
        ensureRole("SUPER_ADMIN", "超级管理员", "平台最高权限管理员");
        ensureRole("OPS_ADMIN", "运营管理员", "后台运营与用户管理权限");
        ensureRole("EDITOR", "内容编辑", "信息库与场景内容维护权限");
    }

    private Role ensureRole(String code, String name, String desc) {
        Role existing = roleMapper.getByCode(code);
        if (existing != null) {
            return existing;
        }
        Role role = new Role();
        role.setCode(code);
        role.setName(name);
        role.setDescription(desc);
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());
        roleMapper.insert(role);
        return role;
    }

    private User validateUsernamePassword(String username, String password, AuthResponse response) {
        User user = userService.getByUsername(username);
        if (user == null) {
            response.setSuccess(false);
            response.setMessage("用户名不存在");
            return null;
        }

        if (user.getPassword() == null || user.getPassword().isEmpty() || !passwordEncoder.matches(password, user.getPassword())) {
            response.setSuccess(false);
            response.setMessage("密码错误");
            return null;
        }

        return user;
    }

    private AuthResponse buildAuthSuccessResponse(User user, List<String> roles, String subject, String loginChannel) {
        AuthResponse response = new AuthResponse();
        String token = jwtUtils.generateToken(subject, user.getId(), loginChannel);

        AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo();
        userInfo.setId(user.getId());
        userInfo.setOpenid(user.getOpenid());
        userInfo.setName(user.getName());
        userInfo.setAvatar(user.getAvatar());
        userInfo.setGender(user.getGender());
        userInfo.setRoles(roles.toArray(new String[0]));
        userInfo.setLoginChannel(loginChannel);

        response.setSuccess(true);
        response.setToken(token);
        response.setUserInfo(userInfo);

        logger.info("AUTH_LOGIN_SUCCESS userId={} username={} subject={} channel={} roles={}",
            user.getId(), user.getUsername(), subject, loginChannel, roles);

        return response;
    }

    /**
     * 微信小程序登录
     */
    @Transactional
    public AuthResponse wechatLogin(AuthRequest authRequest) {
        AuthResponse response = new AuthResponse();

        try {
            String openid = wechatUtils.getOpenid(authRequest.getCode());
            if (openid == null) {
                response.setSuccess(false);
                response.setMessage("微信授权失败");
                logger.warn("AUTH_LOGIN_FAIL channel=MINIAPP reason=WX_OPENID_EMPTY code={}", authRequest.getCode());
                return response;
            }

            User user = userService.getByOpenid(openid);
            if (user == null) {
                user = new User();
                user.setOpenid(openid);
                user.setCreateTime(LocalDateTime.now());
                user.setUpdateTime(LocalDateTime.now());

                if (authRequest.getUserInfo() != null) {
                    user.setName(authRequest.getUserInfo().getNickName());
                    user.setAvatar(authRequest.getUserInfo().getAvatarUrl());
                    user.setGender(authRequest.getUserInfo().getGender());
                } else {
                    user.setName("微信用户");
                }

                user.setUsername("wx_" + openid.substring(0, Math.min(8, openid.length())));
                user.setPassword("");
                userService.save(user);
                userRoleService.addUserRole(user.getId(), 2L);
            }

            List<String> roles = userRoleService.getRolesByUserId(user.getId());
            return buildAuthSuccessResponse(user, roles, openid, JwtUtils.CHANNEL_MINIAPP);

        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("登录失败：" + e.getMessage());
            logger.error("AUTH_LOGIN_FAIL channel=MINIAPP reason={} ", e.getMessage(), e);
            e.printStackTrace();
            return response;
        }
    }

    /**
     * 用户名密码登录（兼容旧接口）
     */
    public AuthResponse login(String username, String password) {
        AuthResponse response = new AuthResponse();
        try {
            User user = validateUsernamePassword(username, password, response);
            if (user == null) {
                logger.warn("AUTH_LOGIN_FAIL channel=WEB username={} reason={}", username, response.getMessage());
                return response;
            }

            List<String> roles = userRoleService.getRolesByUserId(user.getId());
            String subject = user.getOpenid() != null ? user.getOpenid() : username;
            return buildAuthSuccessResponse(user, roles, subject, JwtUtils.CHANNEL_WEB);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("登录失败：" + e.getMessage());
            logger.error("AUTH_LOGIN_FAIL channel=WEB username={} reason={}", username, e.getMessage(), e);
            e.printStackTrace();
            return response;
        }
    }

    /**
     * Web后台登录（仅允许后台角色）
     */
    public AuthResponse webLogin(String username, String password) {
        AuthResponse response = new AuthResponse();
        try {
            User user = validateUsernamePassword(username, password, response);
            if (user == null) {
                logger.warn("AUTH_LOGIN_FAIL channel=WEB username={} reason={}", username, response.getMessage());
                return response;
            }

            List<String> roles = userRoleService.getRolesByUserId(user.getId());
            if (!hasWebRole(roles)) {
                response.setSuccess(false);
                response.setMessage("当前账号仅可用于小程序，请联系管理员开通后台权限");
                logger.warn("AUTH_LOGIN_BLOCKED channel=WEB username={} roles={} reason=NOT_ADMIN_ROLE", username, roles);
                return response;
            }

            String subject = user.getOpenid() != null ? user.getOpenid() : username;
            return buildAuthSuccessResponse(user, roles, subject, JwtUtils.CHANNEL_WEB);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("登录失败：" + e.getMessage());
            logger.error("AUTH_LOGIN_FAIL channel=WEB username={} reason={}", username, e.getMessage(), e);
            e.printStackTrace();
            return response;
        }
    }

    /**
     * 邀请码注册Web后台账号
     */
    @Transactional
    public AuthResponse webRegisterWithInvite(String username, String password, String inviteCode) {
        AuthResponse response = new AuthResponse();
        try {
            if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
                response.setSuccess(false);
                response.setMessage("用户名和密码不能为空");
                return response;
            }

            if (inviteCode == null || !webInviteCodeSet.contains(inviteCode.trim())) {
                response.setSuccess(false);
                response.setMessage("邀请码无效");
                logger.warn("AUTH_REGISTER_BLOCKED channel=WEB username={} reason=INVALID_INVITE", username);
                return response;
            }

            if (userService.getByUsername(username) != null) {
                response.setSuccess(false);
                response.setMessage("用户名已存在");
                return response;
            }

            User user = new User();
            user.setUsername(username.trim());
            user.setName(username.trim());
            user.setPassword(password);
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            userService.save(user);

            Role defaultRole = ensureRole(webDefaultRegisterRole, "内容编辑", "信息库与场景内容维护权限");
            userRoleService.addUserRole(user.getId(), defaultRole.getId());

            logger.info("AUTH_REGISTER_SUCCESS channel=WEB userId={} username={} defaultRole={}",
                    user.getId(), user.getUsername(), defaultRole.getCode());

            List<String> roles = userRoleService.getRolesByUserId(user.getId());
            return buildAuthSuccessResponse(user, roles, user.getUsername(), JwtUtils.CHANNEL_WEB);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("注册失败：" + e.getMessage());
            logger.error("AUTH_REGISTER_FAIL channel=WEB username={} reason={}", username, e.getMessage(), e);
            e.printStackTrace();
            return response;
        }
    }

    /**
     * 用户注册（保留，兼容小程序/旧逻辑）
     */
    @Transactional
    public AuthResponse register(String username, String password) {
        AuthResponse response = new AuthResponse();

        try {
            if (userService.getByUsername(username) != null) {
                response.setSuccess(false);
                response.setMessage("用户名已存在");
                return response;
            }

            User user = new User();
            user.setUsername(username);
            user.setName(username);
            user.setPassword(password);
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            userService.save(user);

            userRoleService.addUserRole(user.getId(), 2L);

            String token = jwtUtils.generateToken(username, user.getId(), JwtUtils.CHANNEL_MINIAPP);

            AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo();
            userInfo.setId(user.getId());
            userInfo.setOpenid(user.getOpenid());
            userInfo.setName(user.getName());
            userInfo.setAvatar(user.getAvatar());
            userInfo.setGender(user.getGender());
            userInfo.setRoles(new String[] {"volunteer"});
            userInfo.setLoginChannel(JwtUtils.CHANNEL_MINIAPP);

            response.setSuccess(true);
            response.setToken(token);
            response.setUserInfo(userInfo);

        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("注册失败：" + e.getMessage());
            e.printStackTrace();
        }

        return response;
    }
}
