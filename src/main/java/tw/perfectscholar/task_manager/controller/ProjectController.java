package tw.perfectscholar.task_manager.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tw.perfectscholar.task_manager.model.LoginUser;
import tw.perfectscholar.task_manager.model.Project;
import tw.perfectscholar.task_manager.model.ProjectDraft;
import tw.perfectscholar.task_manager.model.ProjectRole;
import tw.perfectscholar.task_manager.service.ProjectMembersService;
import tw.perfectscholar.task_manager.service.ProjectService;

import java.util.ArrayList;

@CrossOrigin(
        origins = "http://localhost:5173",
        allowCredentials = "true"
)

@RestController
public class ProjectController {
    private final ProjectService projectService;
    private final ProjectMembersService projectMembersService;
    public ProjectController(ProjectService projectService,
                             ProjectMembersService projectMembersService) {
        this.projectService = projectService;
        this.projectMembersService = projectMembersService;
    }
    private LoginUser 取得目前登入使用者(HttpSession session) {
        LoginUser 使用者 = (LoginUser) session.getAttribute("目前登入使用者");
        if (使用者 == null) {
            throw new RuntimeException("請先登入");
        }
        return 使用者;
    }


    @PostMapping("/projects")
    public String 新增專案(@RequestBody ProjectDraft 專案資料, HttpSession session) {
        LoginUser 使用者 = 取得目前登入使用者(session);
        projectService.新增專案(專案資料, 使用者.id);
        return "新增成功";
    }
    @GetMapping("/projects")
    public ArrayList<Project> 查看專案(HttpSession session) {
        LoginUser 使用者 = 取得目前登入使用者(session);
        ArrayList<Project> 專案資料 = projectMembersService.查看成員專案(使用者.id);
        return 專案資料;
    }
    @PutMapping("/projects/{id}")
    public Project 修改專案(@PathVariable Integer id, @RequestBody ProjectDraft 新資料, HttpSession session) {
        LoginUser 使用者 = 取得目前登入使用者(session);
        return projectService.修改專案(新資料, id, 使用者.id);
    }
    @DeleteMapping("/projects/{id}")
    public String 刪除專案(@PathVariable Integer id, HttpSession session) {
        LoginUser 使用者 = 取得目前登入使用者(session);
        projectService.刪除專案(id, 使用者.id);
        return "刪除成功";
    }
    @RestControllerAdvice
    public static class ErrorHandler { @ExceptionHandler(RuntimeException.class) @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleRuntimeException(RuntimeException e) {
        return e.getMessage();
    }
    }
}
