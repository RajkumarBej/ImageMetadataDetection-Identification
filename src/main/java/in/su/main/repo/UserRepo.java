package in.su.main.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import in.su.main.entity.UserEntity;


@Repository
public interface UserRepo extends JpaRepository<UserEntity, Integer>{
	public UserEntity findByEmail(String email);
}
