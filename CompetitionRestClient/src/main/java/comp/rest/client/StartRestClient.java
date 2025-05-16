package comp.rest.client;

import comp.model.AgeGroup;
import comp.model.Challenge;
import comp.model.ChallengeLength;
import comp.services.exceptions.ServiceException;

public class StartRestClient {
    private final static ChallengesClient challengesClient = new ChallengesClient();
    public static void main(String[] args) {

        Challenge c = new Challenge(AgeGroup.Group_6_8, ChallengeLength.Length1000);
        c.setId(-1);


        try{
            System.out.println("Adding a new challenge " + c);
            show(() -> {
                Challenge nc = challengesClient.create(c);
                c.setId(nc.getId());
                System.out.println(nc);
            });

            System.out.println("\nPrinting all challenges ...");
            show(() -> {
                Challenge[] res = challengesClient.getAll();
                for (Challenge ch : res) {
                    System.out.println(ch.getId() + ": " + ch.getAgeGroup() + " " + ch.getChallengeLength());
                }
            });
        }catch (ServiceException e){
            System.out.println("Exception ... " + e.getMessage());
        }

        System.out.println("\nInfo for challenge with id=1");
        show(() -> System.out.println(challengesClient.getById(1)));

        System.out.println("\nUpdating challenge with custom id");
        c.setAgeGroup(AgeGroup.Group_9_11);
        show(() -> System.out.println(challengesClient.update(c)));

        System.out.println("\nUpdating challenge with custom id");
        show(() -> challengesClient.delete(c.getId()));

    }
    private static void show(Runnable task) {
        try {
            task.run();
        } catch (ServiceException e) {
            //  LOG.error("Service exception", e);
            System.out.println("Service exception"+ e);
        }
    }
}