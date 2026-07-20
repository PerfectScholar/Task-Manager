package tw.perfectscholar.task_manager.service;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;


import tw.perfectscholar.task_manager.model.Task;
import tw.perfectscholar.task_manager.model.TaskDraft;
import tw.perfectscholar.task_manager.repository.TaskRepository;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProjectMembersService projectMembersService;
    public TaskService(TaskRepository taskRepository,
                       ProjectMembersService projectMembersService) {
        this.taskRepository = taskRepository;
        this.projectMembersService = projectMembersService;
    }

    private void 檢查任務格式合法性(TaskDraft 任務資料) {
        if (任務資料.title == null || 任務資料.title.isBlank()) {
            throw new RuntimeException("標題不能空白");
        }
        if (任務資料.title.length() > 50) {
            throw new RuntimeException("標題不能超過50字");
        }

        if (任務資料.description == null || 任務資料.description.isBlank()) {
            throw new RuntimeException("描述不能空白");
        }
        if (任務資料.description.length() > 500) {
            throw new RuntimeException("描述不能超過500字");
        }
        if (任務資料.status < 0 || 任務資料.status > 2) {
            throw new RuntimeException("狀態必須在0~2之間");
        }
        if (任務資料.priority < 0 || 任務資料.priority > 2) {
            throw new RuntimeException("優先級必須在0~2之間");
        }
        if (任務資料.dueDate == null) {
            throw new RuntimeException("日期不能空白");
        }
        if (任務資料.dueDate.isBefore(
                LocalDate.of(2000, 1, 1))
        ) {
            throw new RuntimeException(
                    "日期不能早於2000-01-01"
            );
        }
        if (任務資料.dueDate.isAfter(
                LocalDate.now().plusYears(1)
        )) {
            throw new RuntimeException(
                    "日期不能超過一年後"
            );
        }

    }
    public void 新增任務(TaskDraft 任務資料, int projectId, int userId) {
        projectMembersService.檢查可編輯權限(projectId, userId);
        檢查任務格式合法性(任務資料);
        taskRepository.Task新增(任務資料, projectId);
    }
    public ArrayList<Task> 查看任務(int projectId, int userId) {
        projectMembersService.取得成員角色(projectId, userId);
        return taskRepository.以projectId查詢Task(projectId);
    }
    public Task 修改任務(TaskDraft 新資料,int taskId, int projectId, int userId) {
        projectMembersService.檢查可編輯權限(projectId, userId);
        Task 原資料 = taskRepository.以TaskId和projectId查詢(taskId, projectId);
        if (原資料 == null) {
            throw new RuntimeException("找不到此任務，或你沒有修改權限");
        }
        檢查任務格式合法性(新資料);

        Task 已驗證資料 = new Task(
                taskId,
                新資料.title,
                新資料.description,
                新資料.status,
                新資料.priority,
                新資料.dueDate,
                projectId
        );
        taskRepository.Task修改(已驗證資料);
        return 已驗證資料;
    }
    public void 刪除任務(int taskId, int projectId, int userId) {
        projectMembersService.檢查可編輯權限(projectId, userId);
        taskRepository.Task刪除(taskId, projectId);
    }
}