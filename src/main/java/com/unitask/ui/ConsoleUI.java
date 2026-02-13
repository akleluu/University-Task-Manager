package com.unitask.ui;

import com.unitask.model.Task;
import com.unitask.model.Course;
import com.unitask.model.User;
import com.unitask.service.AuthService;
import com.unitask.service.CourseService;
import com.unitask.service.TaskService;

import java.util.List;
import java.util.Scanner;

import java.util.Map;
import java.util.HashMap;

public class ConsoleUI {
    private final Scanner sc = new Scanner(System.in);
    private final AuthService auth = new AuthService();
    private final TaskService taskService = new TaskService();
    private final CourseService courseService = new CourseService();


    private User currentUser = null;

    private static final int W_ID = 4;
    private static final int W_STATUS = 11;
    private static final int W_COURSE = 14;
    private static final int W_PR = 8;
    private static final int W_DUE = 10;
    private static final int W_TITLE = 20;
    private static final int W_DESC = 28;

    public void run() {
        while (true) {
            if (currentUser == null) authMenu();
            else mainMenu();
        }
    }

    private void authMenu() {
        screenTitle("UniTask - University Task Manager");
        System.out.println(boxLine("1) Register"));
        System.out.println(boxLine("2) Login"));
        System.out.println(boxLine("0) Exit"));
        System.out.println();
        String choice = askRaw("Choose");

        try {
            switch (choice) {
                case "1" -> doRegister();
                case "2" -> doLogin();
                case "0" -> System.exit(0);
                default -> warn("Unknown option");
            }
        } catch (Exception e) {
            error(e.getMessage());
        }
        pause();
    }

    private void mainMenu() {
        screenTitle("Main Menu - " + currentUser.email());
        System.out.println(boxLine("1) Add task"));
        System.out.println(boxLine("2) List my tasks"));
        System.out.println(boxLine("3) Change task status"));
        System.out.println(boxLine("4) Edit task"));
        System.out.println(boxLine("5) Delete task"));
        System.out.println(boxLine("6) Courses"));
        System.out.println(boxLine("7) Search / filter tasks"));
        System.out.println(boxLine("9) Logout"));
        System.out.println();
        String choice = askRaw("Choose");

        try {
            switch (choice) {
                case "1" -> addTask();
                case "2" -> listTasks();
                case "3" -> changeStatus();
                case "4" -> editTaskFull();
                case "5" -> deleteTask();
                case "6" -> coursesMenu();
                case "7" -> searchTasksMenu();
                case "9" -> {
                    currentUser = null;
                    ok("Logged out.");
                }
                default -> warn("Unknown option");
            }
        } catch (Exception e) {
            error(e.getMessage());
        }
        pause();
    }

    private void doRegister() throws Exception {
        sectionTitle("Register");
        String email = askNonEmpty("Email");
        String pass = askNonEmpty("Password (min 4 chars)");
        currentUser = auth.register(email, pass);
        ok("Registered & logged in as " + currentUser.email());
    }

    private void doLogin() throws Exception {
        sectionTitle("Login");
        String email = askNonEmpty("Email");
        String pass = askNonEmpty("Password");
        currentUser = auth.login(email, pass);
        ok("Logged in as " + currentUser.email());
    }

    private Long chooseCourseIdOrNull() throws Exception {
        List<Course> courses = courseService.myCourses(currentUser.id());

        System.out.println("Course:");
        System.out.println("  0) No course");
        for (int i = 0; i < courses.size(); i++) {
            System.out.println("  " + (i + 1) + ") " + courses.get(i).name());
        }

        int choice = askInt("Course number", 0, courses.size());
        if (choice == 0) return null;

        return courses.get(choice - 1).id();
    }

    private void addTask() throws Exception {
        sectionTitle("Add Task");

        Long courseId = chooseCourseIdOrNull();

        String title = askNonEmpty("Title");

        System.out.print("Description (optional): ");
        String desc = sc.nextLine();

        System.out.print("Due date yyyy-MM-dd (optional): ");
        String due = sc.nextLine();

        System.out.println();
        System.out.println("Priority:");
        System.out.println("  1) LOW");
        System.out.println("  2) MED");
        System.out.println("  3) HIGH");
        int pr = askInt("Priority number", 1, 3);

        Task t = taskService.addTask(currentUser.id(), courseId, title, desc, due, pr);
        ok("Created task #" + t.id());
    }

    private void listTasks() throws Exception {
        sectionTitle("My Tasks");
        List<Task> list = taskService.myTasks(currentUser.id());
        if (list.isEmpty()) {
            warn("No tasks yet.");
            return;
        }
        printTasksTable(list);
        System.out.println();
        System.out.println("Tip: Use menu 3 to change status by numbers.");
    }

