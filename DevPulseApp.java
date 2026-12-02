package main;

import allocation.IntelligentAllocationEngine;
import exception.AllocationException;
import exception.DeveloperNotFoundException;
import exception.InvalidInputException;
import exception.TaskNotFoundException;
import model.Developer;
import model.Skill;
import model.Task;
import service.DeveloperService;
import service.TaskService;
import java.util.Scanner;

public class DevPulseApp {

    private static DeveloperService developerService = new DeveloperService();
    private static TaskService taskService = new TaskService();
    private static IntelligentAllocationEngine allocationEngine = new IntelligentAllocationEngine();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        seedInitialData();

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        addDeveloperMenu();
                        break;
                    case 2:
                        addSkillToDeveloperMenu();
                        break;
                    case 3:
                        developerService.displayAllDevelopers();
                        break;
                    case 4:
                        viewDeveloperDashboardMenu();
                        break;
                    case 5:
                        updateDeveloperAvailabilityMenu();
                        break;
                    case 6:
                        createTaskMenu();
                        break;
                    case 7:
                        taskService.displayAllTasks();
                        break;
                    case 8:
                        updateTaskPriorityMenu();
                        break;
                    case 9:
                        recommendAndAllocateTaskMenu();
                        break;
                    case 10:
                        completeTaskMenu();
                        break;
                    case 11:
                        System.out.println("Registered System Skills: " + developerService.getAllRegisteredSkills());
                        break;
                    case 0:
                        running = false;
                        System.out.println("Exiting DevPulse. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n==========================================");
        System.out.println("   DEVPULSE: DEVELOPER TASK ALLOCATION    ");
        System.out.println("==========================================");
        System.out.println("1.  Add New Developer");
        System.out.println("2.  Add / Update Developer Skill");
        System.out.println("3.  View All Developers");
        System.out.println("4.  View Developer Dashboard");
        System.out.println("5.  Update Developer Availability");
        System.out.println("6.  Create New Task");
        System.out.println("7.  View All Tasks");
        System.out.println("8.  Update Task Priority");
        System.out.println("9.  Run Intelligent Allocation & Assign Task");
        System.out.println("10. Mark Task as Completed");
        System.out.println("11. View All Unique Skills in System");
        System.out.println("0.  Exit");
        System.out.println("==========================================");
    }

    private static void addDeveloperMenu() throws InvalidInputException {
        int id = readInt("Enter Developer ID: ");
        System.out.print("Enter Developer Name: ");
        String name = scanner.nextLine();
        int exp = readInt("Enter Experience (years): ");

        Developer dev = new Developer(id, name, exp);
        int skillCount = readInt("How many initial skills to add? ");
        for (int i = 0; i < skillCount; i++) {
            System.out.print("Skill " + (i + 1) + " Name: ");
            String sName = scanner.nextLine();
            int rating = readInt("Skill Rating (1-5): ");
            if (rating < 1 || rating > 5) {
                throw new InvalidInputException("Skill rating must be between 1 and 5.");
            }
            dev.addSkill(new Skill(sName, rating));
        }
        developerService.addDeveloper(dev);
        System.out.println("Developer added successfully!");
    }

    private static void addSkillToDeveloperMenu() throws DeveloperNotFoundException, InvalidInputException {
        int id = readInt("Enter Developer ID: ");
        System.out.print("Enter Skill Name: ");
        String skillName = scanner.nextLine();
        int rating = readInt("Enter Rating (1-5): ");
        developerService.addSkillToDeveloper(id, skillName, rating);
        System.out.println("Skill updated successfully!");
    }

    private static void viewDeveloperDashboardMenu() throws DeveloperNotFoundException {
        int id = readInt("Enter Developer ID: ");
        developerService.displayDeveloperDashboard(id);
    }

    private static void updateDeveloperAvailabilityMenu() throws DeveloperNotFoundException {
        int id = readInt("Enter Developer ID: ");
        System.out.print("Is Developer Available? (true/false): ");
        boolean avail = Boolean.parseBoolean(scanner.nextLine().trim());
        developerService.updateAvailability(id, avail);
        System.out.println("Availability updated.");
    }

    private static void createTaskMenu() throws InvalidInputException {
        int id = readInt("Enter Task ID: ");
        System.out.print("Enter Task Title: ");
        String title = scanner.nextLine();
        System.out.print("Enter Priority (HIGH / MEDIUM / LOW): ");
        String priority = scanner.nextLine().trim().toUpperCase();

        Task task = new Task(id, title, priority);
        int reqCount = readInt("How many required skills? ");
        for (int i = 0; i < reqCount; i++) {
            System.out.print("Required Skill " + (i + 1) + ": ");
            task.addRequiredSkill(scanner.nextLine());
        }
        taskService.createTask(task);
        System.out.println("Task created successfully!");
    }

    private static void updateTaskPriorityMenu() throws TaskNotFoundException, InvalidInputException {
        int id = readInt("Enter Task ID: ");
        System.out.print("Enter New Priority (HIGH / MEDIUM / LOW): ");
        String priority = scanner.nextLine();
        taskService.updateTaskPriority(id, priority);
        System.out.println("Task priority updated.");
    }

    private static void recommendAndAllocateTaskMenu()
            throws TaskNotFoundException, AllocationException, DeveloperNotFoundException, InvalidInputException {
        int taskId = readInt("Enter Task ID to allocate: ");
        Task task = taskService.getTaskById(taskId);

        allocationEngine.displayAllocationReport(task, developerService.getAllDevelopers());
        Developer recommended = allocationEngine.recommendDeveloper(task, developerService.getAllDevelopers());

        System.out.print("\nAssign this task to " + recommended.getName() + "? (yes/no): ");
        String confirm = scanner.nextLine().trim();
        if (confirm.equalsIgnoreCase("yes") || confirm.equalsIgnoreCase("y")) {
            taskService.assignTaskToDeveloper(taskId, recommended.getId(), developerService);
            System.out.println("Task successfully assigned to " + recommended.getName() + "!");
        } else {
            System.out.println("Task left unassigned.");
        }
    }

    private static void completeTaskMenu()
            throws TaskNotFoundException, DeveloperNotFoundException, InvalidInputException {
        int taskId = readInt("Enter Task ID to mark as completed: ");
        taskService.completeTask(taskId, developerService);
        System.out.println("Task marked as COMPLETED and developer workload updated!");
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static void seedInitialData() {
        try {
            Developer d1 = new Developer(101, "Rahul", 3);
            d1.addSkill(new Skill("Java", 5));
            d1.addSkill(new Skill("SQL", 4));
            d1.addSkill(new Skill("REST API", 4));
            d1.addSkill(new Skill("Git", 5));
            d1.setCurrentTasks(2);
            d1.setCompletedTasks(12);

            Developer d2 = new Developer(102, "Ananya", 5);
            d2.addSkill(new Skill("Java", 5));
            d2.addSkill(new Skill("SQL", 5));
            d2.addSkill(new Skill("REST API", 5));
            d2.addSkill(new Skill("Docker", 4));
            d2.setCurrentTasks(1);
            d2.setCompletedTasks(20);

            Developer d3 = new Developer(103, "Rohan", 2);
            d3.addSkill(new Skill("Java", 3));
            d3.addSkill(new Skill("Python", 4));
            d3.addSkill(new Skill("SQL", 3));
            d3.setCurrentTasks(3);
            d3.setCompletedTasks(7);

            developerService.addDeveloper(d1);
            developerService.addDeveloper(d2);
            developerService.addDeveloper(d3);

            Task t1 = new Task(201, "Develop Payment API", "HIGH");
            t1.addRequiredSkill("Java");
            t1.addRequiredSkill("SQL");
            t1.addRequiredSkill("REST API");

            Task t2 = new Task(202, "Optimize Database Queries", "MEDIUM");
            t2.addRequiredSkill("SQL");

            taskService.createTask(t1);
            taskService.createTask(t2);
        } catch (InvalidInputException e) {
            System.out.println("Seed Error: " + e.getMessage());
        }
    }
}