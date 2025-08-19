package com.ticketing.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.ticketing.model.User;


@Repository("userRepository")
public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);

    User findById(int id);
    
    @Query(value = "select usr.id, usr.firstName, dept.department_name from ticket_user usr left join ticket_department dept on dept.department_id = usr.department_id  where dept.department_name != 'MIS' and usr.firstName != 'admin'", nativeQuery = true)
	List<Object[]> findUsers();
	
	 @Query(value = "select * from ticket_user where department_id =2 or firstName ='admin'", nativeQuery = true)
		List<User> findMisAndAdminUsers();	
}
