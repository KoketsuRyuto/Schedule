package com.hubell.schedule.config;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import com.hubell.schedule.entity.MasterUsers;
import com.hubell.schedule.service.MasterUsersService;
import com.hubell.schedule.type.Show;
import com.hubell.schedule.type.Staff;

import lombok.AllArgsConstructor;

/**
 * 独自認証処理
 */
@AllArgsConstructor
@Component
public class CustomAuthProvider implements AuthenticationProvider {
	@Autowired
	MasterUsersService service;

	/**
	 * 認証処理
	 * @param authentication 認証リクエストオブジェクト
	 * @return 資格情報を含む完全に認証されたオブジェクト
	 * @throws AuthenticationException
	 */
	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        Object username = authentication.getPrincipal();
        Object password = authentication.getCredentials();
        System.out.println(LocalDateTime.now() + "  authentication start");
        try {
        	if (username.toString().isEmpty()) {
    			// 社員番号が取得できない
    			throw new UsernameNotFoundException("username not found");
        	}
        	if (password.toString().isEmpty()) {
    			// パスワードが取得できない
    			throw new UsernameNotFoundException("password not found");
        	}
        	MasterUsers userInfo = service.selectByNumber(username.toString());
    		if (userInfo == null) {
    			// 取得できなかった場合
    			throw new UsernameNotFoundException("user not found");
    		}
    		if (userInfo.getShowType().equals(Show.INVALID)) {
    			// 無効なユーザ
				throw new UsernameNotFoundException("invalid user");
    		}
    		if (userInfo.getSaltKey() == null) {
    			// ソルトキーなし
    			if (!userInfo.getPassword().equals(password.toString())) {
    				throw new UsernameNotFoundException("authentication faild");
    			}
    		} else {
    			// ソルトキーあり
    			if (!userInfo.isMatch(password.toString())) {
    				throw new UsernameNotFoundException("authentication faild");
    			}
    		}
            System.out.println(LocalDateTime.now() + "  authentication success");
            // ロールの付与
            Collection<GrantedAuthority> authorityList = new ArrayList<>();
            authorityList.add(new SimpleGrantedAuthority("ROLE_USER"));
            if (userInfo.getStaffType().equals(Staff.ADMIN)) {
            	// 管理者
            	authorityList.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
            }

            return new UsernamePasswordAuthenticationToken(username, password, authorityList);
        } catch (RestClientException e) {
            System.out.println(LocalDateTime.now() + "  authentication faild");
            throw new BadCredentialsException("Username or password are invalid.", e);
        }
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return authentication.isAssignableFrom(UsernamePasswordAuthenticationToken.class);
	}
}