package tw.perfectscholar.task_manager.model;

public class ProjectMember {
    public int userId;
    public String email;
    public ProjectRole role;

    public ProjectMember(
            int userId,
            String email,
            ProjectRole role
    ) {
        this.userId = userId;
        this.email = email;
        this.role = role;
    }
}
