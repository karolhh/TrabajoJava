package com.QuizApplication.app.repository;

import com.QuizApplication.app.model.Club;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClubRepository extends JpaRepository<Club, Long> {
    
    // Usando DISTINCT para evitar el error
    @Query("SELECT DISTINCT c FROM Club c LEFT JOIN FETCH c.jugadores LEFT JOIN FETCH c.competiciones")
    List<Club> findAllWithDetails();
}