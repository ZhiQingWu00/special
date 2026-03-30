package com.example.volunteer.service;

import com.example.volunteer.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * UserDetailsService实现类，用于从数据库中加载用户信息
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserService userService;
    private final UserRoleService userRoleService;

    @Autowired
    public UserDetailsServiceImpl(UserService userService, UserRoleService userRoleService) {
        this.userService = userService;
        this.userRoleService = userRoleService;
    }

    /**
     * 根据用户名或openid加载用户信息
     * @param identifier 用户名或openid
     * @return UserDetails对象
     * @throws UsernameNotFoundException 如果用户不存在
     */
    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        // 先尝试通过openid查询用户
        User user = userService.getByOpenid(identifier);
        
        // 如果没有找到，再尝试通过用户名查询用户
        if (user == null) {
            user = userService.getByUsername(identifier);
        }
        
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在：" + identifier);
        }

        // 获取用户角色
        List<String> roleNames = userRoleService.getRolesByUserId(user.getId());
        
        // 转换为GrantedAuthority列表
        List<GrantedAuthority> authorities = new ArrayList<>();
        for (String roleName : roleNames) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + roleName));
        }

        // 创建并返回UserDetails对象
        return new org.springframework.security.core.userdetails.User(
                identifier, // 使用传入的标识符作为用户名
                user.getPassword() != null ? user.getPassword() : "", // 如果有密码则使用密码
                authorities
        );
    }
}