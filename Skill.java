
package model;

public class Skill {

    private String skillName;
    private int rating;

    public Skill(String skillName, int rating) {
        this.skillName = skillName;
        this.rating = rating;
    }

    public String getSkillName() {
        return skillName;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        if (rating >= 1 && rating <= 5) {
            this.rating = rating;
        } else {
            System.out.println("Rating must be between 1 and 5.");
        }
    }

    public void displaySkill() {
        System.out.println(skillName + " : " + rating + "/5");
    }
}
