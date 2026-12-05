package com.club;

import com.club.dao.ActivityRecordDaoInterface;
import com.club.dao.ActivityTypeDaoInterface;
import com.club.dao.ApplicationDaoInterface;
import com.club.dao.ApprovalDaoInterface;
import com.club.dao.ClubDaoInterface;
import com.club.dao.FileDaoInterface;
import com.club.dao.MenuDaoInterface;
import com.club.dao.NoticeDaoInterface;
import com.club.dao.RoleDaoInterface;
import com.club.dao.StatsDaoInterface;
import com.club.dao.TransactionManagerInterface;
import com.club.dao.UserDaoInterface;
import com.club.factory.DaoFactory;
import com.club.factory.ServiceFactory;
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
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayerContractTest {
    private static final List<Class<?>> DAO_CONTRACTS = List.of(
            ActivityRecordDaoInterface.class, ActivityTypeDaoInterface.class,
            ApplicationDaoInterface.class, ApprovalDaoInterface.class, ClubDaoInterface.class,
            FileDaoInterface.class, MenuDaoInterface.class, NoticeDaoInterface.class,
            RoleDaoInterface.class, StatsDaoInterface.class, TransactionManagerInterface.class,
            UserDaoInterface.class);

    private static final List<Class<?>> SERVICE_CONTRACTS = List.of(
            ActivityServiceInterface.class, ActivityTypeServiceInterface.class,
            ApplicationServiceInterface.class, ApprovalServiceInterface.class,
            AuthServiceInterface.class, ClubServiceInterface.class, FileServiceInterface.class,
            MenuServiceInterface.class, NoticeServiceInterface.class, ProfileServiceInterface.class,
            RoleServiceInterface.class, StatsServiceInterface.class, UserServiceInterface.class);

    @Test
    void everyDaoContractIsRegisteredAndImplemented() {
        for (Class<?> contract : DAO_CONTRACTS) {
            assertTrue(contract.isInterface(), contract.getName() + " 必须是 interface");
            Object implementation = DaoFactory.getInstance().getDao(contract);
            assertTrue(contract.isAssignableFrom(implementation.getClass()),
                    implementation.getClass().getName() + " 必须实现 " + contract.getName());
        }
    }

    @Test
    void everyServiceContractIsRegisteredAndImplemented() throws NoSuchMethodException {
        for (Class<?> contract : SERVICE_CONTRACTS) {
            assertTrue(contract.isInterface(), contract.getName() + " 必须是 interface");
            Object implementation = ServiceFactory.getInstance().getService(contract);
            assertTrue(contract.isAssignableFrom(implementation.getClass()),
                    implementation.getClass().getName() + " 必须实现 " + contract.getName());
            assertTrue(Modifier.isPublic(implementation.getClass().getConstructor().getModifiers()),
                    implementation.getClass().getName() + " 必须有无参构造器供工厂创建");
        }
    }

    @Test
    void serviceContractsDoNotExposeWebOrJdbcTypes() {
        for (Class<?> contract : SERVICE_CONTRACTS) {
            assertFalse(contract.getPackageName().contains(".impl"), contract.getName());
            for (Method method : contract.getDeclaredMethods()) {
                assertTransportNeutral(contract, method);
            }
        }
    }

    private void assertTransportNeutral(Class<?> contract, Method method) {
        String signature = method.toString();
        assertFalse(signature.contains("jakarta.servlet"), contract.getName() + " 不应依赖 Servlet API");
        assertFalse(signature.contains("java.sql"), contract.getName() + " 不应暴露 JDBC 类型");
    }
}
