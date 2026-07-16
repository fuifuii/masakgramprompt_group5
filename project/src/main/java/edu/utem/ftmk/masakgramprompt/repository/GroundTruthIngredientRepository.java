package edu.utem.ftmk.masakgramprompt.repository;

import edu.utem.ftmk.masakgramprompt.model.GroundTruthIngredient;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GroundTruthIngredientRepository extends JpaRepository<GroundTruthIngredient, Integer> {

    List<GroundTruthIngredient> findByGroundTruthReelGtReelId(int gtReelId);

    @Query("SELECT gti.groundTruthReel.gtReelId, COUNT(gti) FROM GroundTruthIngredient gti GROUP BY gti.groundTruthReel.gtReelId")
    List<Object[]> countByGtReelId();
}
