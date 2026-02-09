package com.example.demo;
import org.springframework.stereotype.Repository;
import java.sql.*;

@Repository
public class UserRepository {

    public User findById(int id) {

        String sql = "SELECT * FROM users_socialmedia WHERE id = ?";

        try (
                Connection conn = db_connection_class.connect();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getInt("age")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public void save(User user) {

        String sql = "INSERT INTO users_socialmedia (username, email, age) VALUES (?, ?, ?)";

        try (
                Connection conn = db_connection_class.connect();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setInt(3, user.getAge());

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void update(int id, User user) {

        String sql = "UPDATE users_socialmedia SET username=?, email=?, age=? WHERE id=?";

        try (
                Connection conn = db_connection_class.connect();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setInt(3, user.getAge());
            ps.setInt(4, id);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void delete(int id) {

        String sql = "DELETE FROM users_socialmedia WHERE id=?";

        try (
                Connection conn = db_connection_class.connect();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}