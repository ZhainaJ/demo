package com.example.demo;
import java.sql.Connection;
import java.sql.DriverManager;

public class db_connection_class {
    public static Connection connect() {
        try {
            return DriverManager.getConnection(
                    "jdbc:postgresql://localhost:5433/socialmedia_db_OPP",
                    "postgres",
                    "199696zh"
            );

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

