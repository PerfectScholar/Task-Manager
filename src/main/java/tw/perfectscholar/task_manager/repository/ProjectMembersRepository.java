package tw.perfectscholar.task_manager.repository;

import org.springframework.stereotype.Repository;
import tw.perfectscholar.task_manager.model.Project;
import tw.perfectscholar.task_manager.model.ProjectDraft;
import tw.perfectscholar.task_manager.model.ProjectMember;
import tw.perfectscholar.task_manager.model.ProjectRole;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

@Repository
public class ProjectMembersRepository {
    private final DataSource dataSource;
    public ProjectMembersRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void 新增專案成員(int projectId, int userId, ProjectRole role) {
        String sql = """
            INSERT INTO project_members
            (project_id, user_id, role)
            VALUES (?, ?, ?)
            """;

        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement =
                        connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, projectId);
            preparedStatement.setInt(2, userId);
            preparedStatement.setString(3, role.name());

            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("新增專案成員失敗", e);
        }
    }
    public ArrayList<Project> 查詢成員專案(int userId) {
        String sql = """
            SELECT p.*
            FROM projects p
            JOIN project_members pm
            ON p.id = pm.project_id
            WHERE pm.user_id = ?
            """;

        ArrayList<Project> projectIds = new ArrayList<>();

        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement =
                        connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, userId);

            try (ResultSet result = preparedStatement.executeQuery()) {
                while (result.next()) {
                    projectIds.add(組裝Project(result));
                }
                return projectIds;
            }

        } catch (SQLException e) {
            throw new RuntimeException("查詢成員專案失敗", e);
        }
    }
    public ProjectRole 查詢專案角色(int projectId, int userId) {
        String sql = """
                SELECT role
                FROM project_members
                WHERE project_id = ?
                  AND user_id = ?
                """;

        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement =
                        connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, projectId);
            preparedStatement.setInt(2, userId);

            try (ResultSet result = preparedStatement.executeQuery()) {
                if (result.next()) {
                    return ProjectRole.valueOf(result.getString("role"));
                }
                return null;
            }

        } catch (SQLException e) {
            throw new RuntimeException("查詢專案角色失敗", e);
        }
    }
    public void 修改專案角色(ProjectRole role, int projectId, int userId) {
        String sql = """
                UPDATE project_members
                SET role=?
                WHERE project_id=? AND user_id=?
                """;

        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement preparedStatement = conn.prepareStatement(sql)
        ) {
            preparedStatement.setString(1, role.name());
            preparedStatement.setInt(2, projectId);
            preparedStatement.setInt(3, userId);

            int 修改筆數 = preparedStatement.executeUpdate();

            if (修改筆數 == 0) {
                throw new RuntimeException("找不到使用者角色，或你沒有權限修改");
            }

        } catch (SQLException e) {
            throw new RuntimeException("修改專案角色", e);
        }
    }

    public ArrayList<ProjectMember> 查詢專案成員(int projectId) {
        String sql = """
            SELECT
                u.id AS user_id,
                u.email,
                pm.role
            FROM project_members pm
            JOIN users u
                ON pm.user_id = u.id
            WHERE pm.project_id = ?
            ORDER BY u.id
            """;

        ArrayList<ProjectMember> 結果 = new ArrayList<>();

        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement =
                        connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, projectId);

            try (ResultSet result = preparedStatement.executeQuery()) {
                while (result.next()) {
                    結果.add(new ProjectMember(
                            result.getInt("user_id"),
                            result.getString("email"),
                            ProjectRole.valueOf(
                                    result.getString("role")
                            )
                    ));
                }
            }

            return 結果;

        } catch (SQLException e) {
            throw new RuntimeException("查詢專案成員失敗", e);
        }
    }
    public boolean 成員是否存在(int projectId, int userId) {
        String sql = """
            SELECT 1
            FROM project_members
            WHERE project_id = ?
              AND user_id = ?
            """;

        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement =
                        connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, projectId);
            preparedStatement.setInt(2, userId);

            try (ResultSet result = preparedStatement.executeQuery()) {
                return result.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException("檢查專案成員失敗", e);
        }
    }
    public void 刪除專案成員(int projectId, int userId) {
        String sql = """
            DELETE FROM project_members
            WHERE project_id = ?
              AND user_id = ?
            """;

        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement =
                        connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, projectId);
            preparedStatement.setInt(2, userId);

            int 刪除筆數 = preparedStatement.executeUpdate();

            if (刪除筆數 == 0) {
                throw new RuntimeException("找不到此專案成員");
            }

        } catch (SQLException e) {
            throw new RuntimeException("移除專案成員失敗", e);
        }
    }

    private Project 組裝Project(ResultSet result) throws SQLException {
        return new Project(
                result.getInt("id"),
                result.getString("name"),
                result.getString("description")
        );
    }
}
