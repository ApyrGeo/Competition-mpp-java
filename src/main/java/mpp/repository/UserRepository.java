package mpp.repository;

import mpp.domain.User;

public interface UserRepository extends Repository<Integer, User> {
    User findByUsernameAndPassword(String username, String password);
}
