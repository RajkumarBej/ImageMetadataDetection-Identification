package in.su.main.security_service;

import java.util.Arrays;
import java.util.Collection;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import in.su.main.entity.UserEntity;

public class CustomUserDetails implements UserDetails{
	
	private UserEntity entity;
	
	public CustomUserDetails(UserEntity entity) {
		super();
		this.entity = entity;
	}
	
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		SimpleGrantedAuthority authority=new SimpleGrantedAuthority(entity.getRole());
		return Arrays.asList(authority);
	}

	@Override
	public @Nullable String getPassword() {
		return entity.getPassword();
	}

	@Override
	public String getUsername() {
		return entity.getEmail();
	}

}
