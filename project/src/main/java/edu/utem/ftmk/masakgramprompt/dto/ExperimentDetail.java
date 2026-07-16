package edu.utem.ftmk.masakgramprompt.dto;

import edu.utem.ftmk.masakgramprompt.model.Experiment;
import edu.utem.ftmk.masakgramprompt.model.GroundTruthIngredient;
import edu.utem.ftmk.masakgramprompt.model.GroundTruthReel;
import edu.utem.ftmk.masakgramprompt.model.IngredientResult;
import edu.utem.ftmk.masakgramprompt.model.NutritionResult;
import java.util.List;

public class ExperimentDetail {

    private Experiment experiment;
    private NutritionResult nutritionResult;
    private List<IngredientResult> ingredients;
    private GroundTruthReel groundTruthReel;
    private List<GroundTruthIngredient> groundTruthIngredients;

    public ExperimentDetail() {}

    public Experiment getExperiment() { return experiment; }
    public void setExperiment(Experiment experiment) { this.experiment = experiment; }

    public NutritionResult getNutritionResult() { return nutritionResult; }
    public void setNutritionResult(NutritionResult nutritionResult) { this.nutritionResult = nutritionResult; }

    public List<IngredientResult> getIngredients() { return ingredients; }
    public void setIngredients(List<IngredientResult> ingredients) { this.ingredients = ingredients; }

    public GroundTruthReel getGroundTruthReel() { return groundTruthReel; }
    public void setGroundTruthReel(GroundTruthReel groundTruthReel) { this.groundTruthReel = groundTruthReel; }

    public List<GroundTruthIngredient> getGroundTruthIngredients() { return groundTruthIngredients; }
    public void setGroundTruthIngredients(List<GroundTruthIngredient> groundTruthIngredients) { this.groundTruthIngredients = groundTruthIngredients; }
}
