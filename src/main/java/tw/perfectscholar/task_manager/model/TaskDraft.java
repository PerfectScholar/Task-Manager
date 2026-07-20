package tw.perfectscholar.task_manager.model;

import java.time.LocalDate;

public class TaskDraft {


    public String title;
    public String description;
    public int status;
    public int priority;
    public LocalDate dueDate;


    public TaskDraft (

            String title,
            String description,
            int status,
            int priority,
            LocalDate dueDate

    )
    {

        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.dueDate = dueDate;

    }
}
