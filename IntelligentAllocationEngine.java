package allocation;

import exception.AllocationException;
import model.AllocationResult;
import model.Developer;
import model.Task;
import java.util.ArrayList;

public class IntelligentAllocationEngine extends BaseAllocationEngine {

    @Override
    protected double calculateSkillScore(Developer dev, Task task) {
        ArrayList<String> reqSkills = task.getRequiredSkills();
        if (reqSkills == null || reqSkills.isEmpty()) {
            return 100.0;
        }

        double totalRating = 0.0;
        for (String reqSkill : reqSkills) {
            totalRating += dev.getSkillRating(reqSkill); // Returns 0 to 5
        }

        double maxPossibleRating = reqSkills.size() * 5.0;
        return (totalRating / maxPossibleRating) * 100.0;
    }

    @Override
    protected double calculateWorkloadScore(Developer dev) {
        // Fewer current tasks = higher workload score (0 to 100)
        double score = 100.0 - dev.getWorkloadPercentage();
        return Math.max(0.0, score);
    }

    @Override
    protected double calculateExperienceScore(Developer dev, Task task) {
        int exp = dev.getExperience();
        // Cap baseline full experience score at 5+ years
        double baseExpScore = Math.min((exp / 5.0) * 100.0, 100.0);

        // Adjust subtly based on task priority
        String priority = task.getPriority();
        if ("HIGH".equalsIgnoreCase(priority) && exp < 2) {
            baseExpScore *= 0.80; // Penalize low experience on HIGH priority tasks
        } else if ("LOW".equalsIgnoreCase(priority)) {
            baseExpScore = Math.min(baseExpScore + 10.0, 100.0);
        }
        return baseExpScore;
    }

    @Override
    protected double calculateAvailabilityScore(Developer dev) {
        return dev.isAvailable() ? 100.0 : 0.0;
    }

    @Override
    public double calculateSuitabilityScore(Developer dev, Task task) {
        double skillScore = calculateSkillScore(dev, task);
        double workloadScore = calculateWorkloadScore(dev);
        double experienceScore = calculateExperienceScore(dev, task);
        double availabilityScore = calculateAvailabilityScore(dev);

        return (skillScore * SKILL_WEIGHT)
             + (workloadScore * WORKLOAD_WEIGHT)
             + (experienceScore * EXPERIENCE_WEIGHT)
             + (availabilityScore * AVAILABILITY_WEIGHT);
    }

    public ArrayList<AllocationResult> evaluateAndRank(Task task, ArrayList<Developer> developers) throws AllocationException {
        if (task == null) {
            throw new AllocationException("Task cannot be null for allocation.");
        }
        if (developers == null || developers.isEmpty()) {
            throw new AllocationException("No developers registered in the system.");
        }

        ArrayList<AllocationResult> results = new ArrayList<>();

        for (Developer dev : developers) {
            if (dev.isAvailable() && dev.getCurrentTasks() < Developer.MAX_TASK_CAPACITY) {
                double skillScore = calculateSkillScore(dev, task);
                double finalScore = calculateSuitabilityScore(dev, task);
                results.add(new AllocationResult(dev, skillScore, finalScore));
            }
        }

        if (results.isEmpty()) {
            throw new AllocationException("No available developers found for Task ID: " + task.getTaskId());
        }

        // Selection/Bubble sort descending by finalScore (no generics/Comparator boilerplate needed)
        for (int i = 0; i < results.size() - 1; i++) {
            for (int j = 0; j < results.size() - i - 1; j++) {
                if (results.get(j).getFinalScore() < results.get(j + 1).getFinalScore()) {
                    AllocationResult temp = results.get(j);
                    results.set(j, results.get(j + 1));
                    results.set(j + 1, temp);
                }
            }
        }

        return results;
    }

    @Override
    public ArrayList<Developer> rankDevelopers(Task task, ArrayList<Developer> developers) throws AllocationException {
        ArrayList<AllocationResult> results = evaluateAndRank(task, developers);
        ArrayList<Developer> rankedDevs = new ArrayList<>();
        for (AllocationResult res : results) {
            rankedDevs.add(res.getDeveloper());
        }
        return rankedDevs;
    }

    @Override
    public Developer recommendDeveloper(Task task, ArrayList<Developer> developers) throws AllocationException {
        ArrayList<AllocationResult> results = evaluateAndRank(task, developers);
        return results.get(0).getDeveloper();
    }

    public void displayAllocationReport(Task task, ArrayList<Developer> developers) throws AllocationException {
        ArrayList<AllocationResult> results = evaluateAndRank(task, developers);

        System.out.println("\n=== ALLOCATION REPORT FOR TASK: " + task.getTitle() + " (ID: " + task.getTaskId() + ") ===");
        System.out.printf("%-12s %-18s %-15s %-12s%n", "Dev ID", "Developer", "Skill Match", "Final Score");
        System.out.println("------------------------------------------------------------");

        for (AllocationResult res : results) {
            Developer d = res.getDeveloper();
            System.out.printf("%-12d %-18s %-15s %.1f%%%n",
                    d.getId(),
                    d.getName(),
                    res.getSkillMatchLabel(),
                    res.getFinalScore());
        }

        Developer recommended = results.get(0).getDeveloper();
        System.out.println("------------------------------------------------------------");
        System.out.println("Recommended Developer: " + recommended.getName() + " (ID: " + recommended.getId() + ")");
    }
}