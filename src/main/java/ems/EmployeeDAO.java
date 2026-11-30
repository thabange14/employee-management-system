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
    
    public void addEmployee(String first, String last, String email, String hireDate,
                            int jobId, int deptId, Integer managerId, double salary) throws SQLException {
        String sql = "INSERT INTO employees "
                   + "(first_name, last_name, email, hire_date, job_id, department_id, manager_id, salary) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DB.connect();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, first);
            ps.setString(2, last);
            ps.setString(3, email);
            ps.setDate(4, java.sql.Date.valueOf(hireDate));
            ps.setInt(5, jobId);
            ps.setInt(6, deptId);
            if (managerId == null) {
                ps.setNull(7, java.sql.Types.INTEGER);
            } else {
                ps.setInt(7, managerId);
            }
            ps.setDouble(8, salary);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    System.out.println("Employee added with ID " + keys.getInt(1));
                }
            }
        }
    }
    
    public void departmentSummary() throws SQLException {
        String sql = "SELECT d.name AS department, "
                   + "COUNT(e.employee_id) AS headcount, "
                   + "COALESCE(ROUND(AVG(e.salary), 2), 0) AS avg_salary, "
                   + "COALESCE(SUM(e.salary), 0) AS total_cost "
                   + "FROM departments d "
                   + "LEFT JOIN employees e ON e.department_id = d.department_id "
                   + "GROUP BY d.department_id, d.name "
                   + "ORDER BY headcount DESC";

        try (Connection conn = DB.connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.printf("%-18s %9s %12s %14s%n",
                    "Department", "Headcount", "Avg Salary", "Total Cost");
            System.out.println("-".repeat(56));

            while (rs.next()) {
                System.out.printf("%-18s %9d %12.2f %14.2f%n",
                        rs.getString("department"),
                        rs.getInt("headcount"),
                        rs.getDouble("avg_salary"),
                        rs.getDouble("total_cost"));
            }
        }
    }
    
    public void listPendingLeave() throws SQLException {
        String sql = "SELECT l.leave_id, CONCAT(e.first_name, ' ', e.last_name) AS employee, "
                   + "l.leave_type, l.start_date, l.end_date, "
                   + "DATEDIFF(l.end_date, l.start_date) + 1 AS days, l.reason "
                   + "FROM leave_requests l "
                   + "JOIN employees e ON e.employee_id = l.employee_id "
                   + "WHERE l.status = 'PENDING' "
                   + "ORDER BY l.start_date";

        try (Connection conn = DB.connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.printf("%-4s %-20s %-10s %-12s %-12s %5s  %s%n",
                    "ID", "Employee", "Type", "Start", "End", "Days", "Reason");
            System.out.println("-".repeat(85));

            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("%-4d %-20s %-10s %-12s %-12s %5d  %s%n",
                        rs.getInt("leave_id"),
                        rs.getString("employee"),
                        rs.getString("leave_type"),
                        rs.getDate("start_date"),
                        rs.getDate("end_date"),
                        rs.getInt("days"),
                        rs.getString("reason"));
            }
            if (!any) {
                System.out.println("No pending leave requests.");
            }
        }
    }

    public void reviewLeave(int leaveId, String decision) throws SQLException {
        try (Connection conn = DB.connect();
             CallableStatement cs = conn.prepareCall("{CALL sp_review_leave(?, ?)}")) {
            cs.setInt(1, leaveId);
            cs.setString(2, decision);
            cs.execute();
            System.out.println("Leave request " + leaveId + " is now " + decision + ".");
        }
    }
    
    public void terminateEmployee(int id) throws SQLException {
        try (Connection conn = DB.connect()) {
            String status = null;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT status FROM employees WHERE employee_id = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) status = rs.getString(1);
                }
            }

            if (status == null) {
                System.out.println("No employee with ID " + id);
                return;
            }
            if (status.equals("TERMINATED")) {
                System.out.println("Employee " + id + " is already terminated.");
                return;
            }

            try (CallableStatement cs = conn.prepareCall("{CALL sp_terminate_employee(?)}")) {
                cs.setInt(1, id);
                cs.execute();
            }
            System.out.println("Employee " + id + " is now TERMINATED.");
        }
    }

    private int countPayslips(Connection conn, java.sql.Date month) throws SQLException {
        String sql = "SELECT COUNT(*) FROM payroll WHERE pay_month = DATE_FORMAT(?, '%Y-%m-01')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, month);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void generatePayroll(String date) throws SQLException {
        java.sql.Date month = java.sql.Date.valueOf(date);

        try (Connection conn = DB.connect()) {
            int before = countPayslips(conn, month);

            try (CallableStatement cs = conn.prepareCall("{CALL sp_generate_payroll(?)}")) {
                cs.setDate(1, month);
                cs.execute();
            }

            int after = countPayslips(conn, month);
            System.out.println((after - before) + " new payslips created ("
                    + after + " in total for " + date.substring(0, 7) + ").");
        }
    }
    
    public void searchByLastName(String text) throws SQLException {
        String sql = "SELECT e.employee_id, CONCAT(e.first_name, ' ', e.last_name) AS full_name, "
                   + "j.title AS job_title, d.name AS department, e.salary, e.status "
                   + "FROM employees e "
                   + "JOIN jobs j ON j.job_id = e.job_id "
                   + "JOIN departments d ON d.department_id = e.department_id "
                   + "WHERE e.last_name LIKE ? "
                   + "ORDER BY e.last_name, e.first_name";

        try (Connection conn = DB.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, text + "%");

            try (ResultSet rs = ps.executeQuery()) {
                boolean any = false;
                while (rs.next()) {
                    if (!any) {
                        System.out.printf("%-4s %-20s %-18s %-16s %10s  %s%n",
                                "ID", "Name", "Job", "Department", "Salary", "Status");
                        System.out.println("-".repeat(80));
                        any = true;
                    }
                    System.out.printf("%-4d %-20s %-18s %-16s %10.2f  %s%n",
                            rs.getInt("employee_id"),
                            rs.getString("full_name"),
                            rs.getString("job_title"),
                            rs.getString("department"),
                            rs.getDouble("salary"),
                            rs.getString("status"));
                }
                if (!any) {
                    System.out.println("No employees found.");
                }
            }
        }
    }
}