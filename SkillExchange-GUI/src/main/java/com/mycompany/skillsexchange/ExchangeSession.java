/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.skillsexchange;

/**
 *
 * @author Eslam
 */
public class ExchangeSession {

    private int sessionId;
    private ExchangeRequest request;
    private String status;
    private String sessionDate;

    public ExchangeSession(int sessionId, ExchangeRequest request) {
        this.sessionId = sessionId;
        this.request = request;
        this.status = "Not Created";
        this.sessionDate = "Not Set";
        createSession();
    }

    public void createSession() {
        if (!status.equals("Not Created")) return;
        System.out.println("\n========== Exchange Session ==========\n");
        if (!request.getRequestStatus().equals("Accepted")) {
            System.out.println("Cannot create session: request not accepted.");
            return;
        }
        status = "Scheduled";
        System.out.println("Session Created Successfully!");
        displaySession();
    }

    public void scheduleSession(String date) {
        if (!status.equals("Scheduled")) {
            System.out.println("Session cannot be scheduled.");
            return;
        }
        sessionDate = date;
        System.out.println("Session Date: " + sessionDate);
    }

    public void completeSession() {
        if (!status.equals("Scheduled")) {
            System.out.println("Session cannot be completed.");
            return;
        }
        status = "Completed";
        System.out.println("\nSession Completed Successfully!");
        displaySession();
    }

    public void cancelSession() {
        if (!status.equals("Scheduled")) {
            System.out.println("Session cannot be cancelled.");
            return;
        }
        status = "Cancelled";
        System.out.println("\nSession Cancelled!");
        displaySession();
    }

    // عشان الـ Main بينادي complete()
    public void complete() {
        completeSession();
    }

    public void displaySession() {
        System.out.println("Session Status: " + status);
    }

    public ExchangeRequest getRequest() { return request; }
    public String getSessionDate() { return sessionDate; }
    public String getSessionStatus() { return status; }
}
