package service;

import exception.DeveloperNotFoundException;
import exception.InvalidInputException;
import model.Developer;
import model.Skill;
import java.util.ArrayList;
import java.util.HashSet;

public class DeveloperService {

    private ArrayList<Developer> developers;
    private HashSet<String> allRegisteredSkills;

    public DeveloperService() {
        this.developers = new ArrayList<>();
        this.allRegisteredSkills = new HashSet<>();
    }

    public void addDeveloper(Developer dev) throws InvalidInputException {
        if (dev == null) {
            throw new InvalidInputException("Developer cannot be null.");
        }
        for (Developer existing : developers) {
            if (existing.getId() == dev.getId()) {
                throw new InvalidInputException("Developer with ID " + dev.getId() + " already exists.");
            }
        }
        if (dev.getExperience() < 0) {
            throw new InvalidInputException("Experience cannot be negative.");
        }
        developers.add(dev);
        for (Skill s : dev.getSkills()) {
            allRegisteredSkills.add(s.getSkillName().trim().toLowerCase());
        }
    }

    public void removeDeveloper(int id) throws DeveloperNotFoundException {
        Developer dev = getDeveloperById(id);
        developers.remove(dev);
    }

    public Developer getDeveloperById(int id) throws DeveloperNotFoundException {
        for (Developer dev : developers) {
            if (dev.getId() == id) {
                return dev;
            }
        }
        throw new DeveloperNotFoundException("Developer with ID " + id + " not found.");
    }

    public ArrayList<Developer> searchDevelopersBySkill(String skillName) {
        ArrayList<Developer> matches = new ArrayList<>();
        for (Developer dev : developers) {
            if (dev.getSkillRating(skillName) > 0) {
                matches.add(dev);
            }
        }
        return matches;
    }

    public void addSkillToDeveloper(int devId, String skillName, int rating)
            throws DeveloperNotFoundException, InvalidInputException {
        if (rating < 1 || rating > 5) {
            throw new InvalidInputException("Skill rating must be between 1 and 5.");
        }
        if (skillName == null || skillName.trim().isEmpty()) {
            throw new InvalidInputException("Skill name cannot be empty.");
        }
        Developer dev = getDeveloperById(devId);
        dev.addSkill(new Skill(skillName.trim(), rating));
        allRegisteredSkills.add(skillName.trim().toLowerCase());
    }

    public void updateAvailability(int devId, boolean available) throws DeveloperNotFoundException {
        Developer dev = getDeveloperById(devId);
        dev.setAvailable(available);
    }

    public ArrayList<Developer> getAllDevelopers() {
        return developers;
    }

    public HashSet<String> getAllRegisteredSkills() {
        return allRegisteredSkills;
    }

    public void displayAllDevelopers() {
        if (developers.isEmpty()) {
            System.out.println("No developers found.");
            return;
        }
        for (Developer dev : developers) {
            System.out.println("------------------------------------");
            dev.displayInfo();
        }
    }

    public void displayDeveloperDashboard(int devId) throws DeveloperNotFoundException {
        Developer dev = getDeveloperById(devId);
        System.out.println("\n========= DEVELOPER DASHBOARD =========");
        System.out.println("Developer: " + dev.getName() + " (ID: " + dev.getId() + ")");
        System.out.println("Experience: " + dev.getExperience() + " years");
        System.out.println("Current Workload: " + (int) dev.getWorkloadPercentage() + "%");
        System.out.println("Active Tasks: " + dev.getCurrentTasks());
        System.out.println("Completed Tasks: " + dev.getCompletedTasks());
        System.out.println("Availability: " + (dev.isAvailable() ? "Available" : "Unavailable"));

        System.out.print("Top Skills: ");
        ArrayList<Skill> skills = dev.getSkills();
        if (skills.isEmpty()) {
            System.out.println("None");
        } else {
            for (int i = 0; i < skills.size(); i++) {
                Skill s = skills.get(i);
                System.out.print(s.getSkillName() + " (" + s.getRating() + "/5)");
                if (i < skills.size() - 1) {
                    System.out.print(", ");
                }
            }
            System.out.println();
        }
        System.out.println("=======================================");
    }
}