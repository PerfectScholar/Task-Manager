package tw.perfectscholar.task_manager.repository;

import org.springframework.stereotype.Repository;
import tw.perfectscholar.task_manager.model.Task;
import tw.perfectscholar.task_manager.model.TaskDraft;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

@Repository
public class TaskRepository {
    private final DataSource dataSource;
    public TaskRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public ArrayList<Task> 以projectId查詢Task(int projectId) {
        String sql = """
        SELECT *
        FROM tasks
        WHERE project_id=?""";

        ArrayList<Task> 結果 = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, projectId);

            try (ResultSet result = preparedStatement.executeQuery()) {
                while (result.next()) {
                    結果.add(組裝Task(result));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查詢任務失敗", e);
        }
        return 結果;
    }
    public Task 以TaskId和projectId查詢(int TaskId, int projectId) {
        String sql = """
                SELECT *
                FROM tasks
                WHERE id=? AND project_id=?
                """;

        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, TaskId);
            ps.setInt(2, projectId);

            try (ResultSet result = ps.executeQuery()) {
                if (result.next()) {
                    return 組裝Task(result);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new RuntimeException("查詢任務失敗", e);
        }
    }
    public void Task新增(TaskDraft 任務資料, int projectId) {
        String sql = """
                INSERT INTO tasks
                (title, description, status, priority, due_date, project_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement preparedStatement = conn.prepareStatement(sql)
        ) {
            preparedStatement.setString(1, 任務資料.title);
            preparedStatement.setString(2, 任務資料.description);
            preparedStatement.setInt(3, 任務資料.status);
            preparedStatement.setInt(4, 任務資料.priority);
            preparedStatement.setDate(5, java.sql.Date.valueOf (任務資料.dueDate));
            preparedStatement.setInt(6, projectId);

            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("新增任務失敗", e);
        }
    }
    public void Task修改(Task 任務資料) {
        String sql = """
                UPDATE tasks
                SET title=?, description=?, status=?, priority=?, due_date=?
                WHERE id=?
                """;

        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement preparedStatement = conn.prepareStatement(sql)
        ) {
            preparedStatement.setString(1, 任務資料.title);
            preparedStatement.setString(2, 任務資料.description);
            preparedStatement.setInt(3, 任務資料.status);
            preparedStatement.setInt(4, 任務資料.priority);
            preparedStatement.setDate(5, java.sql.Date.valueOf(任務資料.dueDate));
            preparedStatement.setInt(6, 任務資料.taskId);

            int 修改筆數 = preparedStatement.executeUpdate();

            if (修改筆數 == 0) {
                throw new RuntimeException("找不到此任務，或你沒有權限修改");
            }

        } catch (SQLException e) {
            throw new RuntimeException("修改任務失敗", e);
        }
    }
    public void Task刪除(int taskId, int projectId) {
        String sql = """
            DELETE FROM tasks
            WHERE id=? AND project_id=?
            """;

        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement =
                        connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, taskId);
            preparedStatement.setInt(2, projectId);

            int 刪除筆數 = preparedStatement.executeUpdate();

            if (刪除筆數 == 0) {
                throw new RuntimeException("找不到此專案內的任務");
            }

        } catch (SQLException e) {
            throw new RuntimeException("刪除任務失敗", e);
        }
    }

    private Task 組裝Task(ResultSet result) throws SQLException {
        return new Task(
                result.getInt("id"),
                result.getString("title"),
                result.getString("description"),
                result.getInt("status"),
                result.getInt("priority"),
                result.getDate("due_date").toLocalDate(),
                result.getInt("project_id")
        );
    }
}