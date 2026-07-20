package tw.perfectscholar.task_manager.model;

public class User {
    public int id;
    public String email;
    public String password;
    public int status;

    public User(
            int id,
            String email,
            String password,
            int status
    ) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.status = status;
    }
}