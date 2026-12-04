package com.codurance.training.tasks;

import java.util.Objects;

public final class TaskId {
    private final String value;

    public TaskId(String value) {
        if (value == null || !value.matches("[a-zA-Z0-9]+")) {
            throw new IllegalArgumentException("Invalid task ID: only alphanumeric characters are allowed.");
        }
        this.value = value;
    }

    public static TaskId fromNumber(long number) {
        return new TaskId(String.valueOf(number));
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TaskId)) return false;
        TaskId taskId = (TaskId) o;
        return Objects.equals(value, taskId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}