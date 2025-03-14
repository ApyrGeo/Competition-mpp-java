package mpp.repository.DB;

import mpp.domain.User;
import mpp.repository.Repository;

public interface UserRepository extends Repository<Integer, User> {
    User findByUsernameAndPassword(String username, String password);
}
