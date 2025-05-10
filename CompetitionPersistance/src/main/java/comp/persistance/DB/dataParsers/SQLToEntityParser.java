package comp.persistance.DB.dataParsers;

import comp.model.hibernate.User;
import comp.model.hibernate.Kid;
import comp.model.*;

import java.sql.ResultSet;
import java.sql.SQLException;

public class SQLToEntityParser {
    public static User convertToUser(ResultSet rs){
        try {
            int id = rs.getInt("id");
            String username = rs.getString("username");
            String password = rs.getString("password");
            User user = new User(username, password);
            user.setId(id);
            return user;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Kid convertToKid(ResultSet rs){
        try {
            int id = rs.getInt("id");
            String cnp = rs.getString("CNP");
            String kidName = rs.getString("name");
            Kid kid = new Kid(cnp, kidName);
            kid.setId(id);
            return kid;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Challenge convertToChallenge(ResultSet rs) {
        try {
            int id = rs.getInt("id");
            AgeGroup ageGroup = AgeGroup.valueOf(rs.getString("ageGroup"));
            ChallengeLength challengeLength = ChallengeLength.valueOf(rs.getString("challengeLength"));
            Challenge challenge = new Challenge(ageGroup, challengeLength);
            challenge.setId(id);
            return challenge;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Registration convertToRegistration(ResultSet rs) {
        try{
            Integer id1 = rs.getInt("id_kid");
            Integer id2 = rs.getInt("id_challenge");

            Kid kid = convertToKid(rs);
            assert kid != null;
            kid.setId(id1);
            Challenge challenge = convertToChallenge(rs);
            assert challenge != null;
            challenge.setId(id2);
            Registration registration = new Registration(challenge, kid);
            registration.setId(new Pair<>(id1, id2));

            return registration;

        }catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
