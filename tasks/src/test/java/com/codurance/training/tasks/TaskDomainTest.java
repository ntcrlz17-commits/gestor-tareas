package com.codurance.training.tasks;

import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class TaskDomainTest {

    @Test(expected = IllegalArgumentException.class)
    public void rejects_task_id_with_spaces() {
        new TaskId("java 01");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejects_task_id_with_special_characters() {
        new TaskId("css@grid!");
    }

    @Test
    public void accepts_alphanumeric_task_id() {
        TaskId id = new TaskId("DAW01");
        assertEquals("DAW01", id.value());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejects_empty_project_name() {
        new ProjectName("   ");
    }

    @Test
    public void checks_if_task_is_pending_for_today() {
        Task task = new Task(new TaskId("1"), "Maquetar interfaz con CSS Grid", TaskDate.today());
        task.assignDeadline(TaskDate.today());
        assertTrue(task.isPendingForToday());

        task.check();
        assertFalse(task.isPendingForToday());
    }

    @Test
    public void orders_tasks_by_deadline() {
        TaskRepository repository = new TaskRepository();
        ProjectName project = new ProjectName("despliegue");
        repository.addProject(project);

        Task late = new Task(new TaskId("1"), "Configurar servidor Nginx", TaskDate.today());
        late.assignDeadline(new TaskDate(LocalDate.now().plusDays(5)));

        Task soon = new Task(new TaskId("2"), "Repasar consultas SQL", TaskDate.today());
        soon.assignDeadline(new TaskDate(LocalDate.now().plusDays(1)));

        repository.addTask(project, late);
        repository.addTask(project, soon);

        assertTrue(soon.compareByDeadline(late) < 0);
    }

    @Test
    public void deletes_task_permanently() {
        TaskRepository repository = new TaskRepository();
        ProjectName project = new ProjectName("frontend");
        TaskId id = new TaskId("REACT1");

        repository.addProject(project);
        repository.addTask(project, new Task(id, "Crear componentes en React", TaskDate.today()));

        assertTrue(repository.delete(id));
        assertFalse(repository.existsId(id));
    }
}