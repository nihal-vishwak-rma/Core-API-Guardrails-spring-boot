package com.vansh.assignment.repository;

import com.vansh.assignment.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuthorRepo extends JpaRepository<Author , Long> {


}
