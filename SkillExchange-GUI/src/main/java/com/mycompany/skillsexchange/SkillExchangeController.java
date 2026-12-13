
package com.mycompany.skillsexchange;

import java.util.ArrayList;

public class SkillExchangeController {

    private MatchingSystem matchingSystem;

    public SkillExchangeController() {
        matchingSystem = new MatchingSystem();
    }

    // Add a new user
    public void addUser(User user) {
        matchingSystem.addUser(user);
    }

    // Get all users
    public ArrayList<User> getUsers() {
        return matchingSystem.getUsers();
    }

    // Get all skills
    public ArrayList<Skill> getSkills() {
        return new ArrayList<>(Skill.getSkillCatalog());
    }

    // Find matches for a user
    public ArrayList<User> findMatches(User user) {
        return matchingSystem.findMatches(user);
    }

    public ExchangeRequest createRequest(
        int requestId, User sender, User receiver) {

    ExchangeRequest request = new ExchangeRequest(requestId, sender, receiver);
    requests.add(request);
    return request;

    
    }

    public void acceptRequest(ExchangeRequest request) {
    request.acceptRequest();
    }

    public void rejectRequest(ExchangeRequest request) {
        request.rejectRequest();
    }

    public ExchangeSession createSession(
        int sessionId, ExchangeRequest request) {

        ExchangeSession session = new ExchangeSession(sessionId, request);
        if (session.getSessionStatus().equals("Scheduled")) sessions.add(session);
        return session;
    }

    public void completeSession(ExchangeSession session) {
        session.completeSession();
    }

    private ArrayList<Rating> ratings = new ArrayList<>();

    public boolean addRating(Rating rating) {
        return rating.addRating(ratings);
    }

    private ArrayList<ExchangeRequest> requests = new ArrayList<>();
    private ArrayList<ExchangeSession> sessions = new ArrayList<>();
    public ArrayList<ExchangeRequest> getRequests() { return new ArrayList<>(requests); }
    public ArrayList<ExchangeSession> getSessions() { return new ArrayList<>(sessions); }
    public ArrayList<Rating> getRatings() { return new ArrayList<>(ratings); }
    public ArrayList<User> findMutualMatches(User user) { return matchingSystem.findMutualMatches(user); }
    public void scheduleSession(ExchangeSession session, String date) { session.scheduleSession(date); }
    public void cancelSession(ExchangeSession session) { session.cancelSession(); }
    public double getAverageRating(User user) { return Rating.calculateAverageRating(ratings, user); }
}
