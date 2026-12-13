/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.skillsexchange;
import java.util.ArrayList;
/**
 *
 * @author Eslam
 */
public class User {
    private final int userId ;
    private String name ;
    private String email ;
    public User(int userId ,String name ,String email )
    {
        if (userId <= 0 )
        {
            throw new IllegalArgumentException("User ID must be positive.");
        }
        this.userId = userId ;
        this.name = name ;
        this.email = email ; 
        teachingSkills = new ArrayList<>();
        learningSkills = new ArrayList<>();
    }
    public int getUserId()
    {
        return userId ;
    }
    public String getName()
    {
        return name ;
    }
    public String getEmail()
    {
        return email ;
    }
    public ArrayList<Skill> getLearningSkills() 
    {
        return learningSkills;
    }

    public ArrayList<Skill> getTeachingSkills() 
    {
        return teachingSkills;
    }
    
    public void updateProfile (String name ,String email) 
    {
        this.name = name ;
        this.email = email ;
    }
    private ArrayList<Skill> teachingSkills;
    private ArrayList<Skill> learningSkills;
    
public void addTeachingSkill(Skill skill) {
    if (skill == null) return;
    for (Skill s : teachingSkills) {
        if (s.getSkillName().equalsIgnoreCase(skill.getSkillName())) {
            System.out.println("Error! The user already has this skill");
            return;
        }
    }
    teachingSkills.add(skill);
}

public void addLearningSkill(Skill skill) {
    if (skill == null) return;
    for (Skill s : learningSkills) {
        if (s.getSkillName().equalsIgnoreCase(skill.getSkillName())) {
            System.out.println("Error! The user already has this skill");
            return;
        }
    }
    learningSkills.add(skill);
}
    public void removeTeachingSkill(Skill skill)
    {
        teachingSkills.remove(skill);
    }
    public void removeLearningSkill(Skill skill)
    {
        learningSkills.remove(skill);
    }
    
    public void displayProfile()
    {
        System.out.println("===== User Profile =====");
        System.out.println("The user id  is " + userId);
        System.out.println("The user name is " + name);
        System.out.println("The user email is " + email);
        System.out.println("Learning Skills:");
        for( Skill skill :learningSkills ) 
        {
            System.out.println("- " + skill.getSkillName());
        }
        System.out.println("Teaching Skills:");
        for( Skill skill :teachingSkills ) 
        {
            System.out.println("- " + skill.getSkillName());
        }
    }
    
}
