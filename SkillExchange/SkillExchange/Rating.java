import java.util.ArrayList;

// Member 5
public class Rating {
    private static ArrayList<Rating> ratings = new ArrayList<>();

    private int ratingId;
    private User reviewer;
    private User reviewee;
    private ExchangeSession session;
    private int score;
    private String review;

    public Rating(int ratingId, ExchangeSession session, User reviewer,
                  User reviewee, int score, String review) {
        if (!session.getStatus().equals("Completed")) {
            throw new IllegalStateException("You can rate only after the session is completed.");
        }
        User a = session.getRequest().getSender();
        User b = session.getRequest().getReceiver();
        if (!((reviewer == a && reviewee == b) || (reviewer == b && reviewee == a))) {
            throw new IllegalArgumentException("Only the two participants can rate each other.");
        }
        this.ratingId = ratingId;
        this.session = session;
        this.reviewer = reviewer;
        this.reviewee = reviewee;
        updateRating(score, review);
    }

    public void addRating() {
        for (Rating r : ratings) {
            if (r.session == session && r.reviewer == reviewer) {
                throw new IllegalStateException("You already rated this session.");
            }
        }
        ratings.add(this);
    }

    public void updateRating(int score, String review) {
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Score must be from 1 to 5.");
        }
        this.score = score;
        this.review = review;
    }

    public void displayRating() {
        System.out.println("Rating: " + score + "/5");
        System.out.println("Review: " + review);
    }

    public static double calculateAverageRating(User user) {
        int total = 0;
        int count = 0;
        for (Rating r : ratings) {
            if (r.reviewee == user) {
                total += r.score;
                count++;
            }
        }
        return count == 0 ? 0 : (double) total / count;
    }

    public int getRatingId() { return ratingId; }
}
