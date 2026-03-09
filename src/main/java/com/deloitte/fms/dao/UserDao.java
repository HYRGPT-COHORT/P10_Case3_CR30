package com.deloitte.fms.dao;
import java.util.List;
import java.util.Optional;

import com.deloitte.fms.model.User;

public interface UserDao {
	int save(User user);
	Optional<User> findById(long id);
	Optional<User> findByEmail(String email);
	List<User> findAll();
	int update(User user);
	int deleteById(long id);

}
