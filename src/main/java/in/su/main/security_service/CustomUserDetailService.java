package in.su.main.security_service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import in.su.main.entity.UserEntity;
import in.su.main.repo.UserRepo;

@Component
public class CustomUserDetailService implements UserDetailsService{
	
	@Autowired
	private UserRepo userRepo;
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
	
		UserEntity entity= userRepo.findByEmail(username);
		if(entity != null)
			return new CustomUserDetails(entity);
		else {
			throw new UsernameNotFoundException("User Not found exception..");
		}
	}

}
