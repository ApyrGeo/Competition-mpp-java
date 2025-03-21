package mpp.repository.DB;

import mpp.domain.Kid;
import mpp.repository.DB.dataParsers.SQLToEntityParser;
import mpp.repository.JdbcUtils;
import mpp.repository.KidRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class KidDBRepository implements KidRepository {
    private JdbcUtils dbUtils;
    private static final Logger logger= LogManager.getLogger(KidDBRepository.class);

    public KidDBRepository(Properties props){
        logger.info("Initializing SortingTaskRepository with properties: {} ",props);
        dbUtils=new JdbcUtils(props);
    }

    @Override
        public Kid findKidByName(String name) {
            logger.traceEntry("finding kid with name {}", name);
            Connection con = dbUtils.getConnection();
            try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Kids WHERE name = ?")) {
                preStmt.setString(1, name);
                try (ResultSet result = preStmt.executeQuery()) {
                    if (result.next()) {
                        Kid kid = SQLToEntityParser.convertToKid(result);
                        logger.traceExit(kid);
                        return kid;
                    }
                }
            } catch (SQLException ex) {
                logger.error(ex);
                System.out.println("Error DB " + ex);
            }
            logger.traceExit("No kid found!");
            return null;
        }

    @Override
    public Kid findKidByNameAndCNP(String name, String CNP) {
        logger.traceEntry("finding kid with name {}", name);
        Connection con = dbUtils.getConnection();
        try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Kids WHERE name = ? AND CNP = ?")) {
            preStmt.setString(1, name);
            preStmt.setString(2, CNP);
            try (ResultSet result = preStmt.executeQuery()) {
                if (result.next()) {
                    Kid kid = SQLToEntityParser.convertToKid(result);
                    logger.traceExit(kid);
                    return kid;
                }
            }
        } catch (SQLException ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        logger.traceExit("No kid found!");
        return null;
    }

    @Override
        public void add(Kid entity) {
            logger.traceEntry("Adding kid {}", entity);
            Connection con = dbUtils.getConnection();
            try (PreparedStatement preStmt = con.prepareStatement("INSERT INTO Kids(CNP, name) VALUES (?, ?)")) {
                preStmt.setString(1, entity.getCNP());
                preStmt.setString(2, entity.getName());
                int result = preStmt.executeUpdate();
                logger.trace("Saved {} instances", result);
            } catch (SQLException ex) {
                logger.error(ex);
                System.out.println("Error DB " + ex);
            }
        }

        @Override
        public void update(Kid entity) {
            logger.traceEntry("Updating kid with id {} with {}", entity.getId(), entity);
            Connection con = dbUtils.getConnection();
            try (PreparedStatement preStmt = con.prepareStatement("UPDATE Kids SET CNP = ?, name = ? WHERE id = ?")) {
                preStmt.setString(1, entity.getCNP());
                preStmt.setString(2, entity.getName());
                preStmt.setInt(3, entity.getId());
                int result = preStmt.executeUpdate();
                logger.trace("Updated {} instances", result);
            } catch (SQLException ex) {
                logger.error(ex);
                System.out.println("Error DB " + ex);
            }
        }

        @Override
        public void remove(Kid entity) {
            logger.traceEntry("Removing kid {}", entity);
            Connection con = dbUtils.getConnection();
            try (PreparedStatement preStmt = con.prepareStatement("DELETE FROM Kids WHERE id = ?")) {
                preStmt.setInt(1, entity.getId());
                int result = preStmt.executeUpdate();
                logger.trace("Deleted {} instances", result);
            } catch (SQLException ex) {
                logger.error(ex);
                System.out.println("Error DB " + ex);
            }
        }

        @Override
        public Kid getOne(Integer integer) {
            logger.traceEntry("Getting kid with id {}", integer);
            Connection con = dbUtils.getConnection();
            try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Kids WHERE id = ?")) {
                preStmt.setInt(1, integer);
                try (ResultSet result = preStmt.executeQuery()) {
                    if (result.next()) {
                        Kid kid = SQLToEntityParser.convertToKid(result);
                        logger.traceExit(kid);
                        return kid;
                    }
                }
            } catch (SQLException ex) {
                logger.error(ex);
                System.out.println("Error DB " + ex);
            }
            logger.error("No kid found!");
            return null;
        }

        @Override
        public Iterable<Kid> getAll() {
            List<Kid> kids = new ArrayList<>();

            logger.traceEntry("Getting all kids");
            Connection con = dbUtils.getConnection();
            try (PreparedStatement preStmt = con.prepareStatement("SELECT * FROM Kids")) {
                try (ResultSet result = preStmt.executeQuery()) {
                    while (result.next()) {
                        Kid kid = SQLToEntityParser.convertToKid(result);
                        kids.add(kid);
                    }
                    logger.traceExit(kids);
                    return kids;
                }
            } catch (SQLException ex) {
                logger.error(ex);
                System.out.println("Error DB " + ex);
            }
            logger.error("No kids found!");
            return null;
        }
}
