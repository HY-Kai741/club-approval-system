package com.club.factory;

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

import java.util.Map;

/**
 * DAO 的统一入口：实现类在第一次请求时按接口创建并缓存。
 */
public final class DaoFactory {
    private static final DaoFactory INSTANCE = new DaoFactory();

    private final ComponentFactory products = new ComponentFactory(Map.ofEntries(
            Map.entry(UserDaoInterface.class, "com.club.dao.UserDao"),
            Map.entry(RoleDaoInterface.class, "com.club.dao.RoleDao"),
            Map.entry(MenuDaoInterface.class, "com.club.dao.MenuDao"),
            Map.entry(ClubDaoInterface.class, "com.club.dao.ClubDao"),
            Map.entry(ActivityTypeDaoInterface.class, "com.club.dao.ActivityTypeDao"),
            Map.entry(ActivityRecordDaoInterface.class, "com.club.dao.ActivityRecordDao"),
            Map.entry(ApplicationDaoInterface.class, "com.club.dao.ApplicationDao"),
            Map.entry(ApprovalDaoInterface.class, "com.club.dao.ApprovalDao"),
            Map.entry(NoticeDaoInterface.class, "com.club.dao.NoticeDao"),
            Map.entry(FileDaoInterface.class, "com.club.dao.FileDao"),
            Map.entry(StatsDaoInterface.class, "com.club.dao.StatsDao"),
            Map.entry(TransactionManagerInterface.class, "com.club.dao.TransactionManager")));

    private DaoFactory() {
    }

    public static DaoFactory getInstance() {
        return INSTANCE;
    }

    public <T> T getDao(Class<T> type) {
        return products.get(type);
    }

    public UserDaoInterface getUserDao() {
        return getDao(UserDaoInterface.class);
    }

    public RoleDaoInterface getRoleDao() {
        return getDao(RoleDaoInterface.class);
    }

    public MenuDaoInterface getMenuDao() {
        return getDao(MenuDaoInterface.class);
    }

    public ClubDaoInterface getClubDao() {
        return getDao(ClubDaoInterface.class);
    }

    public ActivityTypeDaoInterface getActivityTypeDao() {
        return getDao(ActivityTypeDaoInterface.class);
    }

    public ActivityRecordDaoInterface getActivityRecordDao() {
        return getDao(ActivityRecordDaoInterface.class);
    }

    public ApplicationDaoInterface getApplicationDao() {
        return getDao(ApplicationDaoInterface.class);
    }

    public ApprovalDaoInterface getApprovalDao() {
        return getDao(ApprovalDaoInterface.class);
    }

    public NoticeDaoInterface getNoticeDao() {
        return getDao(NoticeDaoInterface.class);
    }

    public FileDaoInterface getFileDao() {
        return getDao(FileDaoInterface.class);
    }

    public StatsDaoInterface getStatsDao() {
        return getDao(StatsDaoInterface.class);
    }

    public TransactionManagerInterface getTransactionManager() {
        return getDao(TransactionManagerInterface.class);
    }
}
