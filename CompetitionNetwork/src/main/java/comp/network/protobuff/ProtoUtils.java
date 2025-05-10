package comp.network.protobuff;


import comp.model.AgeGroup;
import comp.model.Pair;
import comp.network.protobuff.protocol.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProtoUtils {

    public static User getProto(comp.model.hibernate.User user){
        return User.newBuilder()
                .setId(user.getId())
                .setName(user.getUsername())
                .setPassword(user.getPassword())
                .build();
    }

    public static Challenge getProto(comp.model.Challenge challenge){
        return Challenge.newBuilder()
                .setId(challenge.getId())
                .setAgeGroup(convertAgeGroupToProto(challenge.getAgeGroup().toString()))
                .setChallengeLength(convertChallengeLengthToProto(challenge.getChallengeLength().toString()))
                .build();
    }

    public static Kid getProto(comp.model.hibernate.Kid kid){
        return Kid.newBuilder()
                .setId(kid.getId())
                .setName(kid.getName())
                .setCNP(kid.getCNP())
                .build();
    }

    public static Registration getProto(comp.model.Registration reg){
        return Registration.newBuilder()
                .setId(IntPair.newBuilder()
                        .setFirst(reg.getChallenge().getId())
                        .setSecond(reg.getKid().getId())
                        .build())
                .setChallenge(getProto(reg.getChallenge()))
                .setKid(getProto(reg.getKid()))
                .build();
    }

    public static Count getProto(Map.Entry<String, Long> entry){
        return Count.newBuilder()
                .setName(entry.getKey())
                .setCount(entry.getValue().intValue())
                .build();
    }

    private static Challenge.AG convertAgeGroupToProto(String ageGroup) {
        return switch (ageGroup) {
            case "Group_6_8" -> Challenge.AG.Group_6_8;
            case "Group_9_11" -> Challenge.AG.Group_9_11;
            case "Group_12_15" ->  Challenge.AG.Group_12_15;
            default -> throw new IllegalArgumentException("Unknown AgeGroup: " + ageGroup);
        };
    }

    private static  Challenge.CL convertChallengeLengthToProto(String challengeLength) {
        return switch (challengeLength) {
            case "Length50" ->  Challenge.CL.Length50;
            case "Length100" ->  Challenge.CL.Length100;
            case "Length1000" ->  Challenge.CL.Length1000;
            case "Length1500" ->  Challenge.CL.Length1500;
            default -> throw new IllegalArgumentException("Unknown ChallengeLength: " + challengeLength);
        };
    }

    public static comp.model.hibernate.User getFromProto(User user) {
        comp.model.hibernate.User u = new comp.model.hibernate.User(user.getName(), user.getPassword());
        u.setId(user.getId());
        return u;
    }

    public static comp.model.hibernate.Kid getFromProto(Kid kid){
        comp.model.hibernate.Kid k = new comp.model.hibernate.Kid(kid.getCNP(), kid.getName());
        k.setId(kid.getId());
        return k;
    }

    public static comp.model.Challenge getFromProto(Challenge challenge) {
        comp.model.Challenge c = new comp.model.Challenge(
                convertFromProtoAgeGroup(challenge.getAgeGroup()),
                convertFromProtoLength(challenge.getChallengeLength()));
        c.setId(challenge.getId());
        return c;
    }

    public static comp.model.Registration getFromProto(Registration registration) {
        comp.model.Registration r = new comp.model.Registration(
                getFromProto(registration.getChallenge()),
                getFromProto(registration.getKid())
        );
        r.setId(new Pair<>(registration.getId().getFirst(), registration.getId().getSecond()));
        return r;
    }

    public static List<comp.model.Registration> getRegistrationsFromProto(List<Registration> registrationsList) {
        List<comp.model.Registration> to_return = new ArrayList<>();
        for ( Registration reg : registrationsList) {
            to_return.add(getFromProto(reg));
        }

        return to_return;
    }

    public static List<comp.model.Challenge> getChallengesFromProto(List<Challenge> challengesList) {
        List<comp.model.Challenge> to_return = new ArrayList<>();
        for ( Challenge ch : challengesList) {
            to_return.add(getFromProto(ch));

        }
        return to_return;
    }
    public static Map<String, Long> getCountsFromProto(List<Count> countsList) {
        Map<String, Long> to_return = new HashMap<>();
        for ( Count c : countsList) {
            to_return.put(c.getName(), (long) c.getCount());
        }
        return to_return;
    }

    private static AgeGroup convertFromProtoAgeGroup(Challenge.AG protoAg) {
        switch (protoAg) {
            case Group_6_8:
                return comp.model.AgeGroup.Group_6_8;
            case Group_9_11:
                return comp.model.AgeGroup.Group_9_11;
            case Group_12_15:
                return comp.model.AgeGroup.Group_12_15;
            default:
                throw new IllegalArgumentException("Unknown AgeGroup: " + protoAg);
        }
    }
    private static comp.model.ChallengeLength convertFromProtoLength( Challenge.CL protoCl) {
        switch (protoCl) {
            case Length50:
                return comp.model.ChallengeLength.Length50;
            case Length100:
                return comp.model.ChallengeLength.Length100;
            case Length1000:
                return comp.model.ChallengeLength.Length1000;
            case Length1500:
                return comp.model.ChallengeLength.Length1500;
            default:
                throw new IllegalArgumentException("Unknown ChallengeLength: " + protoCl);
        }
    }


}
