package tw.perfectscholar.task_manager.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import tw.perfectscholar.task_manager.model.*;
import tw.perfectscholar.task_manager.service.ProjectMembersService;

import java.util.ArrayList;

@CrossOrigin(
        origins = "http://localhost:5173",
        allowCredentials = "true"
)
@RestController
@RequestMapping("/projects/{projectId}/members")
public class ProjectMembersController {

    private final ProjectMembersService projectMembersService;

    public ProjectMembersController(ProjectMembersService projectMembersService) {
        this.projectMembersService = projectMembersService;
    }
    private LoginUser 取得目前登入使用者(HttpSession session) {
        LoginUser 使用者 =
                (LoginUser) session.getAttribute("目前登入使用者");

        if (使用者 == null) {
            throw new RuntimeException("請先登入");
        }

        return 使用者;
    }

    @PostMapping
    public String 新增成員(@PathVariable int projectId, @RequestBody ProjectMemberDraft 成員資料, HttpSession session) {
        LoginUser 操作者 = 取得目前登入使用者(session);

        projectMembersService.新增專案成員(
                projectId,
                成員資料,
                操作者.id
        );

        return "新增成員成功";
    }

    @GetMapping
    public ArrayList<ProjectMember> 查看成員(@PathVariable int projectId, HttpSession session) {
        LoginUser 操作者 = 取得目前登入使用者(session);

        return projectMembersService.查看專案成員(
                projectId,
                操作者.id
        );
    }

    @PutMapping("/{userId}")
    public String 修改角色(@PathVariable int projectId, @PathVariable int userId, @RequestBody ProjectRoleDraft 新資料, HttpSession session) {
        LoginUser 操作者 = 取得目前登入使用者(session);

        projectMembersService.修改成員角色(
                projectId,
                userId,
                新資料.role,
                操作者.id
        );

        return "修改角色成功";
    }

    @DeleteMapping("/{userId}")
    public String 移除成員(@PathVariable int projectId, @PathVariable int userId, HttpSession session) {
        LoginUser 操作者 = 取得目前登入使用者(session);

        projectMembersService.移除專案成員(
                projectId,
                userId,
                操作者.id
        );

        return "移除成員成功";
    }
}