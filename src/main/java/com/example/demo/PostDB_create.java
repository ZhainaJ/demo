package com.example.demo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;

public class PostDB_create {

    // CREATE
    public static void createPost(String content, int likes, int userId) {
        String sql = "INSERT INTO posts_socialmedia(content, likes, user_id) VALUES (?, ?, ?)";

        try (
                Connection conn = db_connection_class.connect();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, content);
            ps.setInt(2, likes);
            ps.setInt(3, userId);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // READ (SORTED BY LIKES)
    public static void readPostsSortedByLikes() {
        String sql = "SELECT * FROM posts_socialmedia ORDER BY likes DESC";

        try (
                Connection conn = db_connection_class.connect();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)
        ) {
            while (rs.next()) {
                System.out.println(
                        rs.getInt("id") + " | " +
                                rs.getString("content") + " | " +
                                rs.getInt("likes") + " | userId=" +
                                rs.getInt("user_id")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // UPDATE
    public static void updatePostLikes(int id, int likes) {
        String sql = "UPDATE posts_socialmedia SET likes = ? WHERE id = ?";

        try (
                Connection conn = db_connection_class.connect();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, likes);
            ps.setInt(2, id);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // DELETE
    public static void deletePost(int id) {
        String sql = "DELETE FROM posts_socialmedia WHERE id = ?";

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