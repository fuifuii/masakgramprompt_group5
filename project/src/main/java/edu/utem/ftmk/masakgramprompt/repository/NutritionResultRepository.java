package edu.utem.ftmk.masakgramprompt.repository;

import edu.utem.ftmk.masakgramprompt.model.NutritionResult;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface NutritionResultRepository extends JpaRepository<NutritionResult, Integer> {

    Optional<NutritionResult> findByExperimentExperimentId(int experimentId);

    @Query("SELECT COUNT(nr) FROM NutritionResult nr WHERE nr.jsonValid = true AND nr.experiment.status = 'completed'")
    long countJsonValidCompleted();

    @Query("SELECT COUNT(nr) FROM NutritionResult nr WHERE (nr.jsonValid = false OR nr.jsonValid IS NULL) AND nr.experiment.status = 'completed'")
    long countJsonInvalidCompleted();

    @Query("SELECT nr FROM NutritionResult nr WHERE nr.jsonValid = true AND nr.recipeName IS NULL")
    List<NutritionResult> findValidJsonWithNullData();
}