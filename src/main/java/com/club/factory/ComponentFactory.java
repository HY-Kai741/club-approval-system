package com.club.factory;

import com.club.util.AppLog;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 工厂基础设施：登记表保存“接口 → 实现类名”，调用方只请求接口。
 * 只缓存无状态对象；产品不能保存连接、当前用户或请求参数。
 */
final class ComponentFactory {
    private final Map<Class<?>, String> implementations;
    private final ConcurrentHashMap<Class<?>, Object> instances = new ConcurrentHashMap<>();

    ComponentFactory(Map<Class<?>, String> implementations) {
        this.implementations = Map.copyOf(implementations);
    }

    <T> T get(Class<T> contract) {
        if (contract == null || !contract.isInterface() || !implementations.containsKey(contract)) {
            throw new IllegalArgumentException("工厂仅接受已登记的接口类型");
        }
        return contract.cast(instances.computeIfAbsent(contract, this::create));
    }

    private Object create(Class<?> contract) {
        String name = implementations.get(contract);
        try {
            Class<?> implementation = Class.forName(name);
            if (!contract.isAssignableFrom(implementation)) {
                throw new IllegalStateException(name + " 未实现登记接口");
            }
            Object instance = implementation.getConstructor().newInstance();
            AppLog.get().info(() -> "工厂创建 " + contract.getSimpleName()
                    + " -> " + implementation.getSimpleName());
            return instance;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("工厂创建失败：" + name, exception);
        }
    }
}
