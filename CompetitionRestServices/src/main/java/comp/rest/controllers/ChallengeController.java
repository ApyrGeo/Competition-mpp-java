package comp.rest.controllers;

import comp.model.AgeGroup;
import comp.model.Challenge;
import comp.model.ChallengeLength;
import comp.persistance.ChallengeRepository;
import comp.persistance.DB.ChallengeDBRepository;
import comp.rest.websockets.notification.CompetitionNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("competition/challenges")
public class ChallengeController {

    @Autowired
    private ChallengeRepository challengeRepository;

    @Autowired
    private CompetitionNotificationService competitionNotificationService;

    @RequestMapping(method = RequestMethod.GET)
    public Iterable<Challenge> getChallenges() {
        System.out.println("Get all challenges ...");
        return challengeRepository.getAll();
    }
    @RequestMapping(method = RequestMethod.GET, params = {"challenge-length", "age-group"})
    public ResponseEntity<?> getChallengesByChallengeLengthAndAgeGroup(@RequestParam("challenge-length") ChallengeLength challengeLength,
                                                                        @RequestParam("age-group") AgeGroup ageGroup) {
        System.out.println("Get challenges with length " + challengeLength + " and age group " + ageGroup + " ...");
        Iterable<Challenge> challenges = challengeRepository.findChallengesByChallengeLengthAndAgeGroup(challengeLength, ageGroup);
        return ResponseEntity.ok(challenges);
    }
    @RequestMapping(method = RequestMethod.GET, params = {"challenge-length"})
    public ResponseEntity<?> getChallengesByChallengeLength(@RequestParam("challenge-length") ChallengeLength challengeLength) {
        System.out.println("Get challenges with length " + challengeLength + " ...");
        Iterable<Challenge> challenges = challengeRepository.findChallengesByChallengeLength(challengeLength);
        return ResponseEntity.ok(challenges);
    }
    @RequestMapping(method = RequestMethod.GET, params = {"age-group"})
    public ResponseEntity<?> getChallengesByAgeGroup(@RequestParam("age-group") AgeGroup ageGroup) {
        System.out.println("Get challenges with age group " + ageGroup + " ...");
        Iterable<Challenge> challenges = challengeRepository.findChallengesByAgeGroup(ageGroup);
        return ResponseEntity.ok(challenges);
    }


    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ResponseEntity<?> getChallengeById(@PathVariable Integer id) {
        System.out.println("Get challenge with id " + id + " ...");
        Challenge c = challengeRepository.getOne(id);
        if (c == null) {
            return ResponseEntity.notFound().build();
        } else {
            return ResponseEntity.ok(c);
        }
    }
    @RequestMapping(method = RequestMethod.POST)
    public ResponseEntity<?> createChallenge(@RequestBody Challenge challenge) {
        System.out.println("Creating challenge ...");
        try {
            Challenge c = ((ChallengeDBRepository) challengeRepository).addAndReturnEntity(challenge);
            notifyAddChange(c);
            return ResponseEntity.status(HttpStatus.CREATED).body(c);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public ResponseEntity<?> updateChallenge(@RequestBody Challenge challenge, @PathVariable Integer id) {
        System.out.println("Updating challenge ...");
        challenge.setId(id);
        try {
            Challenge c = ((ChallengeDBRepository) challengeRepository).updateAndReturnEntity(challenge);
            notifyUpdateChange(c);
            return ResponseEntity.ok(c);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }



    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public ResponseEntity<?> deleteChallenge(@PathVariable Integer id) {
        System.out.println("Deleting challenge with id " + id + " ...");
        try {
            ((ChallengeDBRepository) challengeRepository).removeById(id);
            Challenge c = new Challenge();
            c.setId(id);
            notifyDeleteChange(c);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }



    @RequestMapping(value = "/{id}/age-group", method = RequestMethod.GET)
    public ResponseEntity<?> getChallengeAgeGroup(@PathVariable Integer id) {
        System.out.println("Get age group for challenge with id " + id + " ...");
        Challenge c = challengeRepository.getOne(id);
        if (c == null) {
            return ResponseEntity.notFound().build();
        } else {
            return ResponseEntity.ok(c.getAgeGroup());
        }
    }

    @RequestMapping(value = "/{id}/challenge-length", method = RequestMethod.GET)
    public ResponseEntity<?> getChallengeLength(@PathVariable Integer id) {
        System.out.println("Get challenge length for challenge with id " + id + " ...");
        Challenge c = challengeRepository.getOne(id);
        if (c == null) {
            return ResponseEntity.notFound().build();
        } else {
            return ResponseEntity.ok(c.getChallengeLength());
        }
    }

    private void notifyAddChange(Challenge c) {
        competitionNotificationService.challengeAdded(c);
    }

    private void notifyUpdateChange(Challenge c) {
        competitionNotificationService.challengeUpdated(c);
    }

    private void notifyDeleteChange(Challenge c) {
        competitionNotificationService.challengeDeleted(c);
    }
}
