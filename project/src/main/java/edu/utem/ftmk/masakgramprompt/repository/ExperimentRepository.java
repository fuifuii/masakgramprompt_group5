package edu.utem.ftmk.masakgramprompt.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import edu.utem.ftmk.masakgramprompt.model.Experiment;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ExperimentRepository extends JpaRepository<Experiment, Integer> {

    @Query("SELECT e.status, COUNT(e) FROM Experiment e GROUP BY e.status")
    List<Object[]> countByStatus();

    @Query("SELECT e FROM Experiment e JOIN FETCH e.llmModel JOIN FETCH e.promptTechnique JOIN FETCH e.transcript t JOIN FETCH t.reel ORDER BY e.experimentId")
    List<Experiment> findAllWithDetails();

    @Query("SELECT e FROM Experiment e JOIN FETCH e.llmModel JOIN FETCH e.promptTechnique JOIN FETCH e.transcript t JOIN FETCH t.reel WHERE e.experimentId = :id")
    java.util.Optional<Experiment> findByIdWithDetails(@Param("id") int id);

    @Query(value = "SELECT e FROM Experiment e JOIN FETCH e.llmModel JOIN FETCH e.promptTechnique JOIN FETCH e.transcript t JOIN FETCH t.reel ORDER BY e.experimentId",
           countQuery = "SELECT COUNT(e) FROM Experiment e")
    Page<Experiment> findAllWithDetailsPaged(Pageable pageable);

    @Query("SELECT e FROM Experiment e WHERE e.status = :status ORDER BY e.experimentId")
    List<Experiment> findByStatus(@Param("status") String status);

    @Query("SELECT e FROM Experiment e WHERE e.status = 'running' AND e.startedAt < :threshold")
    List<Experiment> findStaleRunning(@Param("threshold") LocalDateTime threshold);

    @Query("SELECT COUNT(DISTINCT e.transcript.transcriptId) FROM Experiment e WHERE e.status IN ('completed', 'failed', 'running')")
    long countTranscriptsWithExperiments();

    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Experiment e WHERE e.llmModel.modelId = :modelId AND e.promptTechnique.techniqueId = :techId AND e.transcript.transcriptId = :transcriptId AND e.status = 'completed'")
    boolean existsCompletedExperiment(@Param("modelId") int modelId, @Param("techId") int techId, @Param("transcriptId") int transcriptId);
}