package model;

public class AllocationResult {
    private Developer developer;
    private double skillScore;
    private double finalScore;

    public AllocationResult(Developer developer, double skillScore, double finalScore) {
        this.developer = developer;
        this.skillScore = skillScore;
        this.finalScore = finalScore;
    }

    public Developer getDeveloper() {
        return developer;
    }

    public double getSkillScore() {
        return skillScore;
    }

    public double getFinalScore() {
        return finalScore;
    }

    public String getSkillMatchLabel() {
        if (skillScore >= 80.0) {
            return "Excellent";
        } else if (skillScore >= 60.0) {
            return "Good";
        } else if (skillScore >= 40.0) {
            return "Average";
        } else {
            return "Low";
        }
    }
}