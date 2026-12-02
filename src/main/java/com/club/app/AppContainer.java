package com.club.app;

import com.club.dao.ActivityRecordDao;
import com.club.dao.ActivityTypeDao;
import com.club.dao.ApplicationDao;
import com.club.dao.ApprovalDao;
import com.club.dao.ClubDao;
import com.club.dao.FileDao;
import com.club.dao.MenuDao;
import com.club.dao.NoticeDao;
import com.club.dao.RoleDao;
import com.club.dao.StatsDao;
import com.club.dao.UserDao;
import com.club.service.ActivityService;
import com.club.service.ActivityTypeService;
import com.club.service.ApplicationAccessPolicy;
import com.club.service.ApplicationNumberGenerator;
import com.club.service.ApplicationService;
import com.club.service.ApplicationValidator;
import com.club.service.ApprovalService;
import com.club.service.AuthService;
import com.club.service.ClubService;
import com.club.service.FileService;
import com.club.service.FileStorage;
import com.club.service.MenuService;
import com.club.service.MenuTreeBuilder;
import com.club.service.NoticeService;
import com.club.service.ProfileService;
import com.club.service.RoleService;
import com.club.service.StatsService;
import com.club.service.UserService;
import jakarta.servlet.ServletContext;

public final class AppContainer {
    public static final String CONTEXT_ATTRIBUTE = AppContainer.class.getName();

    private final AuthService authService;
    private final UserService userService;
    private final ProfileService profileService;
    private final RoleService roleService;
    private final MenuService menuService;
    private final ClubService clubService;
    private final ApplicationService applicationService;
    private final ApprovalService approvalService;
    private final ActivityService activityService;
    private final ActivityTypeService activityTypeService;
    private final NoticeService noticeService;
    private final FileService fileService;
    private final StatsService statsService;

    public AppContainer() {
        UserDao userDao = new UserDao();
        RoleDao roleDao = new RoleDao();
        MenuDao menuDao = new MenuDao();
        ClubDao clubDao = new ClubDao();
        ActivityTypeDao activityTypeDao = new ActivityTypeDao();
        ApplicationDao applicationDao = new ApplicationDao();
        ApprovalDao approvalDao = new ApprovalDao();
        ActivityRecordDao activityRecordDao = new ActivityRecordDao();
        NoticeDao noticeDao = new NoticeDao();
        FileDao fileDao = new FileDao();
        StatsDao statsDao = new StatsDao();
        MenuTreeBuilder menuTreeBuilder = new MenuTreeBuilder();

        authService = new AuthService(userDao, menuDao, menuTreeBuilder);
        userService = new UserService(userDao, roleDao);
        profileService = new ProfileService(userDao);
        roleService = new RoleService(roleDao, menuDao);
        menuService = new MenuService(menuDao, menuTreeBuilder);
        clubService = new ClubService(clubDao, userDao);
        applicationService = new ApplicationService(applicationDao, approvalDao, clubDao,
                activityTypeDao, new ApplicationAccessPolicy(clubDao), new ApplicationValidator(),
                new ApplicationNumberGenerator(applicationDao));
        approvalService = new ApprovalService(applicationDao, approvalDao, activityRecordDao, clubDao);
        activityService = new ActivityService(activityRecordDao);
        activityTypeService = new ActivityTypeService(activityTypeDao);
        noticeService = new NoticeService(noticeDao);
        fileService = new FileService(fileDao, new FileStorage());
        statsService = new StatsService(statsDao);
    }

    public static AppContainer from(ServletContext context) {
        Object value = context.getAttribute(CONTEXT_ATTRIBUTE);
        if (value instanceof AppContainer container) {
            return container;
        }
        throw new IllegalStateException("应用依赖尚未初始化");
    }

    public AuthService authService() {
        return authService;
    }

    public UserService userService() {
        return userService;
    }

    public ProfileService profileService() {
        return profileService;
    }

    public RoleService roleService() {
        return roleService;
    }

    public MenuService menuService() {
        return menuService;
    }

    public ClubService clubService() {
        return clubService;
    }

    public ApplicationService applicationService() {
        return applicationService;
    }

    public ApprovalService approvalService() {
        return approvalService;
    }

    public ActivityService activityService() {
        return activityService;
    }

    public ActivityTypeService activityTypeService() {
        return activityTypeService;
    }

    public NoticeService noticeService() {
        return noticeService;
    }

    public FileService fileService() {
        return fileService;
    }

    public StatsService statsService() {
        return statsService;
    }
}
