package tw.perfectscholar.task_manager.controller;


import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import tw.perfectscholar.task_manager.model.LoginUser;
import tw.perfectscholar.task_manager.model.Task;
import tw.perfectscholar.task_manager.model.TaskDraft;

import tw.perfectscholar.task_manager.service.TaskService;

import java.util.ArrayList;

@CrossOrigin(
        origins = "http://localhost:5173",
        allowCredentials = "true"
)

@RestController
public class TaskController {
    private final TaskService taskService;
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }
    private LoginUser 取得目前登入使用者(HttpSession session) {
        LoginUser 使用者 = (LoginUser) session.getAttribute("目前登入使用者");
        if (使用者 == null) {
            throw new RuntimeException("請先登入");
        }
        return 使用者;
    }

    @PostMapping("/projects/{projectId}/tasks")
    public String 新增任務(@PathVariable int projectId, @RequestBody TaskDraft 任務資料, HttpSession session
    ) {
        LoginUser 使用者 = 取得目前登入使用者(session);
        taskService.新增任務(任務資料, projectId, 使用者.id);
        return "新增成功";
    }

    @GetMapping("/projects/{projectId}/tasks")
    public ArrayList<Task> 查看任務(
            @PathVariable int projectId,
            HttpSession session
    ) {
        LoginUser 使用者 = 取得目前登入使用者(session);

        return taskService.查看任務(
                projectId,
                使用者.id
        );
    }

    @PutMapping("/projects/{projectId}/tasks/{taskId}")
    public Task 修改任務(
            @PathVariable int projectId,
            @PathVariable int taskId,
            @RequestBody TaskDraft 新資料,
            HttpSession session
    ) {
        LoginUser 使用者 = 取得目前登入使用者(session);

        return taskService.修改任務(
                新資料,
                taskId,
                projectId,
                使用者.id
        );
    }

    @DeleteMapping("/projects/{projectId}/tasks/{taskId}")
    public String 刪除任務(
            @PathVariable int projectId,
            @PathVariable int taskId,
            HttpSession session
    ) {
        LoginUser 使用者 = 取得目前登入使用者(session);

        taskService.刪除任務(
                taskId,
                projectId,
                使用者.id
        );

        return "刪除成功";
    }
}