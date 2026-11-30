package ems;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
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

    // Returns the salary of one employee, or null if the ID does not exist
    private Double getSalary(Connection conn, int id) throws SQLException {
        String sql = "SELECT salary FROM employees WHERE employee_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
                return null;
            }
        }
    }

    public void giveRaise(int id, double percent) throws SQLException {
        try (Connection conn = DB.connect()) {
            Double before = getSalary(conn, id);
            if (before == null) {
                System.out.println("No employee with ID " + id);
                return;
            }

            try (CallableStatement cs = conn.prepareCall("{CALL sp_give_raise(?, ?)}")) {
                cs.setInt(1, id);
                cs.setDouble(2, percent);
                cs.execute();
            }

            Double after = getSalary(conn, id);
            if (after.equals(before)) {
                System.out.println("Salary unchanged (the employee may not be ACTIVE).");
            } else {
                System.out.printf("Salary changed from %.2f to %.2f%n", before, after);
            }
        }
    }
}