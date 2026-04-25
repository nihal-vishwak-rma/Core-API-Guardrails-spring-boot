package com.vansh.assignment.repository;

import com.vansh.assignment.entity.Like;
import com.vansh.assignment.entity.Post;
import com.vansh.assignment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LikeRepo extends JpaRepository<Like , Long> {

    boolean existsByUserAndPost(User user, Post post);


}
