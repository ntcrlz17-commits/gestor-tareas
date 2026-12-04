package com.codurance.training.tasks;

import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

public interface TaskView {
    void render(TaskRepository repository, PrintWriter out);

    static TaskView byProject() {
        return (repo, out) -> {
            for (Map.Entry<ProjectName, List<Task>> entry : repo.allByProject().entrySet()) {
                out.println(entry.getKey().value());
                for (Task task : entry.getValue()) {
                    out.println("    " + task.formatForConsole());
                }
                out.println();
            }
        };
    }

    static TaskView byCreatedDate() {
        return (repo, out) -> {
            List<Task> tasks = repo.allTasks();
            tasks.sort(Task::compareByCreatedDate);
            for (Task task : tasks) {
                out.println(task.formatForConsole());
            }
        };
    }

    static TaskView byDeadline() {
        return (repo, out) -> {
            List<Task> tasks = repo.allTasks();
            tasks.sort(Task::compareByDeadline);
            for (Task task : tasks) {
                out.println(task.formatForConsole());
            }
        };
    }
}