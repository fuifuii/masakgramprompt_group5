package edu.utem.ftmk.masakgramprompt.repository;

import edu.utem.ftmk.masakgramprompt.model.GroundTruthReel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface GroundTruthReelRepository extends JpaRepository<GroundTruthReel, Integer> {
    Optional<GroundTruthReel> findByTranscriptTranscriptId(int transcriptId);
}
