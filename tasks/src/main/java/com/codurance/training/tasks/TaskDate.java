package com.codurance.training.tasks;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;

public final class TaskDate implements Comparable<TaskDate> {
    private final LocalDate date;

    public TaskDate(LocalDate date) {
        this.date = Objects.requireNonNull(date);
    }

    public static TaskDate parse(String text) {
        try {
            return new TaskDate(LocalDate.parse(text.trim()));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Expected YYYY-MM-DD.");
        }
    }

    public static TaskDate today() {
        return new TaskDate(LocalDate.now());
    }

    public boolean isToday() {
        return date.equals(LocalDate.now());
    }

    public String value() {
        return date.toString();
    }

    @Override
    public int compareTo(TaskDate other) {
        return this.date.compareTo(other.date);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TaskDate)) return false;
        TaskDate taskDate = (TaskDate) o;
        return Objects.equals(date, taskDate.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date);
    }
}