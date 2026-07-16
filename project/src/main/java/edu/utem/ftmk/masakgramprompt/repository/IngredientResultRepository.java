package edu.utem.ftmk.masakgramprompt.repository;

import edu.utem.ftmk.masakgramprompt.model.IngredientResult;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface IngredientResultRepository extends JpaRepository<IngredientResult, Integer> {

    List<IngredientResult> findByNutritionResultResultId(int resultId);

    @Query("SELECT COUNT(ir) FROM IngredientResult ir WHERE ir.hallucinationFlag = true")
    long countHallucinated();

    @Query("SELECT COUNT(ir) FROM IngredientResult ir WHERE ir.hallucinationFlag = false")
    long countCorrect();

    @Query("SELECT COUNT(ir) FROM IngredientResult ir WHERE ir.hallucinationFlag IS NULL")
    long countUnchecked();
}