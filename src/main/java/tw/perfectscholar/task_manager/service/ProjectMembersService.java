package tw.perfectscholar.task_manager.service;

import org.springframework.stereotype.Service;
import tw.perfectscholar.task_manager.model.*;
import tw.perfectscholar.task_manager.repository.ProjectMembersRepository;
import tw.perfectscholar.task_manager.repository.UserRepository;

import java.util.ArrayList;

@Service
public class ProjectMembersService {

    private final ProjectMembersRepository projectMembersRepository;
    private final UserRepository userRepository;
    public ProjectMembersService(ProjectMembersRepository projectMembersRepository,
            UserRepository userRepository) {
        this.projectMembersRepository = projectMembersRepository;
        this.userRepository = userRepository;
    }

    public ProjectRole 取得成員角色(int projectId, int userId) {
        ProjectRole 角色 =
                projectMembersRepository.查詢專案角色(
                        projectId,
                        userId
                );

        if (角色 == null) {
            throw new RuntimeException("你不是此專案的成員");
        }

        return 角色;
    }
    public void 檢查Owner權限(int projectId, int userId) {
        ProjectRole 角色 = 取得成員角色(projectId, userId);

        if (角色 != ProjectRole.OWNER) {
            throw new RuntimeException("只有 OWNER 可以執行此操作");
        }
    }
    public void 檢查可編輯權限(int projectId, int userId) {
        ProjectRole 角色 = 取得成員角色(projectId, userId);

        if (角色 == ProjectRole.VIEWER) {
            throw new RuntimeException("VIEWER 只能查看");
        }
    }
    public ArrayList<Project> 查看成員專案(int userId) {
        return projectMembersRepository.查詢成員專案(userId);
    }

    public ArrayList<ProjectMember> 查看專案成員(int projectId, int 操作者UserId) {
        // 所有專案成員都可以查看成員列表
        取得成員角色(projectId, 操作者UserId);

        return projectMembersRepository.查詢專案成員(projectId);
    }
    public void 新增專案成員(int projectId, ProjectMemberDraft 成員資料, int 操作者UserId) {
        檢查Owner權限(projectId, 操作者UserId);

        if (成員資料.email == null ||
                成員資料.email.isBlank()) {
            throw new RuntimeException("Email 不能空白");
        }

        if (成員資料.role == null) {
            throw new RuntimeException("角色不能空白");
        }

        // 暫時禁止直接新增第二個 OWNER
        if (成員資料.role == ProjectRole.OWNER) {
            throw new RuntimeException(
                    "新增成員時只能選擇 EDITOR 或 VIEWER"
            );
        }

        User 被加入者 =
                userRepository.以Email查詢(成員資料.email);

        if (被加入者 == null) {
            throw new RuntimeException("找不到此使用者");
        }

        boolean 已是成員 =
                projectMembersRepository.成員是否存在(
                        projectId,
                        被加入者.id
                );

        if (已是成員) {
            throw new RuntimeException("此使用者已經是專案成員");
        }

        projectMembersRepository.新增專案成員(
                projectId,
                被加入者.id,
                成員資料.role
        );
    }
    public void 修改成員角色(int projectId, int 被修改者UserId, ProjectRole 新角色, int 操作者UserId) {
        檢查Owner權限(projectId, 操作者UserId);

        if (新角色 == null) {
            throw new RuntimeException("新角色不能空白");
        }

        ProjectRole 被修改者原角色 =
                取得成員角色(projectId, 被修改者UserId);

        if (被修改者原角色 == ProjectRole.OWNER) {
            throw new RuntimeException("不能修改 OWNER 的角色");
        }

        if (新角色 == ProjectRole.OWNER) {
            throw new RuntimeException(
                    "目前不開放直接將成員改為 OWNER"
            );
        }

        projectMembersRepository.修改專案角色(
                新角色,
                projectId,
                被修改者UserId
        );
    }
    public void 移除專案成員(int projectId, int 被移除者UserId, int 操作者UserId) {
        檢查Owner權限(projectId, 操作者UserId);

        ProjectRole 被移除者角色 =
                取得成員角色(projectId, 被移除者UserId);

        if (被移除者角色 == ProjectRole.OWNER) {
            throw new RuntimeException("不能移除專案 OWNER");
        }

        projectMembersRepository.刪除專案成員(
                projectId,
                被移除者UserId
        );
    }

    // 建立專案時由 ProjectService 使用
    public void 新增成員權限(int projectId, int userId, ProjectRole role) {
        projectMembersRepository.新增專案成員(
                projectId,
                userId,
                role
        );
    }
}
