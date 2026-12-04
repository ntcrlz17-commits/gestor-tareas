package com.codurance.training.tasks;

public final class Task {
    private final TaskId id;
    private final String description;
    private final TaskDate createdDate;
    private TaskDate deadline;
    private boolean done;

    public Task(TaskId id, String description, TaskDate createdDate) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }
        this.id = id;
        this.description = description.trim();
        this.createdDate = createdDate;
        this.done = false;
    }

    public boolean hasId(TaskId candidate) {
        return this.id.equals(candidate);
    }

    public void check() {
        this.done = true;
    }

    public void uncheck() {
        this.done = false;
    }

    public void assignDeadline(TaskDate deadline) {
        this.deadline = deadline;
    }

    public boolean isPendingForToday() {
        return !done && deadline != null && deadline.isToday();
    }

    public int compareByCreatedDate(Task other) {
        return this.createdDate.compareTo(other.createdDate);
    }

    public int compareByDeadline(Task other) {
        if (this.deadline == null && other.deadline == null) return 0;
        if (this.deadline == null) return 1;
        if (other.deadline == null) return -1;
        return this.deadline.compareTo(other.deadline);
    }

    public String formatForConsole() {
        String mark = done ? "x" : " ";
        String deadlineText = (deadline != null) ? " (deadline: " + deadline.value() + ")" : "";
        return String.format("[%s] %s: %s%s", mark, id.value(), description, deadlineText);
    }
}