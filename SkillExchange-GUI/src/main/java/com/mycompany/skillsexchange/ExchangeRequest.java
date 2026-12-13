/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.skillsexchange;

/**
 *
 * @author Eslam
 */
public class ExchangeRequest {

    private int requestId;
    private User sender;
    private User receiver;
    private String status;

    public ExchangeRequest(int requestId, User sender, User receiver) {
        if (sender == null || receiver == null || sender == receiver) {
            throw new IllegalArgumentException("Invalid sender or receiver.");
        }
        this.requestId = requestId;
        this.sender = sender;
        this.receiver = receiver;
        sendRequest();
    }

    public void sendRequest() {
        if (status != null) return;
        status = "Pending";
        System.out.println("\n========== Exchange Request ==========\n");
        System.out.println("Request Sent Successfully!");
        displayRequest();
    }

    public void acceptRequest() {
        if (!status.equals("Pending")) {
            System.out.println("Request cannot be accepted.");
            return;
        }
        status = "Accepted";
        System.out.println("\n" + receiver.getName() + " Accepted the Request!");
        displayRequest();
    }

    public void rejectRequest() {
        if (!status.equals("Pending")) {
            System.out.println("Request cannot be rejected.");
            return;
        }
        status = "Rejected";
        System.out.println("\n" + receiver.getName() + " Rejected the Request!");
        displayRequest();
    }

    // عشان الـ Main بينادي accept()
    public void accept() {
        acceptRequest();
    }

    public void displayRequest() {
        System.out.println("Request Status: " + status);
    }

    public String getRequestStatus() {
        return status;
    }

    public User getSender() { return sender; }
    public User getReceiver() { return receiver; }
}
