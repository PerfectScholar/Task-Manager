package tw.perfectscholar.task_manager.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import tw.perfectscholar.task_manager.model.LoginUser;
import tw.perfectscholar.task_manager.model.User;
import tw.perfectscholar.task_manager.model.UserDraft;
import tw.perfectscholar.task_manager.service.UserService;

@CrossOrigin(
        origins = "http://localhost:5173",
        allowCredentials = "true"
)

@RestController
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public String 查看目前使用者(HttpSession session) {
        LoginUser 使用者 = (LoginUser) session.getAttribute("目前登入使用者");
        if (使用者 == null) {
            throw new RuntimeException("尚未登入");
        }
        return 使用者.email;
    }
    @PostMapping("/register")
    public String 註冊(@RequestBody UserDraft 使用者資料) {
        userService.註冊(使用者資料);
        return "註冊成功";
    }
    @PostMapping("/login")
    public String 登入(@RequestBody UserDraft 登入資料, HttpSession session) {
        User 使用者 = userService.登入(登入資料);
        LoginUser 目前登入使用者 = new LoginUser(使用者.id, 使用者.email);
        session.setAttribute("目前登入使用者", 目前登入使用者);
        return 目前登入使用者.email;
    }
    @PostMapping("/logout")
    public String 登出(HttpSession session) {session.invalidate();
        return "登出成功";
    }
}
