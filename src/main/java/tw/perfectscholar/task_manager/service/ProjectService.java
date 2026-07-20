package tw.perfectscholar.task_manager.service;

import org.springframework.stereotype.Service;
import tw.perfectscholar.task_manager.model.*;
import tw.perfectscholar.task_manager.repository.ProjectRepository;
import org.springframework.transaction.annotation.Transactional;


@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMembersService projectMembersService;
    public ProjectService(ProjectRepository projectRepository,
                          ProjectMembersService projectMembersService) {
        this.projectRepository = projectRepository;
        this.projectMembersService = projectMembersService;
    }

    private void 檢查專案格式合法性(ProjectDraft 專案資料) {
        if (專案資料.name == null || 專案資料.name.isBlank()) {
            throw new RuntimeException("名稱不能空白");
        }
        if (專案資料.name.length() > 50) {
            throw new RuntimeException("名稱不能超過50字");
        }
        if (專案資料.description == null || 專案資料.description.isBlank()) {
            throw new RuntimeException("描述不能空白");
        }
        if (專案資料.description.length() > 500) {
            throw new RuntimeException("描述不能超過500字");
        }
    }
    @Transactional
    public void 新增專案(ProjectDraft 專案資料, int userId) {
        檢查專案格式合法性(專案資料);
        int projectId = projectRepository.Project新增(專案資料);

        projectMembersService.新增成員權限(projectId, userId, ProjectRole.OWNER);
    }
    public Project 修改專案(ProjectDraft 新專案資料, int projectId, int userId) {
        projectMembersService.檢查Owner權限(projectId, userId);
        檢查專案格式合法性(新專案資料);

        Project 原資料 = projectRepository.以projectId查詢(projectId);
        if (原資料 == null) {
            throw new RuntimeException("找不到此專案，或你沒有修改權限");
        }

        Project 已驗證資料 = new Project(
                projectId,
                新專案資料.name,
                新專案資料.description);
        projectRepository.Project修改(已驗證資料);
        return 已驗證資料;
    }
    public void 刪除專案(int projectId, int userId) {
        projectMembersService.檢查Owner權限(projectId, userId);
        projectRepository.Project刪除(projectId);
    }
}
