package cm.isj.supergest.dao;

import cm.isj.supergest.model.User;

import java.util.Optional;

public interface UserDao {

    Optional<User> findByUsername(String username);
}
