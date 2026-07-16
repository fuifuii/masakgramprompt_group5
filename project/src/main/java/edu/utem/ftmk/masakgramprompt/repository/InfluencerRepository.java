package edu.utem.ftmk.masakgramprompt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import edu.utem.ftmk.masakgramprompt.model.Influencer;

@Repository
public interface InfluencerRepository extends JpaRepository<Influencer, Integer> {
    // Ready to handle experiment queries for your dashboard
}