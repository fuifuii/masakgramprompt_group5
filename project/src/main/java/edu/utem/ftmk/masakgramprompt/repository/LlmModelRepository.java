package edu.utem.ftmk.masakgramprompt.repository; // Adjust package name as needed

import edu.utem.ftmk.masakgramprompt.model.LlmModel; // Import the entity you just made
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LlmModelRepository extends JpaRepository<LlmModel, Integer> {
    // Spring Data JPA handles the standard CRUD operations automatically
}