// Member 4
public class ExchangeSession {
    private int sessionId;
    private ExchangeRequest request;
    private String status;
    private String sessionDate = "Not set";

    public ExchangeSession(int sessionId, ExchangeRequest request) {
        if (!request.getRequestStatus().equals("Accepted")) {
            throw new IllegalStateException("The request must be accepted first.");
        }
        this.sessionId = sessionId;
        this.request = request;
        this.status = "Scheduled";
    }

    public void createSession() {
        System.out.println("Session Created Successfully!");
        System.out.println("Session Status: " + status);
    }

    public void scheduleSession(String date) {
        requireScheduled();
        sessionDate = date;
    }

    public void complete() { completeSession(); }
    public void cancel() { cancelSession(); }

    public void completeSession() {
        requireScheduled();
        status = "Completed";
        System.out.println("Session Completed Successfully!");
        System.out.println("Session Status: " + status);
    }

    public void cancelSession() {
        requireScheduled();
        status = "Cancelled";
        System.out.println("Session Cancelled.");
        System.out.println("Session Status: " + status);
    }

    private void requireScheduled() {
        if (!status.equals("Scheduled")) {
            throw new IllegalStateException("Session is already " + status + ".");
        }
    }

    public void displaySession() {
        System.out.println("Session #" + sessionId + " | Date: " + sessionDate
                + " | Status: " + status);
    }

    public int getSessionId() { return sessionId; }
    public String getStatus() { return status; }
    public ExchangeRequest getRequest() { return request; }
}
