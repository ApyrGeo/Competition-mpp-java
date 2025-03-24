package mpp.repository;

import mpp.domain.User;

import java.util.Properties;

public interface UserRepository extends Repository<Integer, User> {
    User findByUsernameAndPassword(String username, String password);
}
