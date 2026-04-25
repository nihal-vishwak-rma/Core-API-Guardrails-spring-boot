package com.vansh.assignment.repository;

import com.vansh.assignment.entity.Bot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BotRepo  extends JpaRepository<Bot , Long> {
}
