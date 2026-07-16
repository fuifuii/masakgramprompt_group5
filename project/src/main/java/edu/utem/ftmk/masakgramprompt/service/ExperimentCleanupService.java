package edu.utem.ftmk.masakgramprompt.service;

import edu.utem.ftmk.masakgramprompt.model.Experiment;
import edu.utem.ftmk.masakgramprompt.repository.ExperimentRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExperimentCleanupService {

    private final ExperimentRepository experimentRepository;

    public ExperimentCleanupService(ExperimentRepository experimentRepository) {
        this.experimentRepository = experimentRepository;
    }

    @Scheduled(fixedRate = 300_000)
    public void cleanupStaleExperiments() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(30);
        List<Experiment> stale = experimentRepository.findStaleRunning(threshold);
        for (Experiment exp : stale) {
            exp.setStatus("failed");
            exp.setCompletedAt(LocalDateTime.now());
            experimentRepository.save(exp);
            System.out.println("Auto-failed stale experiment " + exp.getExperimentId()
                + " (running since " + exp.getStartedAt() + ")");
        }
    }
}
