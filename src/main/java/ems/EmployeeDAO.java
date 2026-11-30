package ems;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class EmployeeDAO {

    public void listAll() throws SQLException {
        String sql = "SELECT employee_id, full_name, job_title, department, manager, salary "
                   + "FROM v_employee_details ORDER BY employee_id";

        try (Connection conn = DB.connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.printf("%-4s %-20s %-18s %-16s %-16s %10s%n",
                    "ID", "Name", "Job", "Department", "Manager", "Salary");
            System.out.println("-".repeat(90));

            while (rs.next()) {
                String manager = rs.getString("manager");
                if (manager == null) manager = "-";

                System.out.printf("%-4d %-20s %-18s %-16s %-16s %10.2f%n",
                        rs.getInt("employee_id"),
                        rs.getString("full_name"),
                        rs.getString("job_title"),
                        rs.getString("department"),
                        manager,
                        rs.getDouble("salary"));
            }
        }
    }
}