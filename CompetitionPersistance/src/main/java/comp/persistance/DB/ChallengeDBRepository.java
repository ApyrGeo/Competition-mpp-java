package comp.persistance.DB;

import comp.model.*;
import comp.persistance.ChallengeRepository;
import comp.persistance.DB.dataParsers.SQLToEntityParser;
import comp.persistance.JdbcUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;


public class ChallengeDBRepository implements ChallengeRepository {
    private JdbcUtils dbUtils;
    private static final Logger logger= LogManager.getLogger(ChallengeDBRepository.class);

    public ChallengeDBRepository(Properties props) {
        logger.info("Initializing ChallengeDBRepository with properties: {} ", props);
        dbUtils = new JdbcUtils(props);
    }

    @Override
    public Iterable<Challenge> findChallengesByChallengeLengthAndAgeGroup(ChallengeLength challengeLength, AgeGroup ageGroup) {
        logger.traceEntry("finding challenges with length {} and age group {}", challengeLength, ageGroup);
        Connection con = dbUtils.getConnection();
        List<Challenge> challenges = new ArrayList<>();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Challenges WHERE challengeLength = ? AND ageGroup = ?")) {
            preStmt.setString(1, challengeLength.toString());
            preStmt.setString(2, ageGroup.toString());
            try (ResultSet result = preStmt.executeQuery()) {
                while (result.next()) {
                    Challenge challenge = SQLToEntityParser.convertToChallenge(result);
                    challenges.add(challenge);
                }
            }
        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        logger.traceExit(challenges);
        return challenges;
    }

    @Override
    public Iterable<Challenge> findChallengesByChallengeLength(ChallengeLength challengeLength) {
        logger.traceEntry("finding challenges with length {}", challengeLength);
        Connection con = dbUtils.getConnection();
        List<Challenge> challenges = new ArrayList<>();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Challenges WHERE challengeLength = ?")) {
            preStmt.setString(1, challengeLength.toString());
            try (ResultSet result = preStmt.executeQuery()) {
                while (result.next()) {
                    Challenge challenge = SQLToEntityParser.convertToChallenge(result);
                    challenges.add(challenge);
                }
            }
        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        logger.traceExit(challenges);
        return challenges;
    }

    @Override
    public Iterable<Challenge> findChallengesByAgeGroup(AgeGroup ageGroup) {
        logger.traceEntry("finding challenges with age group {}", ageGroup);
        Connection con = dbUtils.getConnection();
        List<Challenge> challenges = new ArrayList<>();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Challenges WHERE ageGroup = ?")) {
            preStmt.setString(1, ageGroup.toString());
            try (ResultSet result = preStmt.executeQuery()) {
                while (result.next()) {
                    Challenge challenge = SQLToEntityParser.convertToChallenge(result);
                    challenges.add(challenge);
                }
            }
        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        logger.traceExit(challenges);
        return challenges;
    }

    @Override
    public void add(Challenge entity) {
        logger.traceEntry("Adding challenge {}", entity);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("INSERT INTO Challenges(ageGroup, challengeLength) VALUES (?, ?)")) {
            preStmt.setString(1, entity.getAgeGroup().toString());
            preStmt.setString(2, entity.getChallengeLength().toString());
            int result = preStmt.executeUpdate();



            logger.trace("Saved {} instances", result);
        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
    }

    public Challenge addAndReturnEntity(Challenge entity){
        logger.traceEntry("Adding challenge {}", entity);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("INSERT INTO Challenges(ageGroup, challengeLength) VALUES (?, ?)", PreparedStatement.RETURN_GENERATED_KEYS)) {
            preStmt.setString(1, entity.getAgeGroup().toString());
            preStmt.setString(2, entity.getChallengeLength().toString());
            int result = preStmt.executeUpdate();
            ResultSet rs = preStmt.getGeneratedKeys();
            if (rs.next()) {
                entity.setId(rs.getInt(1));
            }
            logger.trace("Saved {} instances", result);
        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        return entity;
    }

    @Override
    public void update(Challenge entity) {
        logger.traceEntry("Updating challenge with id {} with {}", entity.getId(), entity);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("UPDATE Challenges SET ageGroup = ?, challengeLength = ? WHERE id = ?")) {
            preStmt.setString(1, entity.getAgeGroup().toString());
            preStmt.setString(2, entity.getChallengeLength().toString());
            preStmt.setInt(3, entity.getId());
            int result = preStmt.executeUpdate();
            logger.trace("Updated {} instances", result);
        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
    }

    @Override
    public void remove(Challenge entity) {
        logger.traceEntry("Removing challenge {}", entity);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("DELETE FROM Challenges WHERE id = ?")) {
            preStmt.setInt(1, entity.getId());
            int result = preStmt.executeUpdate();
            logger.trace("Deleted {} instances", result);
        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
    }

    @Override
    public Challenge getOne(Integer integer) {
        logger.traceEntry("Getting challenge with id {}", integer);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Challenges WHERE id = ?")) {
            preStmt.setInt(1, integer);
            try (ResultSet result = preStmt.executeQuery()) {
                if (result.next()) {
                    Challenge challenge = SQLToEntityParser.convertToChallenge(result);
                    logger.traceExit(challenge);
                    return challenge;
                }
            }
        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        logger.error("No challenge found!");
        return null;
    }

    @Override
    public Iterable<Challenge> getAll() {
        List<Challenge> challenges = new ArrayList<>();

        logger.traceEntry("Getting all challenges");
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Challenges")) {
            try (ResultSet result = preStmt.executeQuery()) {
                while (result.next()) {
                    Challenge challenge = SQLToEntityParser.convertToChallenge(result);
                    challenges.add(challenge);
                }
                logger.traceExit(challenges);
                return challenges;
            }
        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        logger.error("No challenges found!");
        return null;
    }

    public Challenge updateAndReturnEntity(Challenge challenge) {
        logger.traceEntry("Updating challenge with id {} with {}", challenge.getId(), challenge);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("UPDATE Challenges SET ageGroup = ?, challengeLength = ? WHERE id = ?")) {
            preStmt.setString(1, challenge.getAgeGroup().toString());
            preStmt.setString(2, challenge.getChallengeLength().toString());
            preStmt.setInt(3, challenge.getId());
            int result = preStmt.executeUpdate();
            logger.trace("Updated {} instances", result);
        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        return challenge;
    }

    public void removeById(Integer id) {
        logger.traceEntry("Removing challenge with id {}", id);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("DELETE FROM Challenges WHERE id = ?")) {
            preStmt.setInt(1, id);
            int result = preStmt.executeUpdate();
            logger.trace("Deleted {} instances", result);
        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
    }
}
