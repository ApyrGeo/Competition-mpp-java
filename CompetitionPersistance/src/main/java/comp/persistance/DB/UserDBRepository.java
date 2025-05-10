package comp.persistance.DB;

import comp.model.hibernate.User;
import comp.persistance.DB.dataParsers.SQLToEntityParser;
import comp.persistance.JdbcUtils;
import comp.persistance.UserRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class UserDBRepository implements UserRepository {
    private JdbcUtils dbUtils;

    private static final Logger logger= LogManager.getLogger(UserDBRepository.class);

    public UserDBRepository(Properties props){
        logger.info("Initializing SortingTaskRepository with properties: {} ",props);
        dbUtils=new JdbcUtils(props);
    }

    @Override
    public User findByUsernameAndPassword(String username, String password) {
        logger.traceEntry("finding user with username {} and password {}", username, password);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Users WHERE username = ? AND password = ?")) {
            preStmt.setString(1, username);
            preStmt.setString(2, password);
            try (ResultSet result = preStmt.executeQuery()) {
                if (result.next()) {
                    User user = SQLToEntityParser.convertToUser(result);
                    logger.traceExit(user);
                    return user;
                }
            }
        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        logger.traceExit("No user found!");
        return null;
    }


    @Override
    public void add(User entity) {
        logger.traceEntry("Adding user {}", entity);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement preStmt = con.prepareStatement("INSERT INTO Users(username, password) VALUES (?, ?)")){
            preStmt.setString(1, entity.getUsername());
            preStmt.setString(2, entity.getPassword());
            int result = preStmt.executeUpdate();

            logger.trace("Saved {} instances", result);

        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
    }

    @Override
    public void update(User entity) {
        logger.traceEntry("Updating user with id {} with {}", entity.getId(), entity);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement preStmt = con.prepareStatement("UPDATE Users SET username = ?, password = ? WHERE id = ?")){
            preStmt.setString(1, entity.getUsername());
            preStmt.setString(2, entity.getPassword());
            preStmt.setInt(3, entity.getId());
            int result = preStmt.executeUpdate();
            logger.trace("Updated {} instances", result);
        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
    }

    @Override
    public void remove(User entity) {
        logger.traceEntry("Removing user {}", entity);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement preStmt = con.prepareStatement("DELETE FROM Users WHERE id = ?")){
            preStmt.setInt(1, entity.getId());
            int result = preStmt.executeUpdate();
            logger.trace("Deleted {} instances", result);
        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
    }

    @Override
    public User getOne(Integer integer) {
        logger.traceEntry("Getting user with id {}", integer);
        Connection con = dbUtils.getConnection();
        try(PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Users WHERE id = ?")){
            preStmt.setInt(1, integer);
            try(ResultSet result = preStmt.executeQuery()){
                if(result.next()){
                    User user = SQLToEntityParser.convertToUser(result);
                    logger.traceExit(user);
                    return user;
                }
            }
        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        logger.error("No user found!");
        return null;
    }

    @Override
    public Iterable<User> getAll() {
        List<User> users = new ArrayList<>();

        logger.traceEntry("Getting all users");
        Connection con = dbUtils.getConnection();
        try(PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Users")){
            try(ResultSet result = preStmt.executeQuery()) {
                while(result.next()){
                    User user = SQLToEntityParser.convertToUser(result);
                    users.add(user);
                }
                logger.traceExit(users);
                return users;
            }
        }catch(SQLException ex){
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        logger.error("No users found!");
        return null;
    }
}
