
package main;

import model.Developer;
import model.Skill;

public class TestDeveloper {

    public static void main(String[] args) {

        Developer d1 = new Developer(101, "Rahul", 3);

        d1.addSkill(new Skill("Java", 5));
        d1.addSkill(new Skill("SQL", 4));
        d1.addSkill(new Skill("Python", 3));

        System.out.println("DEVELOPER DETAILS");
        System.out.println("------------------");

        d1.displayInfo();
    }
}
