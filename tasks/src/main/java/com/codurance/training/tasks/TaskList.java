package com.codurance.training.tasks;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;

public final class TaskList implements Runnable {
    private static final String QUIT = "quit";

    private final TaskRepository repository = new TaskRepository();
    private final BufferedReader in;
    private final PrintWriter out;

    public static void main(String[] args) {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(System.out, true);
        new TaskList(in, out).run();
    }

    public TaskList(BufferedReader reader, PrintWriter writer) {
        this.in = reader;
        this.out = writer;
    }

    @Override
    public void run() {
        while (true) {
            out.print("> ");
            out.flush();
            String command;
            try {
                command = in.readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (command == null || command.equals(QUIT)) {
                break;
            }
            execute(command);
        }
    }

    private void execute(String commandLine) {
        String[] commandRest = commandLine.split(" ", 2);
        String command = commandRest[0];
        String args = commandRest.length > 1 ? commandRest[1] : "";

        try {
            switch (command) {
                case "show":
                    TaskView.byProject().render(repository, out);
                    break;
                case "view":
                    view(args);
                    break;
                case "add":
                    add(args);
                    break;
                case "check":
                    setDone(args, true);
                    break;
                case "uncheck":
                    setDone(args, false);
                    break;
                case "deadline":
                    deadline(args);
                    break;
                case "today":
                    today();
                    break;
                case "delete":
                    delete(args);
                    break;
                case "help":
                    help();
                    break;
                default:
                    out.printf("I don't know what the command \"%s\" exists.%n", commandLine);
                    break;
            }
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
        }
    }

    private void view(String args) {
        switch (args.trim()) {
            case "by project":
                TaskView.byProject().render(repository, out);
                break;
            case "by date":
                TaskView.byCreatedDate().render(repository, out);
                break;
            case "by deadline":
                TaskView.byDeadline().render(repository, out);
                break;
            default:
                out.printf("I don't know what the command \"view %s\" exists.%n", args);
                break;
        }
    }

    private void add(String args) {
        String[] subcommandRest = args.split(" ", 2);
        String subcommand = subcommandRest[0];
        String rest = subcommandRest.length > 1 ? subcommandRest[1] : "";

        if (subcommand.equals("project")) {
            repository.addProject(new ProjectName(rest));
        } else if (subcommand.equals("task")) {
            addTask(rest);
        }
    }

    private void addTask(String args) {
        String[] parts = args.split(" ", 2);
        if (parts.length < 2) {
            throw new IllegalArgumentException("Project and description are required.");
        }

        ProjectName project = new ProjectName(parts[0]);
        if (!repository.hasProject(project)) {
            out.printf("Could not find a project with the name \"%s\".%n", project.value());
            return;
        }

        String remainder = parts[1];
        TaskId id;
        String description;

        if (remainder.startsWith("--id ")) {
            String[] idParts = remainder.substring(5).split(" ", 2);
            if (idParts.length < 2) {
                throw new IllegalArgumentException("Task description is required after custom ID.");
            }
            id = new TaskId(idParts[0]);
            if (repository.existsId(id)) {
                throw new IllegalArgumentException("Task ID already exists.");
            }
            description = idParts[1];
        } else {
            id = repository.nextId();
            description = remainder;
        }

        repository.addTask(project, new Task(id, description, TaskDate.today()));
    }

    private void setDone(String idText, boolean done) {
        TaskId id = new TaskId(idText.trim());
        boolean found = done ? repository.check(id) : repository.uncheck(id);
        if (!found) {
            out.printf("Could not find a task with an ID of %s.%n", id.value());
        }
    }

    private void deadline(String args) {
        String[] parts = args.split(" ", 2);
        if (parts.length < 2) {
            throw new IllegalArgumentException("Usage: deadline <ID> <YYYY-MM-DD>");
        }
        TaskId id = new TaskId(parts[0]);
        TaskDate date = TaskDate.parse(parts[1]);
        if (!repository.setDeadline(id, date)) {
            out.printf("Could not find a task with an ID of %s.%n", id.value());
        }
    }

    private void today() {
        for (Task task : repository.allTasks()) {
            if (task.isPendingForToday()) {
                out.println(task.formatForConsole());
            }
        }
    }

    private void delete(String idText) {
        TaskId id = new TaskId(idText.trim());
        if (!repository.delete(id)) {
            out.printf("Could not find a task with an ID of %s.%n", id.value());
        }
    }

    private void help() {
        out.println("Commands:");
        out.println("  view by project");
        out.println("  view by date");
        out.println("  view by deadline");
        out.println("  add project <project name>");
        out.println("  add task <project name> [--id <customId>] <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  deadline <task ID> <YYYY-MM-DD>");
        out.println("  today");
        out.println("  delete <task ID>");
        out.println();
    }
}