    private void searchTasksMenu() throws Exception {
        sectionTitle("Search / Filter Tasks");

        // 1) course filter
        Long courseId = chooseCourseFilterOrNull();

        // 2) status filter
        String status = chooseStatusFilterOrNull();

        // 3) keyword
        System.out.print("Keyword (title/description) (Enter = any): ");
        String keyword = sc.nextLine().trim();
        if (keyword.isBlank()) keyword = null;

        List<Task> result = taskService.searchTasks(currentUser.id(), courseId, status, keyword);

        System.out.println();
        if (result.isEmpty()) {
            warn("No tasks found.");
            return;
        }
        printTasksTable(result);
    }

    private Long chooseCourseFilterOrNull() throws Exception {
        List<Course> courses = courseService.myCourses(currentUser.id());

        System.out.println("Course filter:");
        System.out.println("  0) Any course");
        for (int i = 0; i < courses.size(); i++) {
            System.out.println("  " + (i + 1) + ") " + courses.get(i).name());
        }

        int choice = askInt("Course number", 0, courses.size());
        if (choice == 0) return null;

        return courses.get(choice - 1).id();
    }

    private String chooseStatusFilterOrNull() {
        System.out.println("Status filter:");
        System.out.println("  0) Any status");
        System.out.println("  1) TODO");
        System.out.println("  2) IN_PROGRESS");
        System.out.println("  3) DONE");

        int s = askInt("Status number", 0, 3);
        return switch (s) {
            case 0 -> null;
            case 1 -> "TODO";
            case 2 -> "IN_PROGRESS";
            case 3 -> "DONE";
            default -> null;
        };
    }


    private void editTaskFull() throws Exception {
        sectionTitle("Edit Task (Full)");
        List<Task> list = taskService.myTasks(currentUser.id());
        if (list.isEmpty()) {
            warn("No tasks to edit.");
            return;
        }

        printTasksTable(list);
        System.out.println();

        int taskNumber = askInt("Task number", 1, list.size());
        Task selected = list.get(taskNumber - 1);
        long id = selected.id();
        Long courseId = selected.courseId();


//title
        System.out.println("Current title: " + selected.title());
        System.out.print("New title (Enter = keep): ");
        String newTitle = sc.nextLine().trim();
        if (newTitle.isEmpty()) newTitle = selected.title();

//description
        System.out.println("Current description: " + (selected.description() == null ? "-" : selected.description()));
        System.out.print("New description (Enter = keep, '-' = clear): ");
        String newDescRaw = sc.nextLine();
        String newDesc;
        if (newDescRaw.trim().isEmpty()) newDesc = selected.description();
        else if (newDescRaw.trim().equals("-")) newDesc = null;
        else newDesc = newDescRaw;

//due date
        System.out.println("Current due date: " + (selected.dueDate() == null ? "-" : selected.dueDate()));
        System.out.print("New due date yyyy-MM-dd (Enter = keep, '-' = clear): ");
        String newDueRaw = sc.nextLine().trim();
        String newDue;
        if (newDueRaw.isEmpty()) newDue = selected.dueDate();
        else if (newDueRaw.equals("-")) newDue = null;
        else newDue = newDueRaw;

//priority
        System.out.println("Current priority: " + prettyPriority(selected.priority()) + " (" + selected.priority() + ")");
        System.out.println("New priority (Enter = keep): 1=LOW  2=MED  3=HIGH");
        int newPriority = selected.priority();
        String prRaw = askRawAllowEmpty("Priority number");
        if (!prRaw.isBlank()) {
            newPriority = parseIntInRange(prRaw, 1, 3, "Priority must be 1..3");
        }

//status
        System.out.println("Current status: " + selected.status());
        System.out.println("New status (Enter = keep): 1=TODO  2=IN_PROGRESS  3=DONE");
        String statusRaw = askRawAllowEmpty("Status number");
        String newStatus = selected.status();
        if (!statusRaw.isBlank()) {
            int s = parseIntInRange(statusRaw, 1, 3, "Status must be 1..3");
            newStatus = switch (s) {
                case 1 -> "TODO";
                case 2 -> "IN_PROGRESS";
                case 3 -> "DONE";
                default -> newStatus;
            };
        }

        boolean ok = taskService.editTaskFull(
                currentUser.id(),
                id,
                courseId,
                newTitle,
                newDesc,
                newDue,
                newPriority,
                newStatus
        );

        if (ok) ok("Task updated.");
        else warn("Task not found (or not your task).");
    }

