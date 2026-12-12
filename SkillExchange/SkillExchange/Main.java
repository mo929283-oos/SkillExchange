public class Main {
    public static void main(String[] args) {
        System.out.println("========== Skill Exchange Platform ==========\n");

        // 1. Create Users
        User ahmed = new User(1, "Ahmed", "ahmed@gmail.com");
        User omar = new User(2, "Omar", "omar@gmail.com");
        UserManager userManager = new UserManager();
        userManager.register(ahmed);
        userManager.register(omar);
        System.out.println("Users Registered Successfully!\n");

        // 2. Add Teaching Skills
        ahmed.addTeachingSkill("Graphic Design");
        omar.addTeachingSkill("Java");

        // 3. Add Learning Skills
        ahmed.addLearningSkill("Java");
        omar.addLearningSkill("Graphic Design");

        ahmed.displayTeachingSkills();
        System.out.println();
        ahmed.displayLearningSkills();
        System.out.println();
        omar.displayTeachingSkills();
        System.out.println();
        omar.displayLearningSkills();

        // 4. Find Matching Users
        System.out.println("\n========== Matching Results ==========\n");
        MatchingSystem matching = new MatchingSystem();
        for (User user : userManager.getUsers()) matching.addUser(user);
        matching.findMatches(ahmed);

        // 5. Send Exchange Request
        System.out.println("\n========== Exchange Request ==========\n");
        ExchangeRequest request = new ExchangeRequest(1, ahmed, omar);
        request.sendRequest();
        System.out.println();

        // 6. Accept Request
        request.accept();

        // 7. Create Exchange Session
        System.out.println("\n========== Exchange Session ==========\n");
        ExchangeSession session = new ExchangeSession(1, request);
        session.scheduleSession("2026-12-15");
        session.createSession();
        System.out.println();

        // 8. Complete Session
        session.complete();

        // 9. Add Rating and Review
        System.out.println("\n========== Rating & Review ==========\n");
        Rating rating = new Rating(1, session, ahmed, omar, 5,
                "Great experience! I learned a lot.");
        rating.addRating();
        rating.displayRating();

        System.out.println("\n==============================================");
        System.out.println("Thank you for using Skill Exchange Platform!");
    }
}
