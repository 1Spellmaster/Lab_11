package lab11;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try (Connection connection = new DatabaseConnection("db.properties").getConnection()) {
            System.out.println("З'єднання з базою даних встановлено.");

            while (true) {
                System.out.println();
                System.out.println("1 — список усіх співробітників");
                System.out.println("2 — список усіх завдань");
                System.out.println("3 — співробітники відділу");
                System.out.println("4 — додати завдання співробітнику");
                System.out.println("5 — завдання співробітника");
                System.out.println("6 — видалити співробітника");
                System.out.println("0 — вихід");
                System.out.print("Ваш вибір: ");
                String choice = scanner.nextLine().trim();

                try {
                    switch (choice) {
                        case "1" -> printAllEmployees(connection);
                        case "2" -> printAllTasks(connection);
                        case "3" -> printDepartmentEmployees(connection, readNumber(scanner, "Введіть номер відділу: "));
                        case "4" -> addTask(connection, scanner);
                        case "5" -> printEmployeeTasks(connection, readNumber(scanner, "Введіть номер співробітника: "));
                        case "6" -> deleteEmployee(connection, readNumber(scanner, "Введіть номер співробітника: "));
                        case "0" -> {
                            return;
                        }
                        default -> System.out.println("Невідомий пункт меню.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Потрібно ввести ціле число.");
                } catch (SQLException e) {
                    System.out.println("Помилка бази даних: " + e.getMessage());
                }
            }
        } catch (IOException | SQLException e) {
            System.out.println("Не вдалося підключитися до бази даних: " + e.getMessage());
        }
    }

    // 1. Отримати список всіх співробітників
    static void printAllEmployees(Connection connection) throws SQLException {
        String sql = "SELECT e.employee_id, e.last_name, e.first_name, e.position, d.name "
                + "FROM employees e JOIN departments d ON d.department_id = e.department_id "
                + "ORDER BY e.employee_id";
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            System.out.println("Усі співробітники:");
            while (rs.next()) {
                System.out.printf("  %d. %s %s, посада: %s, відділ: %s%n",
                        rs.getInt(1), rs.getString(2), rs.getString(3), position(rs.getString(4)), rs.getString(5));
            }
        }
    }

    // 2. Отримати список всіх завдань
    static void printAllTasks(Connection connection) throws SQLException {
        String sql = "SELECT t.task_id, t.description, e.employee_id, e.last_name, e.first_name "
                + "FROM tasks t JOIN employees e ON e.employee_id = t.employee_id "
                + "ORDER BY t.task_id";
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            System.out.println("Усі завдання:");
            while (rs.next()) {
                System.out.printf("  %d. %s — виконавець: %s %s (№ %d)%n",
                        rs.getInt(1), rs.getString(2), rs.getString(4), rs.getString(5), rs.getInt(3));
            }
        }
    }

    // 3. Отримати список співробітників зазначеного відділу
    static void printDepartmentEmployees(Connection connection, int departmentId) throws SQLException {
        String departmentName;
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT name FROM departments WHERE department_id = ?")) {
            statement.setInt(1, departmentId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Відділ № " + departmentId + " не знайдено.");
                    return;
                }
                departmentName = rs.getString(1);
            }
        }

        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT employee_id, last_name, first_name, position FROM employees "
                        + "WHERE department_id = ? ORDER BY employee_id")) {
            statement.setInt(1, departmentId);
            try (ResultSet rs = statement.executeQuery()) {
                System.out.println("Співробітники відділу «" + departmentName + "»:");
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.printf("  %d. %s %s, посада: %s%n",
                            rs.getInt(1), rs.getString(2), rs.getString(3), position(rs.getString(4)));
                }
                if (!found) {
                    System.out.println("  у відділі немає співробітників");
                }
            }
        }
    }

    // 4. Додати завдання для деякого співробітника
    static void addTask(Connection connection, Scanner scanner) throws SQLException {
        int employeeId = readNumber(scanner, "Введіть номер співробітника: ");
        String name = findEmployee(connection, employeeId);
        if (name == null) {
            System.out.println("Співробітника № " + employeeId + " не знайдено.");
            return;
        }
        System.out.print("Введіть опис завдання: ");
        String description = scanner.nextLine().trim();
        if (description.isEmpty() || description.length() > 50) {
            System.out.println("Опис завдання має містити від 1 до 50 символів.");
            return;
        }

        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO tasks (description, employee_id) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, description);
            statement.setInt(2, employeeId);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                System.out.println("Завдання № " + keys.getInt(1) + " додано для співробітника " + name + ".");
            }
        }
    }

    // 5. Для зазначеного співробітника отримати список його завдань
    static void printEmployeeTasks(Connection connection, int employeeId) throws SQLException {
        String name = findEmployee(connection, employeeId);
        if (name == null) {
            System.out.println("Співробітника № " + employeeId + " не знайдено.");
            return;
        }

        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT task_id, description FROM tasks WHERE employee_id = ? ORDER BY task_id")) {
            statement.setInt(1, employeeId);
            try (ResultSet rs = statement.executeQuery()) {
                System.out.println("Завдання співробітника " + name + ":");
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.printf("  %d. %s%n", rs.getInt(1), rs.getString(2));
                }
                if (!found) {
                    System.out.println("  завдань немає");
                }
            }
        }
    }

    // 6. Видалити співробітника (його завдання видаляються каскадно)
    static void deleteEmployee(Connection connection, int employeeId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM employees WHERE employee_id = ?")) {
            statement.setInt(1, employeeId);
            if (statement.executeUpdate() == 0) {
                System.out.println("Співробітника № " + employeeId + " не знайдено.");
            } else {
                System.out.println("Співробітника № " + employeeId + " видалено разом з його завданнями.");
            }
        }
    }

    // Повертає прізвище та ім'я співробітника або null, якщо його немає
    static String findEmployee(Connection connection, int employeeId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT last_name, first_name FROM employees WHERE employee_id = ?")) {
            statement.setInt(1, employeeId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getString(1) + " " + rs.getString(2) : null;
            }
        }
    }

    static int readNumber(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(scanner.nextLine().trim());
    }

    static String position(String position) {
        return position == null ? "не вказано" : position;
    }
}
