/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.skillsexchange;
import PersonalSkill.PersonalSkill;
import TechnicalSkill.TechnicalSkill;
import java.util.ArrayList;
/**
 *
 * @author Eslam
 */
public class SkillsExchange {

    public static void main(String[] args) {
        System.out.println("Hello World!");
        // 1. Create Users
        User ahmed = new User(1, "Ahmed", "ahmed@gmail.com");
        User omar = new User(2, "Omar", "omar@gmail.com");

        // 2. Create Skills
        TechnicalSkill java = new TechnicalSkill(101, "Java");
        PersonalSkill photoshop = new PersonalSkill(102, "Photoshop");

        java.addSkill();
        photoshop.addSkill();

        // 3. Assign Skills to Users
        ahmed.addLearningSkill(java);
        ahmed.addTeachingSkill(photoshop);

        omar.addTeachingSkill(java);
        omar.addLearningSkill(photoshop);

        // 4. Matching System
        MatchingSystem matching = new MatchingSystem();

        matching.addUser(ahmed);
        matching.addUser(omar);

        matching.findMatches(ahmed);

        // 5. Exchange Request
        ExchangeRequest request = new ExchangeRequest(1, ahmed, omar);
        request.acceptRequest();

        // 6. Exchange Session
        ExchangeSession session = new ExchangeSession(1, request);
        session.scheduleSession("20/12/2026");
        session.completeSession();

        // 7. Rating
        Rating rating = new Rating( 1, ahmed, omar, session, 5, "Excellent experience!");
        ArrayList<Rating> ratings = new ArrayList<>();

        rating.addRating(ratings);
        rating.displayRating();

        // Calculate Average Rating
        System.out.println("Omar's Average Rating: " + Rating.calculateAverageRating(ratings, omar));

         
    }
}
