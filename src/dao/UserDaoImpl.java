package dao;

import model.*;
import util.DBConnection;

import java.sql.*;

public class UserDaoImpl implements UserDao {
    @Override
    public User findByEmail(String email) {

        String sql = "SELECT * FROM users WHERE email = ? ";

        try(Connection connection = DBConnection.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email);

            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    return mapRow(rs);
                }
            }
        }
        catch(SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public boolean registerCustomer(User user, Passenger passenger) {
        return false;
    }

    private User mapRow(ResultSet rs) throws SQLException{
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setUserRoleType(Role.valueOf(rs.getString("user_role_type")));

        return u;
    }
}
