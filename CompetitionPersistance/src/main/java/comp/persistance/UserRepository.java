package comp.persistance;


import comp.model.User;

public interface UserRepository extends Repository<Integer, User> {
    User findByUsernameAndPassword(String username, String password);
}
