package tw.perfectscholar.task_manager.repository;



import org.springframework.stereotype.Repository;
import tw.perfectscholar.task_manager.model.User;
import tw.perfectscholar.task_manager.model.UserDraft;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

@Repository
public class UserRepository {
    private final DataSource dataSource;
    public UserRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public User 以Email查詢(String email) {
        String sql = """
                SELECT *
                FROM users
                WHERE email=?
                """;

        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement prepareStatement = connection.prepareStatement(sql)
        ) {
            prepareStatement.setString(1, email);

            try (ResultSet result = prepareStatement.executeQuery()) {
                if (result.next()) {
                    return 組裝User(result);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new RuntimeException("查詢使用者失敗", e);
        }
    }
    public void User新增(UserDraft 使用者資料) {
        String sql = """
                INSERT INTO users (email, password)
                VALUES (?, ?)
                """;

        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, 使用者資料.email);
            ps.setString(2, 使用者資料.password);

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("使用者新增失敗", e);
        }
    }
    /*public ArrayList<User> 查詢所有User(int Permissions) {
        String sql = "SELECT *FROM users ";

        ArrayList<User> 結果 = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            try (ResultSet result = preparedStatement.executeQuery()) {
                while (result.next()) {
                    結果.add(組裝User(result));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查詢失敗或你沒有該權限", e);
        }
        return 結果;
    }
    public void User修改(User 使用者資料, int UserId, int Permissions) {
        //檢查使用者的權限//{
        //用UserId查詢Permissions，再與專案權限比對，確認後放行
        // }
        String sql = """
                UPDATE users
                SET email=?, password=?, status=?
                WHERE id=?
                """;

        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement preparedStatement = conn.prepareStatement(sql)
        ) {
            preparedStatement.setString(1, 使用者資料.email);
            preparedStatement.setString(2, 使用者資料.password);
            preparedStatement.setInt(3, 使用者資料.status);
            preparedStatement.setInt(4, UserId);

            int 修改筆數 = preparedStatement.executeUpdate();

            if (修改筆數 == 0) {
                throw new RuntimeException("找不到此使用者，或你沒有權限修改");
            }

        } catch (SQLException e) {
            throw new RuntimeException("修改使用者失敗", e);
        }
    }
    public void User刪除(int UserId, int Permissions) {
        //檢查使用者的權限//{
        //用UserId查詢Permissions，再與專案權限比對，確認後放行
        // }
        String sql = """
                DELETE FROM users
                WHERE id=?
                """;

        try (
                Connection conn = dataSource.getConnection();
                PreparedStatement preparedStatement = conn.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, UserId);

            int 刪除筆數 = preparedStatement.executeUpdate();

            if (刪除筆數 == 0) {
                throw new RuntimeException("找不到此使用者，或你沒有權限刪除");
            }

        } catch (SQLException e) {
            throw new RuntimeException("刪除使用者失敗", e);
        }
    }*/

    private User 組裝User(ResultSet result) throws SQLException {
        return new User(
                result.getInt("id"),
                result.getString("email"),
                result.getString("password"),
                result.getInt("status")
        );
    }
}
