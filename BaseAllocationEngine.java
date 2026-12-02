package allocation;

import interfaces.Allocatable;
import model.Developer;
import model.Task;

public abstract class BaseAllocationEngine implements Allocatable {

    protected static final double SKILL_WEIGHT = 0.50;
    protected static final double WORKLOAD_WEIGHT = 0.25;
    protected static final double EXPERIENCE_WEIGHT = 0.15;
    protected static final double AVAILABILITY_WEIGHT = 0.10;

    protected abstract double calculateSkillScore(Developer dev, Task task);
    protected abstract double calculateWorkloadScore(Developer dev);
    protected abstract double calculateExperienceScore(Developer dev, Task task);
    protected abstract double calculateAvailabilityScore(Developer dev);
}