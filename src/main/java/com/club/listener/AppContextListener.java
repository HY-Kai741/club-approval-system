package com.club.listener;

import com.club.app.AppContainer;
import com.club.common.AppLog;
import com.club.common.Db;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.nio.file.Path;

@WebListener
public class AppContextListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        String base = System.getProperty("catalina.base", System.getProperty("user.dir"));
        AppLog.init(Path.of(base, "logs", "club-approval").toString());
        Db.init();
        event.getServletContext().setAttribute(AppContainer.CONTEXT_ATTRIBUTE, new AppContainer());
        AppLog.get().info("高校社团活动申请与审批管理系统启动完成");
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        event.getServletContext().removeAttribute(AppContainer.CONTEXT_ATTRIBUTE);
        AppLog.get().info("高校社团活动申请与审批管理系统停止");
    }
}
