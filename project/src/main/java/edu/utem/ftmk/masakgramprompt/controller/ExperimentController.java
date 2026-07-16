package edu.utem.ftmk.masakgramprompt.controller;

import edu.utem.ftmk.masakgramprompt.model.Experiment;
import edu.utem.ftmk.masakgramprompt.repository.ExperimentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ExperimentController {

    @Autowired
    private ExperimentRepository experimentRepository;

    @GetMapping("/experiments")
    public List<Experiment> getAllExperiments() {
        return experimentRepository.findAll();
    }
}