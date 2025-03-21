package mpp.service;

import mpp.repository.DB.UserDBRepository;
import mpp.repository.JdbcUtils;
import mpp.utils.exceptions.NoUserFoundException;

import java.util.Properties;

public class UserService {
    private UserDBRepository userDBRepository;
    private Properties dbprops;

    public UserService(Properties dbprops) {
        this.dbprops = dbprops;
        userDBRepository = new UserDBRepository(dbprops);
    }

    public Properties GetDBProperties() {
        return dbprops;
    }

    public void validateUser(String username, String password) {
        if (userDBRepository.findByUsernameAndPassword(username, password) == null) {
            throw new NoUserFoundException("Invalid username or password");
        }
    }
}
