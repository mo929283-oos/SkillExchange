/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.skillsexchange;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Eslam
 */
public abstract class Skill {
    private static final List<Skill> SKILL_CATALOG = new ArrayList<Skill>();
    // Keep deleted IDs reserved so existing User references cannot clash with a new skill.
    private static final List<Integer> USED_SKILL_IDS = new ArrayList<Integer>();

    private final int skillId;
    private String skillName;

    protected Skill(int skillId, String skillName) {
        if (skillId <= 0) {
            throw new IllegalArgumentException("Skill ID must be positive.");
        }
        this.skillId = skillId;
        this.skillName = validateSkillName(skillName);
    }

    public int getSkillId() {
        return skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = validateSkillName(skillName);
    }

    public boolean addSkill() {
        if (USED_SKILL_IDS.contains(skillId)) {
            System.out.println("Error: A skill with this ID already exists.");
            return false;
        }

        for (Skill s : SKILL_CATALOG) {
            if (s.skillName.equalsIgnoreCase(skillName)) {
                System.out.println("Error: A skill with this name already exists.");
                return false;
            }
        }

        SKILL_CATALOG.add(this);
        USED_SKILL_IDS.add(skillId);
        System.out.println("Skill added successfully!");
        return true;
    }

    public boolean updateSkill(String newSkillName) {
        if (!SKILL_CATALOG.contains(this)) {
            System.out.println("Error: Add the skill before updating it.");
            return false;
        }

        try {
            this.skillName = validateSkillName(newSkillName);
            System.out.println("Skill updated successfully!");
            return true;
        } catch (IllegalArgumentException exception) {
            System.out.println("Error: " + exception.getMessage());
            return false;
        }
    }

    public boolean deleteSkill() {
        if (SKILL_CATALOG.remove(this)) {
            System.out.println("Skill deleted successfully!");
            return true;
        }

        System.out.println("Error: This skill is not in the skill catalog.");
        return false;
    }
    public static List<Skill> getSkillCatalog() {
    return new ArrayList<>(SKILL_CATALOG);
}
    public void displaySkill() {
        System.out.println("Skill ID: " + skillId);
        System.out.println("Skill Name: " + skillName);
        System.out.println("Category: " + getSkillCategory());
    }

    public abstract String getSkillCategory();

    private static String validateSkillName(String skillName) {
        if (skillName == null || skillName.trim().isEmpty()) {
            throw new IllegalArgumentException("Skill name cannot be empty.");
        }
        return skillName.trim();
    }
}