    private void changeStatus() throws Exception {
        sectionTitle("Change Task Status");
        List<Task> list = taskService.myTasks(currentUser.id());
        if (list.isEmpty()) {
            warn("No tasks to update.");
            return;
        }

        printTasksTable(list);
        System.out.println();

        int taskNumber = askInt("Task number", 1, list.size());
        Task selected = list.get(taskNumber - 1);
        long id = selected.id(); // настоящий ID из БД

        System.out.println("New status:");
        System.out.println("  1) TODO");
        System.out.println("  2) IN_PROGRESS");
        System.out.println("  3) DONE");
        int s = askInt("Status number", 1, 3);

        String status = switch (s) {
            case 1 -> "TODO";
            case 2 -> "IN_PROGRESS";
            case 3 -> "DONE";
            default -> throw new IllegalStateException();
        };

        boolean ok = taskService.setStatus(currentUser.id(), id, status);
        if (ok) ok("Status updated.");
        else warn("Task not found (or not your task).");
    }

    private void deleteTask() throws Exception {
        sectionTitle("Delete Task");
        List<Task> list = taskService.myTasks(currentUser.id());
        if (list.isEmpty()) {
            warn("No tasks to delete.");
            return;
        }

        printTasksTable(list);
        System.out.println();

        int taskNumber = askInt("Task number", 1, list.size());
        Task selected = list.get(taskNumber - 1);

        long realId = selected.id(); // ✅ настоящий ID из БД
        boolean ok = taskService.remove(currentUser.id(), realId);

        if (ok) ok("Deleted.");
        else warn("Task not found (or not your task).");
    }
    
    private void coursesMenu() throws Exception {
        while (true) {
            sectionTitle("Courses");
            System.out.println(boxLine("1) List courses"));
            System.out.println(boxLine("2) Add course"));
            System.out.println(boxLine("3) Delete course"));
            System.out.println(boxLine("0) Back"));
            System.out.println();

            String choice = askRaw("Choose");

            switch (choice) {
                case "1" -> listCourses();
                case "2" -> addCourse();
                case "3" -> deleteCourseMenu();
                case "0" -> { return; }
                default -> warn("Unknown option");
            }

            pause();
        }
    }

    private void listCourses() throws Exception {
        List<Course> courses = courseService.myCourses(currentUser.id());
        if (courses.isEmpty()) {
            warn("No courses yet.");
            return;
        }
        System.out.println("My courses:");
        for (int i = 0; i < courses.size(); i++) {
            Course c = courses.get(i);
            System.out.println((i + 1) + ") " + c.name() + " (id=" + c.id() + ")");
        }
    }

    private void addCourse() throws Exception {
        String name = askNonEmpty("Course name");
        Course c = courseService.addCourse(currentUser.id(), name);
        ok("Added: " + c.name() + " (id=" + c.id() + ")");
    }

    private void deleteCourseMenu() throws Exception {
        List<Course> courses = courseService.myCourses(currentUser.id());
        if (courses.isEmpty()) {
            warn("No courses to delete.");
            return;
        }

        System.out.println("Select course to delete:");
        for (int i = 0; i < courses.size(); i++) {
            System.out.println((i + 1) + ") " + courses.get(i).name());
        }
        int num = askInt("Course number (0 to cancel)", 0, courses.size());
        if (num == 0) return;

        long courseId = courses.get(num - 1).id();
        boolean ok = courseService.deleteCourse(currentUser.id(), courseId);

        if (ok) ok("Deleted.");
        else warn("Not deleted.");
    }


