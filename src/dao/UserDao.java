package dao;

import model.Passenger;
import model.User;

public interface UserDao {
    User findByEmail(String email);
    boolean registerCustomer(User user, Passenger passenger);
}
