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
import com.club.dao.TransactionManager;
import com.club.dao.UserDao;
import com.club.dao.jdbc.JdbcActivityRecordDao;
import com.club.dao.jdbc.JdbcActivityTypeDao;
import com.club.dao.jdbc.JdbcApplicationDao;
import com.club.dao.jdbc.JdbcApprovalDao;
import com.club.dao.jdbc.JdbcClubDao;
import com.club.dao.jdbc.JdbcFileDao;
import com.club.dao.jdbc.JdbcMenuDao;
import com.club.dao.jdbc.JdbcNoticeDao;
import com.club.dao.jdbc.JdbcRoleDao;
import com.club.dao.jdbc.JdbcStatsDao;
import com.club.dao.jdbc.JdbcTransactionManager;
import com.club.dao.jdbc.JdbcUserDao;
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
import com.club.service.impl.ActivityServiceImpl;
import com.club.service.impl.ActivityTypeServiceImpl;
import com.club.service.impl.ApplicationServiceImpl;
import com.club.service.impl.ApprovalServiceImpl;
import com.club.service.impl.AuthServiceImpl;
import com.club.service.impl.ClubServiceImpl;
import com.club.service.impl.FileServiceImpl;
import com.club.service.impl.MenuServiceImpl;
import com.club.service.impl.NoticeServiceImpl;
import com.club.service.impl.ProfileServiceImpl;
import com.club.service.impl.RoleServiceImpl;
import com.club.service.impl.StatsServiceImpl;
import com.club.service.impl.UserServiceImpl;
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
        UserDao userDao = new JdbcUserDao();
        RoleDao roleDao = new JdbcRoleDao();
        MenuDao menuDao = new JdbcMenuDao();
        ClubDao clubDao = new JdbcClubDao();
        ActivityTypeDao activityTypeDao = new JdbcActivityTypeDao();
        ApplicationDao applicationDao = new JdbcApplicationDao();
        ApprovalDao approvalDao = new JdbcApprovalDao();
        ActivityRecordDao activityRecordDao = new JdbcActivityRecordDao();
        NoticeDao noticeDao = new JdbcNoticeDao();
        FileDao fileDao = new JdbcFileDao();
        StatsDao statsDao = new JdbcStatsDao();
        TransactionManager transactionManager = new JdbcTransactionManager();
        MenuTreeBuilder menuTreeBuilder = new MenuTreeBuilder();

        authService = new AuthServiceImpl(userDao, menuDao, menuTreeBuilder);
        userService = new UserServiceImpl(userDao, roleDao, transactionManager);
        profileService = new ProfileServiceImpl(userDao);
        roleService = new RoleServiceImpl(roleDao, menuDao);
        menuService = new MenuServiceImpl(menuDao, menuTreeBuilder);
        clubService = new ClubServiceImpl(clubDao, userDao);
        applicationService = new ApplicationServiceImpl(applicationDao, approvalDao, clubDao,
                activityTypeDao, new ApplicationAccessPolicy(clubDao), new ApplicationValidator(),
                new ApplicationNumberGenerator(applicationDao));
        approvalService = new ApprovalServiceImpl(applicationDao, approvalDao, activityRecordDao,
                clubDao, transactionManager);
        activityService = new ActivityServiceImpl(activityRecordDao);
        activityTypeService = new ActivityTypeServiceImpl(activityTypeDao);
        noticeService = new NoticeServiceImpl(noticeDao);
        fileService = new FileServiceImpl(fileDao, new FileStorage());
        statsService = new StatsServiceImpl(statsDao);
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
