package comp.persistance.DB;

import comp.model.hibernate.Kid;
import comp.model.*;
import comp.persistance.DB.dataParsers.SQLToEntityParser;
import comp.persistance.JdbcUtils;
import comp.persistance.RegistrationRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class RegistrationDBRepository implements RegistrationRepository {
    private JdbcUtils dbUtils;
    private static final Logger logger= LogManager.getLogger(RegistrationDBRepository.class);
    public RegistrationDBRepository(Properties props){
        logger.info("Initializing RegistrationDBRepository with properties: {} ",props);
        dbUtils=new JdbcUtils(props);
    }


    @Override
    public Iterable<Registration> getRegistrationsByKid(Kid k) {
        List<Registration> registrationList = new ArrayList<>();

        logger.traceEntry("Trying to get all registrations with kid {}", k);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement ps = con.prepareStatement("SELECT * FROM Registrations JOIN Kids K ON Registrations.id_kid = K.id JOIN Challenges ON Registrations.id_challenge = Challenges.id WHERE K.name = ? AND K.cnp = ?")) {
            ps.setString(1, k.getName());
            ps.setString(2, k.getCNP());
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next()) {
                    Registration registration = SQLToEntityParser.convertToRegistration(rs);
                    registrationList.add(registration);
                }
                logger.traceExit(registrationList);
                return registrationList;
            }
        }catch (SQLException e){
            logger.error(e);
            System.out.println("Error DB " + e);
        }
        logger.error("No registrations found!");
        return null;
    }

    @Override
    public Iterable<Registration> getRegistrationsByChallengeLength(ChallengeLength length) {
        List<Registration> registrationList = new ArrayList<>();

        logger.traceEntry("Trying to get all registrations with length {}", length);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement ps = con.prepareStatement("SELECT * FROM Registrations JOIN Kids K ON Registrations.id_kid = K.id JOIN Challenges C ON Registrations.id_challenge = C.id WHERE C.challengeLength = ?")) {
            ps.setString(1, length.toString());
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next()) {
                    Registration registration = SQLToEntityParser.convertToRegistration(rs);
                    registrationList.add(registration);
                }
                logger.traceExit(registrationList);
                return registrationList;
            }
        }catch (SQLException e){
            logger.error(e);
            System.out.println("Error DB " + e);
        }
        logger.error("No registrations found!");
        return null;
    }

    @Override
    public Iterable<Registration> getRegistrationsByAgeGroup(AgeGroup ageGroup) {
        List<Registration> registrationList = new ArrayList<>();

        logger.traceEntry("Trying to get all registrations with age group {}", ageGroup);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement ps = con.prepareStatement("SELECT * FROM Registrations JOIN Kids K ON Registrations.id_kid = K.id JOIN Challenges C ON Registrations.id_challenge = C.id WHERE C.ageGroup = ?")) {
            ps.setString(1, ageGroup.toString());
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next()) {
                    Registration registration = SQLToEntityParser.convertToRegistration(rs);
                    registrationList.add(registration);
                }
                logger.traceExit(registrationList);
                return registrationList;
            }
        }catch (SQLException e){
            logger.error(e);
            System.out.println("Error DB " + e);
        }
        logger.error("No registrations found!");
        return null;
    }

    @Override
    public Iterable<Registration> getRegistrationsLikeKidName(String name) {
        List<Registration> registrationList = new ArrayList<>();

        logger.traceEntry("Trying to get all registrations with kid {}", name);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement ps = con.prepareStatement("SELECT * FROM Registrations JOIN Kids K ON Registrations.id_kid = K.id JOIN Challenges ON Registrations.id_challenge = Challenges.id WHERE K.name LIKE ?")) {
            ps.setString(1, '%' + name + '%');
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next()) {
                    Registration registration = SQLToEntityParser.convertToRegistration(rs);
                    registrationList.add(registration);
                }
                logger.traceExit(registrationList);
                return registrationList;
            }
        }catch (SQLException e){
            logger.error(e);
            System.out.println("Error DB " + e);
        }
        logger.error("No registrations found!");
        return null;
    }

    @Override
    public Iterable<Registration> getRegistrationsByAgeGroupAndLikeName(String name, AgeGroup ageGroup) {
        List<Registration> registrationList = new ArrayList<>();

        logger.traceEntry("Trying to get all registrations with kid {}", name);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement ps = con.prepareStatement("SELECT * FROM Registrations JOIN Kids K ON Registrations.id_kid = K.id JOIN Challenges C ON Registrations.id_challenge = C.id WHERE K.name LIKE ? AND C.ageGroup=?")) {
            ps.setString(1, '%' + name + '%');
            ps.setString(2, ageGroup.toString());
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next()) {
                    Registration registration = SQLToEntityParser.convertToRegistration(rs);
                    registrationList.add(registration);
                }
                logger.traceExit(registrationList);
                return registrationList;
            }
        }catch (SQLException e){
            logger.error(e);
            System.out.println("Error DB " + e);
        }
        logger.error("No registrations found!");
        return null;
    }

    @Override
    public void add(Registration entity) {
        logger.traceEntry("Trying to add registration {}", entity);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement ps = con.prepareStatement("INSERT INTO Registrations(id_kid, id_challenge) VALUES (?,?)")){
            ps.setInt(1, entity.getKid().getId());
            ps.setInt(2, entity.getChallenge().getId());
            int result = ps.executeUpdate();
            logger.trace("Saved {} instances", result);
        }catch(SQLException e){
            logger.error(e);
            System.out.println("Error DB " + e);
        }
    }

    @Override
    public void update(Registration entity) {
        logger.traceEntry("Trying to update registration {}", entity);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement ps = con.prepareStatement("UPDATE Registrations SET id_kid = ?, id_challenge = ? WHERE id_kid = ? AND id_challenge = ?")){
            // new data ids
            ps.setInt(1, entity.getKid().getId());
            ps.setInt(2, entity.getChallenge().getId());
            // old data ids
            ps.setInt(3, entity.getId().getFirst());
            ps.setInt(4, entity.getId().getSecond());
            int result = ps.executeUpdate();
            logger.trace("Updated {} instances", result);
        }catch(SQLException e){
            logger.error(e);
            System.out.println("Error DB " + e);
        }
    }

    @Override
    public void remove(Registration entity) {
        logger.traceEntry("Trying to remove registration {}", entity);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement ps = con.prepareStatement("DELETE FROM Registrations WHERE id_kid = ? AND id_challenge = ?")){
            // old data ids
            ps.setInt(3, entity.getId().getFirst());
            ps.setInt(4, entity.getId().getSecond());
            int result = ps.executeUpdate();
            logger.trace("Removed {} instances", result);
        }catch(SQLException e){
            logger.error(e);
            System.out.println("Error DB " + e);
        }
    }

    @Override
    public Registration getOne(Pair<Integer, Integer> id) {
        logger.traceEntry("Trying to get registration with id {}", id);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement ps = con.prepareStatement("SELECT * FROM Registrations JOIN Kids ON Registrations.id_kid = Kids.id JOIN Challenges ON Registrations.id_challenge = Challenges.id WHERE id_kid = ? AND id_challenge = ?")) {
            ps.setInt(1, id.getFirst());
            ps.setInt(2, id.getSecond());
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next()) {
                    Registration registration = SQLToEntityParser.convertToRegistration(rs);
                    logger.traceExit(registration);
                    return registration;
                }
            }
        }catch (SQLException e){
            logger.error(e);
            System.out.println("Error DB " + e);
        }
        logger.error("No registration found with id {}", id);
        return null;
    }

    @Override
    public Iterable<Registration> getAll() {
        List<Registration> registrationList = new ArrayList<>();

        logger.traceEntry("Trying to get all registrations");
        Connection con = dbUtils.getConnection();
        try(PreparedStatement ps = con.prepareStatement("SELECT * FROM Registrations JOIN Kids ON Registrations.id_kid = Kids.id JOIN Challenges ON Registrations.id_challenge = Challenges.id")) {
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next()) {
                    Registration registration = SQLToEntityParser.convertToRegistration(rs);
                    registrationList.add(registration);
                }
                logger.traceExit(registrationList);
                return registrationList;
            }
        }catch (SQLException e){
            logger.error(e);
            System.out.println("Error DB " + e);
        }
        logger.error("No registrations found!");
        return null;
    }
}
