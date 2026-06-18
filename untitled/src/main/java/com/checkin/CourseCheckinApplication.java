package com.checkin;

import com.checkin.ui.LoginFrame;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * 项目启动入口。
 *
 * <p>本系统是“Spring Boot 后端容器 + MyBatis 数据访问 + Swing 桌面界面”的组合：
 * Spring Boot 负责创建 Service、Mapper、配置数据源；Swing 负责展示登录和业务界面。
 * 该类的职责就是先启动 Spring 容器，再在 Swing 事件派发线程中打开登录窗口。</p>
 */
@SpringBootApplication // 声明这是 Spring Boot 应用，开启自动配置、组件扫描和配置属性加载。
@MapperScan("com.checkin.mapper") // 扫描 MyBatis Mapper 接口，使其可以被 Service 注入使用。
public class CourseCheckinApplication {
    /**
     * 应用主入口。
     *
     * @param args 命令行参数，Spring Boot 会读取其中的配置覆盖项。
     */
    public static void main(String[] args) {
        // Swing 需要图形界面环境，因此显式关闭 headless 模式，避免窗口无法创建。
        System.setProperty("java.awt.headless", "false");

        // 启动 Spring 容器：创建数据源、Mapper、Service、LoginFrame 等 Bean。
        ConfigurableApplicationContext context = SpringApplication.run(CourseCheckinApplication.class, args);

        // 所有 Swing 界面创建和更新都应放到事件派发线程，保证线程安全。
        SwingUtilities.invokeLater(() -> {
            try {
                // 使用操作系统原生风格，让窗口控件更接近用户本机系统体验。
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // 如果系统风格不可用，则继续使用 Java 默认风格，不影响业务功能。
            }

            // 从 Spring 容器中取出 LoginFrame，使登录窗口可以使用注入的认证服务。
            context.getBean(LoginFrame.class).setVisible(true);
        });
    }
}