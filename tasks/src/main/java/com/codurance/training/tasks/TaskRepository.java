package com.codurance.training.tasks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class TaskRepository {
    private final Map<ProjectName, List<Task>> projects = new LinkedHashMap<>();
    private long lastId = 0;

    public void addProject(ProjectName name) {
        projects.putIfAbsent(name, new ArrayList<>());
    }

    public boolean hasProject(ProjectName name) {
        return projects.containsKey(name);
    }

    public TaskId nextId() {
        lastId++;
        return TaskId.fromNumber(lastId);
    }

    public boolean existsId(TaskId id) {
        return findTask(id).isPresent();
    }

    public void addTask(ProjectName project, Task task) {
        List<Task> tasks = projects.get(project);
        if (tasks != null) {
            tasks.add(task);
        }
    }

    public boolean check(TaskId id) {
        Optional<Task> task = findTask(id);
        task.ifPresent(Task::check);
        return task.isPresent();
    }

    public boolean uncheck(TaskId id) {
        Optional<Task> task = findTask(id);
        task.ifPresent(Task::uncheck);
        return task.isPresent();
    }

    public boolean setDeadline(TaskId id, TaskDate deadline) {
        Optional<Task> task = findTask(id);
        task.ifPresent(t -> t.assignDeadline(deadline));
        return task.isPresent();
    }

    public boolean delete(TaskId id) {
        for (List<Task> tasks : projects.values()) {
            if (tasks.removeIf(task -> task.hasId(id))) {
                return true;
            }
        }
        return false;
    }

    public Map<ProjectName, List<Task>> allByProject() {
        return Collections.unmodifiableMap(projects);
    }

    public List<Task> allTasks() {
        List<Task> result = new ArrayList<>();
        for (List<Task> tasks : projects.values()) {
            result.addAll(tasks);
        }
        return result;
    }

    private Optional<Task> findTask(TaskId id) {
        for (List<Task> tasks : projects.values()) {
            for (Task task : tasks) {
                if (task.hasId(id)) {
                    return Optional.of(task);
                }
            }
        }
        return Optional.empty();
    }
}