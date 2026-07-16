package edu.utem.ftmk.masakgramprompt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import edu.utem.ftmk.masakgramprompt.model.PromptTechnique;

@Repository
public interface PromptTechniqueRepository extends JpaRepository<PromptTechnique, Integer> {
    // Basic CRUD operations are automatically handled by Spring!
}