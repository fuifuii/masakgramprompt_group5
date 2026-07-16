package edu.utem.ftmk.masakgramprompt.controller;

import edu.utem.ftmk.masakgramprompt.model.NutritionResult;
import edu.utem.ftmk.masakgramprompt.repository.NutritionResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api")
public class NutritionController {

    @Autowired
    private NutritionResultRepository nutritionRepository;

    @GetMapping("/nutrition")
    public List<NutritionResult> getAllNutritionData() {
        return nutritionRepository.findAll();
    }
}