    private void printTasksTable(List<Task> tasks) {
        Map<Long, String> courseNames = new HashMap<>();
        try {
            for (Course c : courseService.myCourses(currentUser.id())) {
                courseNames.put(c.id(), c.name());
            }
        } catch (Exception ignored) { }
        String top = "┌" + rep("─", W_ID + 2) +
                "┬" + rep("─", W_COURSE + 2) +
                "┬" + rep("─", W_STATUS + 2) +
                "┬" + rep("─", W_PR + 2) +
                "┬" + rep("─", W_DUE + 2) +
                "┬" + rep("─", W_TITLE + 2) +
                "┬" + rep("─", W_DESC + 2) +
                "┐";

        String mid = "├" + rep("─", W_ID + 2) +
                "┼" + rep("─", W_COURSE + 2) +
                "┼" + rep("─", W_STATUS + 2) +
                "┼" + rep("─", W_PR + 2) +
                "┼" + rep("─", W_DUE + 2) +
                "┼" + rep("─", W_TITLE + 2) +
                "┼" + rep("─", W_DESC + 2) +
                "┤";

        String bot = "└" + rep("─", W_ID + 2) +
                "┴" + rep("─", W_COURSE + 2) +
                "┴" + rep("─", W_STATUS + 2) +
                "┴" + rep("─", W_PR + 2) +
                "┴" + rep("─", W_DUE + 2) +
                "┴" + rep("─", W_TITLE + 2) +
                "┴" + rep("─", W_DESC + 2) +
                "┘";

        System.out.println(top);
        row("ID", "COURSE", "STATUS", "PRIORITY", "DUE", "TITLE", "DESCRIPTION");
        System.out.println(mid);

        int index = 1;
        for (Task t : tasks) {

            String course = "-";
            if (t.courseId() != null) {
                course = courseNames.getOrDefault(t.courseId(), "id=" + t.courseId());
            }
            String uiId = String.valueOf(index);
            String status = prettyStatus(t.status());
            String pr = prettyPriority(t.priority());
            String due = (t.dueDate() == null ? "-" : t.dueDate());
            String title = safe(t.title());
            String desc = safe(t.description());

            row(
                    uiId,
                    cut(course, W_COURSE),
                    status,
                    pr,
                    due,
                    cut(title, W_TITLE),
                    cut(desc, W_DESC)
            );

            index++;
        }

        System.out.println(bot);
    }

    private void row(String id, String course, String status, String pr, String due, String title, String desc) {
        System.out.printf("│ %-" + W_ID + "s │ %-" + W_COURSE + "s │ %-" + W_STATUS + "s │ %-" + W_PR + "s │ %-" + W_DUE + "s │ %-" + W_TITLE + "s │ %-" + W_DESC + "s │%n",
                id, course, status, pr, due, title, desc);
    }

    private String prettyStatus(String s) {
        return switch (s) {
            case "TODO" -> "TODO";
            case "IN_PROGRESS" -> "IN PROGRESS";
            case "DONE" -> "DONE";
            default -> s;
        };
    }

    private String prettyPriority(int p) {
        return switch (p) {
            case 1 -> "LOW";
            case 2 -> "MED";
            case 3 -> "HIGH";
            default -> "N/A";
        };
    }

//input
    private String askRaw(String label) {
        System.out.print(label + ": ");
        return sc.nextLine().trim();
    }

    private String askNonEmpty(String label) {
        while (true) {
            System.out.print(label + ": ");
            String v = sc.nextLine().trim();
            if (!v.isEmpty()) return v;
            warn(label + " cannot be empty.");
        }
    }

    private int askInt(String label, int min, int max) {
        while (true) {
            System.out.print(label + ": ");
            String raw = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(raw);
                if (v < min || v > max) {
                    warn("Enter a number from " + min + " to " + max);
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                warn("Enter a valid number.");
            }
        }
    }

    private long askLong(String label) {
        while (true) {
            System.out.print(label + ": ");
            String raw = sc.nextLine().trim();
            try {
                long v = Long.parseLong(raw);
                if (v <= 0) {
                    warn("ID must be positive.");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                warn("Enter a valid ID number.");
            }
        }
    }

    private void screenTitle(String title) {
        clearScreen();
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║ " + padRight(title, 52) + " ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private void sectionTitle(String title) {
        System.out.println("\n── " + title + " ─────────────────────────────────────────────");
    }

    private String boxLine(String text) {
        return "  > " + text;
    }

    private void ok(String msg) {
        System.out.println("[OK] " + msg);
    }

    private void warn(String msg) {
        System.out.println("[WARN] " + msg);
    }

    private void error(String msg) {
        System.out.println("[ERROR] " + msg);
    }

    private void pause() {
        System.out.print("\nPress Enter to continue...");
        sc.nextLine();
    }

    private void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private String askRawAllowEmpty(String label) {
        System.out.print(label + ": ");
        return sc.nextLine().trim();
    }

    private int parseIntInRange(String raw, int min, int max, String errMsg) {
        try {
            int v = Integer.parseInt(raw.trim());
            if (v < min || v > max) throw new IllegalArgumentException(errMsg);
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errMsg);
        }
    }

    private String safe(String s) {
        if (s == null) return "-";
        String t = s.trim();
        return t.isEmpty() ? "-" : t;
    }

    private String cut(String s, int max) {
        if (s == null) return "-";
        if (s.length() <= max) return s;
        return s.substring(0, Math.max(0, max - 1)) + "…";
    }

    private String rep(String s, int n) {
        return s.repeat(Math.max(0, n));
    }

    private String padRight(String s, int n) {
        String v = (s == null) ? "" : s;
        if (v.length() >= n) return v.substring(0, n);
        return v + " ".repeat(n - v.length());
    }
}
