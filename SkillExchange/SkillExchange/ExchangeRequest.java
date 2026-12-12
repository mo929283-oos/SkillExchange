// Member 4
public class ExchangeRequest {
    private int requestId;
    private User sender;
    private User receiver;
    private String status = "Pending";

    public ExchangeRequest(int requestId, User sender, User receiver) {
        if (sender == receiver) {
            throw new IllegalArgumentException("You cannot send a request to yourself.");
        }
        this.requestId = requestId;
        this.sender = sender;
        this.receiver = receiver;
    }

    public void sendRequest() {
        System.out.println("Request Sent Successfully!");
        System.out.println("Request Status: " + status);
    }

    public void accept() { acceptRequest(); }
    public void reject() { rejectRequest(); }

    public void acceptRequest() {
        changeStatus("Accepted");
        System.out.println(receiver.getName() + " Accepted the Request!");
        System.out.println("Request Status: " + status);
    }

    public void rejectRequest() {
        changeStatus("Rejected");
        System.out.println(receiver.getName() + " Rejected the Request.");
        System.out.println("Request Status: " + status);
    }

    private void changeStatus(String newStatus) {
        if (!status.equals("Pending")) {
            throw new IllegalStateException("Request is already " + status + ".");
        }
        status = newStatus;
    }

    public void displayRequest() {
        System.out.println("Request #" + requestId + ": " + sender.getName()
                + " -> " + receiver.getName() + " (" + status + ")");
    }

    public String getRequestStatus() { return status; }
    public int getRequestId() { return requestId; }
    public User getSender() { return sender; }
    public User getReceiver() { return receiver; }
}
