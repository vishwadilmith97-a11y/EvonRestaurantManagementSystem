
package lk.ijse.evon.evonrestaurentmanagementsystem.db;

import java.sql.Connection;
import java.sql.SQLException;

public class DBConnectionTest {

    public static void main(String[] args) {

        try (Connection connection = DBConnection.getConnection()) {

            if (connection != null) {

                System.out.println("Connection Test Successful!");

            } else {

                System.out.println("Connection Test Failed!");

            }

        } catch (SQLException e) {

            e.printStackTrace();

        }
    }
}
