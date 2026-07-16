package edu.utem.ftmk.masakgramprompt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import edu.utem.ftmk.masakgramprompt.model.Reel;

@Repository
public interface ReelRepository extends JpaRepository<Reel, Integer> {
    // Spring Data JPA automatically provides all standard CRUD operations for Reel
}