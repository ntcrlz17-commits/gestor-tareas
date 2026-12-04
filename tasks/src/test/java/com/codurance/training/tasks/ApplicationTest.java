package com.codurance.training.tasks;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.LocalDate;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

public final class ApplicationTest {

    @Test
    public void executes_basic_project_and_task_commands() {
        String input = String.join("\n",
                "add project backend",
                "add task backend Estudiar Java",
                "add task backend Configurar Spring Boot",
                "check 1",
                "show",
                "quit"
        ) + "\n";

        StringWriter outBuffer = new StringWriter();
        TaskList taskList = new TaskList(new BufferedReader(new StringReader(input)), new PrintWriter(outBuffer, true));
        taskList.run();

        String output = outBuffer.toString();
        assertThat(output, containsString("backend"));
        assertThat(output, containsString("[x] 1: Estudiar Java"));
        assertThat(output, containsString("[ ] 2: Configurar Spring Boot"));
    }

    @Test
    public void executes_deadlines_today_custom_ids_views_and_delete() {
        String today = LocalDate.now().toString();
        String tomorrow = LocalDate.now().plusDays(1).toString();

        String input = String.join("\n",
                "add project daw",
                "add task daw --id JS01 Practicar JavaScript",
                "add task daw --id PY02 Estudiar Python",
                "deadline JS01 " + tomorrow,
                "deadline PY02 " + today,
                "today",
                "view by deadline",
                "view by date",
                "delete JS01",
                "view by project",
                "quit"
        ) + "\n";

        StringWriter outBuffer = new StringWriter();
        TaskList taskList = new TaskList(new BufferedReader(new StringReader(input)), new PrintWriter(outBuffer, true));
        taskList.run();

        String output = outBuffer.toString();
        assertThat(output, containsString("[ ] PY02: Estudiar Python (deadline: " + today + ")"));
        assertThat(output, containsString("daw"));
        assertThat(output, not(containsString("    [ ] JS01: Practicar JavaScript")));
    }
}