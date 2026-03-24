package com.phonereco.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.phonereco.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
}
