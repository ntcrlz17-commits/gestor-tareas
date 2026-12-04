package com.codurance.training.tasks;

import java.util.Objects;

public final class ProjectName {
    private final String value;

    public ProjectName(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Project name cannot be empty.");
        }
        this.value = value.trim();
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProjectName)) return false;
        ProjectName that = (ProjectName) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}