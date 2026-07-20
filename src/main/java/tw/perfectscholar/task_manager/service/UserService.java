package tw.perfectscholar.task_manager.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tw.perfectscholar.task_manager.model.User;
import tw.perfectscholar.task_manager.model.UserDraft;
import tw.perfectscholar.task_manager.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private void 檢查使用者資料是否合法(UserDraft 使用者資料) {
        if (使用者資料.email == null
                || 使用者資料.email.isBlank()) {
            throw new RuntimeException("Email不能空白");
        }
        if (!使用者資料.email.contains("@")) {
            throw new RuntimeException("Email格式錯誤");
        }
        if (使用者資料.password == null
                || 使用者資料.password.isBlank()) {
            throw new RuntimeException("密碼不能空白");
        }
        if (使用者資料.password.length() < 8) {
            throw new RuntimeException("密碼至少需要8個字元");
        }
    }
    public void 註冊(UserDraft 使用者資料) {
        檢查使用者資料是否合法(使用者資料);
        User 已存在使用者 = userRepository.以Email查詢(使用者資料.email);
        if (已存在使用者 != null) {
            throw new RuntimeException("此Email已經被註冊");
        }

        String 雜湊後密碼 = passwordEncoder.encode(使用者資料.password);
        UserDraft 已雜湊使用者資料 = new UserDraft(使用者資料.email, 雜湊後密碼);
        userRepository.User新增(已雜湊使用者資料);
    }
    public User 登入(UserDraft 登入資料) {
        檢查使用者資料是否合法(登入資料);
        User 使用者 = userRepository.以Email查詢(登入資料.email);
        if (使用者 == null) {
            throw new RuntimeException("帳號或密碼錯誤");
        }
        boolean 密碼正確 = passwordEncoder.matches(
                登入資料.password,
                使用者.password);

        if (!密碼正確) {
            throw new RuntimeException("帳號或密碼錯誤");
        }
        return 使用者;
    }
}