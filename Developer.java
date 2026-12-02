package model;

import java.util.ArrayList;
import java.util.HashMap;

public class Developer extends Person {

    public static final int MAX_TASK_CAPACITY = 5;

    private int experience;
    private int currentTasks;
    private int completedTasks;
    private boolean available;

    private ArrayList<Skill> skills;
    private HashMap<String, Integer> skillMap;

    public Developer(int id, String name, int experience) {
        super(id, name);
        this.experience = experience;
        this.currentTasks = 0;
        this.completedTasks = 0;
        this.available = true;
        this.skills = new ArrayList<>();
        this.skillMap = new HashMap<>();
    }

    public int getExperience() {
        return experience;
    }

    public int getCurrentTasks() {
        return currentTasks;
    }

    public int getCompletedTasks() {
        return completedTasks;
    }

    public boolean isAvailable() {
        return available;
    }

    public ArrayList<Skill> getSkills() {
        return skills;
    }

    public HashMap<String, Integer> getSkillMap() {
        return skillMap;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    public void setCurrentTasks(int currentTasks) {
        this.currentTasks = currentTasks;
        if (this.currentTasks >= MAX_TASK_CAPACITY) {
            this.available = false;
        }
    }

    public void setCompletedTasks(int completedTasks) {
        this.completedTasks = completedTasks;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void addSkill(Skill skill) {
        String key = skill.getSkillName().trim().toLowerCase();
        // Update existing skill rating if already present
        for (Skill existing : skills) {
            if (existing.getSkillName().trim().equalsIgnoreCase(skill.getSkillName().trim())) {
                existing.setRating(skill.getRating());
                skillMap.put(key, existing.getRating());
                return;
            }
        }
        skills.add(skill);
        skillMap.put(key, skill.getRating());
    }

    public int getSkillRating(String skillName) {
        Integer rating = skillMap.get(skillName.trim().toLowerCase());
        return (rating != null) ? rating : 0;
    }

    public double getWorkloadPercentage() {
        double percentage = ((double) currentTasks / MAX_TASK_CAPACITY) * 100.0;
        return Math.min(percentage, 100.0);
    }

    public void assignTask() {
        currentTasks++;
        if (currentTasks >= MAX_TASK_CAPACITY) {
            available = false;
        }
    }

    public void completeTask() {
        if (currentTasks > 0) {
            currentTasks--;
        }
        completedTasks++;
        if (currentTasks < MAX_TASK_CAPACITY) {
            available = true;
        }
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Experience: " + experience + " years");
        System.out.println("Current Tasks: " + currentTasks + " (Workload: " + (int) getWorkloadPercentage() + "%)");
        System.out.println("Completed Tasks: " + completedTasks);
        System.out.println("Available: " + available);
        System.out.println("Skills:");
        if (skills.isEmpty()) {
            System.out.println("  None");
        } else {
            for (Skill skill : skills) {
                System.out.print("  ");
                skill.displaySkill();
            }
        }
    }
}