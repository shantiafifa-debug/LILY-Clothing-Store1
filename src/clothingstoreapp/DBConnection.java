package clothingstoreapp;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    private static final String URL =
        "jdbc:mysql://164.92.253.36:3306/purchasing_storage_and_sales_management_system";

    private static final String USER = "12240848_project_db";
    private static final String PASSWORD = "53694018";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}