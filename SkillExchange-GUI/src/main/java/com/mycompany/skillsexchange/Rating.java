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

public class Rating {

private final int ratingId;
private User reviewer;
private User reviewee;
private ExchangeSession session;
private int score;
private String review;
    public Rating(int ratingId, User reviewer, User reviewee,
              ExchangeSession session, int score, String review) {

    this.ratingId = ratingId;
    this.reviewer = reviewer;
    this.reviewee = reviewee;
    this.session = session;
    this.score = score;
    this.review = review;
}
    public int getRatingId() {
    return ratingId;
}

public User getReviewer() {
    return reviewer;
}

public User getReviewee() {
    return reviewee;
}

public ExchangeSession getSession() {
    return session;
}

public int getScore() {
    return score;
}

public String getReview() {
    return review;
}
public boolean addRating(ArrayList<Rating> ratings) {
    if (ratings == null || session == null) return false;

    if (!session.getSessionStatus().equals("Completed")) {
        System.out.println("Session is not completed!");
        return false;
    }

    User sender = session.getRequest().getSender();
    User receiver = session.getRequest().getReceiver();
    boolean valid = (reviewer == sender && reviewee == receiver)
                 || (reviewer == receiver && reviewee == sender);
    if (!valid) {
        System.out.println("Invalid reviewer or reviewee!");
        return false;
    }

    if (score < 1 || score > 5) {
        System.out.println("Invalid Rating!");
        return false;
    }

    for (Rating r : ratings) {
        if (r.session == session && r.reviewer == reviewer) {
            System.out.println("You already rated this session!");
            return false;
        }
    }

    ratings.add(this);
    System.out.println("Rating Added Successfully!");
    return true;
}
public void updateRating(int newScore, String newReview) {

    if (newScore >= 1 && newScore <= 5) {

        this.score = newScore;
        this.review = newReview;

        System.out.println("Rating Updated Successfully!");

    } else {

        System.out.println("Invalid Score!");

    }
}
public void displayRating() {

    System.out.println("===== Rating Profile =====");
    System.out.println("Rating ID: " + ratingId);
    System.out.println("Reviewer: " + reviewer.getName());
    System.out.println("Reviewee: " + reviewee.getName());
    System.out.println("Score: " + score);
    System.out.println("Review: " + review);

    System.out.println("----------------------");
}
public static double calculateAverageRating(ArrayList<Rating> ratings, User user) {

    if (ratings == null || ratings.isEmpty() || user == null) {
        return 0.0;
    }

    int total = 0;
    int count = 0;

    for (Rating r : ratings) {

        if (r.getReviewee().getUserId() == user.getUserId()) {
            total += r.getScore();
            count++;
        }
    }

    if (count == 0) {
        return 0.0;
    }

    return (double) total / count;
}
} 
