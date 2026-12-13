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


// Member 3
public class MatchingSystem {
    private ArrayList<User> users = new ArrayList<>();
    private ArrayList<User> matchedUsers = new ArrayList<>();
    private User searchedUser; // the user the last search was for

public void addUser(User user) {
    if (user == null) return;
    for (User u : users) {
        if (u.getUserId() == user.getUserId()) return;
    }
    users.add(user);
}

    // true if user2 can teach something user1 wants to learn
    public boolean checkMatch(User user1, User user2) {
        for (Skill wanted : user1.getLearningSkills()) {
            for (Skill offered : user2.getTeachingSkills()) {
                if (wanted.getSkillName().equalsIgnoreCase(offered.getSkillName())) {
                    return true;
                }
            }
        }
        return false;
    }

    public ArrayList<User> findMatches(User user) {
        searchedUser = user;
        matchedUsers.clear();
        for (User other : users) {
            if (other != user && checkMatch(user, other)) matchedUsers.add(other);
        }
        displayMatches();
        return new ArrayList<>(matchedUsers);
    }

    public ArrayList<User> findMutualMatches(User user) {
        ArrayList<User> mutual = new ArrayList<>();
        for (User other : users) {
            if (other != user && checkMatch(user, other) && checkMatch(other, user)) {
                mutual.add(other);
            }
        }
        return mutual;
    }
    public ArrayList<User> getUsers() {
    return new ArrayList<>(users);
}
    public void displayMatches() {
        if (matchedUsers.isEmpty()) {
            System.out.println("No matches found.");
            return;
        }
        for (User other : matchedUsers) {
            if (checkMatch(other, searchedUser)) {
                System.out.println("Mutual Match Found!");
                System.out.println(searchedUser.getName() + " <--> " + other.getName());
            } else {
                System.out.println("Potential Match Found!");
                System.out.println(searchedUser.getName() + " --> " + other.getName());
            }
        }
    }
}
