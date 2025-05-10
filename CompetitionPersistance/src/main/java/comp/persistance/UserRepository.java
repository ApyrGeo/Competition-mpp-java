package comp.persistance;


import comp.model.hibernate.User;

public interface UserRepository extends Repository<Integer, User> {
    User findByUsernameAndPassword(String username, String password);
}
