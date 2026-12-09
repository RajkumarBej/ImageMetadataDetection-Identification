package in.su.main.user_service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import in.su.main.entity.UserEntity;
import in.su.main.repo.UserRepo;

@Service
public class ServiceImp implements UserDataServices{
	
	@Autowired
	private UserRepo repo;
	@Autowired
	private BCryptPasswordEncoder encoder;
	
	@Override
	public void createUser(UserEntity entity) {
		entity.setPassword(encoder.encode(entity.getPassword()));
		repo.save(entity);
	}
	
}
