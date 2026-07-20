package tw.perfectscholar.task_manager.model;

public class Project {

    public int projectId;
    public String name;
    public String description;


    public Project(
            int projectId,
            String name,
            String description

    ) {
        this.projectId = projectId;
        this.name = name;
        this.description = description;

    }
}
