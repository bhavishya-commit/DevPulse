package model;

import interfaces.Displayable;
import java.util.ArrayList;

public class Task implements Displayable {

    private int taskId;
    private String title;
    private String priority; // HIGH, MEDIUM, LOW
    private String status;   // UNASSIGNED, ASSIGNED, IN_PROGRESS, COMPLETED
    private int assignedDeveloperId;

    private ArrayList<String> requiredSkills;

    public Task(int taskId, String title, String priority) {
        this.taskId = taskId;
        this.title = title;
        this.priority = priority.toUpperCase();
        this.status = "UNASSIGNED";
        this.assignedDeveloperId = -1;
        this.requiredSkills = new ArrayList<>();
    }

    public int getTaskId() {
        return taskId;
    }

    public String getTitle() {
        return title;
    }

    public String getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public int getAssignedDeveloperId() {
        return assignedDeveloperId;
    }

    public ArrayList<String> getRequiredSkills() {
        return requiredSkills;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setPriority(String priority) {
        this.priority = priority.toUpperCase();
    }

    public void setStatus(String status) {
        this.status = status.toUpperCase();
    }

    public void setAssignedDeveloperId(int assignedDeveloperId) {
        this.assignedDeveloperId = assignedDeveloperId;
    }

    public void addRequiredSkill(String skill) {
        for (String existing : requiredSkills) {
            if (existing.equalsIgnoreCase(skill.trim())) {
                return;
            }
        }
        requiredSkills.add(skill.trim());
    }

    @Override
    public void displayInfo() {
        displayTask();
    }

    public void displayTask() {
        System.out.println("Task ID: " + taskId);
        System.out.println("Title: " + title);
        System.out.println("Priority: " + priority);
        System.out.println("Status: " + status);
        if (assignedDeveloperId != -1) {
            System.out.println("Assigned Developer ID: " + assignedDeveloperId);
        }
        System.out.println("Required Skills:");
        for (String skill : requiredSkills) {
            System.out.println("- " + skill);
        }
    }
}