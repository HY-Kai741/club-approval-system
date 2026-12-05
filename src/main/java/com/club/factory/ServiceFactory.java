package com.club.factory;

import com.club.service.ActivityServiceInterface;
import com.club.service.ActivityTypeServiceInterface;
import com.club.service.ApplicationServiceInterface;
import com.club.service.ApprovalServiceInterface;
import com.club.service.AuthServiceInterface;
import com.club.service.ClubServiceInterface;
import com.club.service.FileServiceInterface;
import com.club.service.MenuServiceInterface;
import com.club.service.NoticeServiceInterface;
import com.club.service.ProfileServiceInterface;
import com.club.service.RoleServiceInterface;
import com.club.service.StatsServiceInterface;
import com.club.service.UserServiceInterface;

import java.util.Map;

/**
 * Servlet 从这里取得 Service 接口；Service 再通过 DaoFactory 取得 DAO 依赖。
 */
public final class ServiceFactory {
    private static final ServiceFactory INSTANCE = new ServiceFactory();

    private final ComponentFactory products = new ComponentFactory(Map.ofEntries(
            Map.entry(AuthServiceInterface.class, "com.club.service.AuthService"),
            Map.entry(UserServiceInterface.class, "com.club.service.UserService"),
            Map.entry(ProfileServiceInterface.class, "com.club.service.ProfileService"),
            Map.entry(RoleServiceInterface.class, "com.club.service.RoleService"),
            Map.entry(MenuServiceInterface.class, "com.club.service.MenuService"),
            Map.entry(ClubServiceInterface.class, "com.club.service.ClubService"),
            Map.entry(ApplicationServiceInterface.class, "com.club.service.ApplicationService"),
            Map.entry(ApprovalServiceInterface.class, "com.club.service.ApprovalService"),
            Map.entry(ActivityServiceInterface.class, "com.club.service.ActivityService"),
            Map.entry(ActivityTypeServiceInterface.class, "com.club.service.ActivityTypeService"),
            Map.entry(NoticeServiceInterface.class, "com.club.service.NoticeService"),
            Map.entry(FileServiceInterface.class, "com.club.service.FileService"),
            Map.entry(StatsServiceInterface.class, "com.club.service.StatsService")));

    private ServiceFactory() {
    }

    public static ServiceFactory getInstance() {
        return INSTANCE;
    }

    public <T> T getService(Class<T> type) {
        return products.get(type);
    }

    public AuthServiceInterface getAuthService() {
        return getService(AuthServiceInterface.class);
    }

    public UserServiceInterface getUserService() {
        return getService(UserServiceInterface.class);
    }

    public ProfileServiceInterface getProfileService() {
        return getService(ProfileServiceInterface.class);
    }

    public RoleServiceInterface getRoleService() {
        return getService(RoleServiceInterface.class);
    }

    public MenuServiceInterface getMenuService() {
        return getService(MenuServiceInterface.class);
    }

    public ClubServiceInterface getClubService() {
        return getService(ClubServiceInterface.class);
    }

    public ApplicationServiceInterface getApplicationService() {
        return getService(ApplicationServiceInterface.class);
    }

    public ApprovalServiceInterface getApprovalService() {
        return getService(ApprovalServiceInterface.class);
    }

    public ActivityServiceInterface getActivityService() {
        return getService(ActivityServiceInterface.class);
    }

    public ActivityTypeServiceInterface getActivityTypeService() {
        return getService(ActivityTypeServiceInterface.class);
    }

    public NoticeServiceInterface getNoticeService() {
        return getService(NoticeServiceInterface.class);
    }

    public FileServiceInterface getFileService() {
        return getService(FileServiceInterface.class);
    }

    public StatsServiceInterface getStatsService() {
        return getService(StatsServiceInterface.class);
    }
}
