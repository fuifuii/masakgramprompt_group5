package edu.utem.ftmk.masakgramprompt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import edu.utem.ftmk.masakgramprompt.model.Transcript;

@Repository
public interface TranscriptRepository extends JpaRepository<Transcript, Integer> {
}