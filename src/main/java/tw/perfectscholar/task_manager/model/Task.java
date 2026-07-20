package tw.perfectscholar.task_manager.model;
import java.time.LocalDate;


public class Task {

    public int taskId;
    public String title;
    public String description;
    public int status;
    public int priority;
    public LocalDate dueDate;
    public int projectId;

    public Task (
            int taskId,
            String title,
            String description,
            int status,
            int priority,
            LocalDate dueDate,
            int projectId
    )
    {
        this.taskId = taskId;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.dueDate = dueDate;
        this.projectId = projectId;
    }
}