package tw.perfectscholar.task_manager.repository;

import org.springframework.stereotype.Repository;
import tw.perfectscholar.task_manager.model.Project;
import tw.perfectscholar.task_manager.model.ProjectDraft;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Repository
public class ProjectRepository {
    private final DataSource dataSource;
    public ProjectRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Project 以projectId查詢(int projectId) {
        String sql = """
        SELECT *
        FROM projects 
        WHERE id=?""";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, projectId);

            try (ResultSet result = preparedStatement.executeQuery()) {
                if (result.next()) {
                    return 組裝Project(result);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查詢專案失敗", e);
        }
        return null;
    }
    public int Project新增(ProjectDraft 專案資料) {
        String sql = """
            INSERT INTO projects
            (name, description)
            VALUES (?, ?)
            """;

        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement =
                        connection.prepareStatement(
                                sql,
                                PreparedStatement.RETURN_GENERATED_KEYS
                        )
        ) {
            preparedStatement.setString(1, 專案資料.name);
            preparedStatement.setString(2, 專案資料.description);

            preparedStatement.executeUpdate();

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }

                throw new RuntimeException("新增專案成功，但無法取得 projectId");
            }

        } catch (SQLException e) {
            throw new RuntimeException("新增專案失敗", e);
        }
    }
    public void Project修改(Project 專案資料) {
        String sql = """
                UPDATE projects
                SET name=?, description=?
                WHERE id=?
                """;

        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement preparedStatement = conn.prepareStatement(sql)
        ) {
            preparedStatement.setString(1, 專案資料.name);
            preparedStatement.setString(2, 專案資料.description);
            preparedStatement.setInt(3, 專案資料.projectId);

            int 修改筆數 = preparedStatement.executeUpdate();

            if (修改筆數 == 0) {
                throw new RuntimeException("找不到此專案，或你沒有權限修改");
            }

        } catch (SQLException e) {
            throw new RuntimeException("修改專案失敗", e);
        }
    }
    public void Project刪除(int projectId) {
        String sql = """
                DELETE FROM projects
                WHERE id=?
                """;

        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement preparedStatement = conn.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, projectId);

            int 刪除筆數 = preparedStatement.executeUpdate();

            if (刪除筆數 == 0) {
                throw new RuntimeException("找不到此專案，或你沒有權限刪除");
            }

        } catch (SQLException e) {
            throw new RuntimeException("刪除專案失敗", e);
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