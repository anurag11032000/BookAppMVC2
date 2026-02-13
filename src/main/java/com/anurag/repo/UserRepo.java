package com.anurag.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.anurag.entity.Book;
import com.anurag.entity.User;

@Repository
public interface UserRepo extends JpaRepository<User, String>{
	
	
}
