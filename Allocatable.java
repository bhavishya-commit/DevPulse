package interfaces;

import exception.AllocationException;
import model.Developer;
import model.Task;
import java.util.ArrayList;

public interface Allocatable {
    double calculateSuitabilityScore(Developer dev, Task task);
    ArrayList<Developer> rankDevelopers(Task task, ArrayList<Developer> developers) throws AllocationException;
    Developer recommendDeveloper(Task task, ArrayList<Developer> developers) throws AllocationException;
}