package service;

import exception.DeveloperNotFoundException;
import exception.InvalidInputException;
import exception.TaskNotFoundException;
import model.Developer;
import model.Task;
import java.util.ArrayList;

public class TaskService {

    private ArrayList<Task> tasks;

    public TaskService() {
        this.tasks = new ArrayList<>();
    }

    public void createTask(Task task) throws InvalidInputException {
        if (task == null) {
            throw new InvalidInputException("Task cannot be null.");
        }
        for (Task existing : tasks) {
            if (existing.getTaskId() == task.getTaskId()) {
                throw new InvalidInputException("Task with ID " + task.getTaskId() + " already exists.");
            }
        }
        String p = task.getPriority();
        if (!p.equals("HIGH") && !p.equals("MEDIUM") && !p.equals("LOW")) {
            throw new InvalidInputException("Priority must be HIGH, MEDIUM, or LOW.");
        }
        tasks.add(task);
    }

    public Task getTaskById(int taskId) throws TaskNotFoundException {
        for (Task task : tasks) {
            if (task.getTaskId() == taskId) {
                return task;
            }
        }
        throw new TaskNotFoundException("Task with ID " + taskId + " not found.");
    }

    public void updateTaskPriority(int taskId, String newPriority)
            throws TaskNotFoundException, InvalidInputException {
        String p = newPriority.trim().toUpperCase();
        if (!p.equals("HIGH") && !p.equals("MEDIUM") && !p.equals("LOW")) {
            throw new InvalidInputException("Priority must be HIGH, MEDIUM, or LOW.");
        }
        Task task = getTaskById(taskId);
        task.setPriority(p);
    }

    public void assignTaskToDeveloper(int taskId, int devId, DeveloperService devService)
            throws TaskNotFoundException, DeveloperNotFoundException, InvalidInputException {
        Task task = getTaskById(taskId);
        if ("COMPLETED".equalsIgnoreCase(task.getStatus())) {
            throw new InvalidInputException("Cannot assign an already completed task.");
        }
        if ("ASSIGNED".equalsIgnoreCase(task.getStatus())) {
            throw new InvalidInputException("Task is already assigned to Developer ID: " + task.getAssignedDeveloperId());
        }

        Developer dev = devService.getDeveloperById(devId);
        if (!dev.isAvailable()) {
            throw new InvalidInputException("Developer " + dev.getName() + " is currently unavailable.");
        }

        task.setAssignedDeveloperId(devId);
        task.setStatus("ASSIGNED");
        dev.assignTask();
    }

    public void completeTask(int taskId, DeveloperService devService)
            throws TaskNotFoundException, DeveloperNotFoundException, InvalidInputException {
        Task task = getTaskById(taskId);
        if ("COMPLETED".equalsIgnoreCase(task.getStatus())) {
            throw new InvalidInputException("Task is already marked as COMPLETED.");
        }
        if (task.getAssignedDeveloperId() == -1) {
            throw new InvalidInputException("Task must be assigned to a developer before completing.");
        }

        Developer dev = devService.getDeveloperById(task.getAssignedDeveloperId());
        task.setStatus("COMPLETED");
        dev.completeTask();
    }

    public ArrayList<Task> getAllTasks() {
        return tasks;
    }

    public void displayAllTasks() {
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }
        for (Task task : tasks) {
            System.out.println("------------------------------------");
            task.displayTask();
        }
    }
}