package com.club;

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
import com.club.service.ApplicationService;
import com.club.service.ApprovalService;
import com.club.service.AuthService;
import com.club.service.ClubService;
import com.club.service.FileService;
import com.club.service.MenuService;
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
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayerContractTest {
    private static final Map<Class<?>, Class<?>> DAO_IMPLEMENTATIONS = new LinkedHashMap<>();
    private static final Map<Class<?>, Class<?>> SERVICE_IMPLEMENTATIONS = new LinkedHashMap<>();

    static {
        DAO_IMPLEMENTATIONS.put(ActivityRecordDao.class, JdbcActivityRecordDao.class);
        DAO_IMPLEMENTATIONS.put(ActivityTypeDao.class, JdbcActivityTypeDao.class);
        DAO_IMPLEMENTATIONS.put(ApplicationDao.class, JdbcApplicationDao.class);
        DAO_IMPLEMENTATIONS.put(ApprovalDao.class, JdbcApprovalDao.class);
        DAO_IMPLEMENTATIONS.put(ClubDao.class, JdbcClubDao.class);
        DAO_IMPLEMENTATIONS.put(FileDao.class, JdbcFileDao.class);
        DAO_IMPLEMENTATIONS.put(MenuDao.class, JdbcMenuDao.class);
        DAO_IMPLEMENTATIONS.put(NoticeDao.class, JdbcNoticeDao.class);
        DAO_IMPLEMENTATIONS.put(RoleDao.class, JdbcRoleDao.class);
        DAO_IMPLEMENTATIONS.put(StatsDao.class, JdbcStatsDao.class);
        DAO_IMPLEMENTATIONS.put(TransactionManager.class, JdbcTransactionManager.class);
        DAO_IMPLEMENTATIONS.put(UserDao.class, JdbcUserDao.class);

        SERVICE_IMPLEMENTATIONS.put(ActivityService.class, ActivityServiceImpl.class);
        SERVICE_IMPLEMENTATIONS.put(ActivityTypeService.class, ActivityTypeServiceImpl.class);
        SERVICE_IMPLEMENTATIONS.put(ApplicationService.class, ApplicationServiceImpl.class);
        SERVICE_IMPLEMENTATIONS.put(ApprovalService.class, ApprovalServiceImpl.class);
        SERVICE_IMPLEMENTATIONS.put(AuthService.class, AuthServiceImpl.class);
        SERVICE_IMPLEMENTATIONS.put(ClubService.class, ClubServiceImpl.class);
        SERVICE_IMPLEMENTATIONS.put(FileService.class, FileServiceImpl.class);
        SERVICE_IMPLEMENTATIONS.put(MenuService.class, MenuServiceImpl.class);
        SERVICE_IMPLEMENTATIONS.put(NoticeService.class, NoticeServiceImpl.class);
        SERVICE_IMPLEMENTATIONS.put(ProfileService.class, ProfileServiceImpl.class);
        SERVICE_IMPLEMENTATIONS.put(RoleService.class, RoleServiceImpl.class);
        SERVICE_IMPLEMENTATIONS.put(StatsService.class, StatsServiceImpl.class);
        SERVICE_IMPLEMENTATIONS.put(UserService.class, UserServiceImpl.class);
    }

    @Test
    void everyContractHasAnImplementation() {
        DAO_IMPLEMENTATIONS.forEach(this::assertImplemented);
        SERVICE_IMPLEMENTATIONS.forEach(this::assertImplemented);
    }

    @Test
    void serviceContractsDoNotExposeWebOrJdbcTypes() {
        SERVICE_IMPLEMENTATIONS.keySet().forEach(contract ->
                assertFalse(contract.getPackageName().contains(".impl"), contract.getName()));
        for (Class<?> contract : SERVICE_IMPLEMENTATIONS.keySet()) {
            for (Method method : contract.getDeclaredMethods()) {
                assertTransportNeutral(contract, method.getReturnType());
                for (Class<?> parameterType : method.getParameterTypes()) {
                    assertTransportNeutral(contract, parameterType);
                }
            }
        }
    }

    private void assertImplemented(Class<?> contract, Class<?> implementation) {
        assertTrue(contract.isInterface(), contract.getName() + " 必须是 interface");
        assertTrue(contract.isAssignableFrom(implementation),
                implementation.getName() + " 必须实现 " + contract.getName());
    }

    private void assertTransportNeutral(Class<?> contract, Class<?> type) {
        String name = type.getName();
        assertFalse(name.startsWith("jakarta.servlet"), contract.getName() + " 不应依赖 Servlet API");
        assertFalse(name.startsWith("java.sql"), contract.getName() + " 不应暴露 JDBC 类型");
    }
}
