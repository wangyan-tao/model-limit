package com.starfactory.model.server.utils;

import org.springframework.context.ApplicationContext;

/**
 * 从Spring上下文取出Bean工具类
 *
 **/
public class SpringApplicationContextUtil {

    private static ApplicationContext applicationContext = null;

    public static void setApplicationContext(ApplicationContext applicationContext) throws Exception {
        if (SpringApplicationContextUtil.applicationContext == null) {
            SpringApplicationContextUtil.applicationContext = applicationContext;
        }
    }

    /**
     * 获取applicationContext
     *
     * @return org.springframework.context.ApplicationContext
     * @author qiulijun
     * @creed: Talk is cheap,show me the code
     * @date 2019/8/2 14:04
     */
    public static ApplicationContext getApplicationContext() {
        return applicationContext;
    }

    /**
     * 通过name获取 Bean.
     *
     * @param name
     * @return
     * @author qiulijun
     * @creed: Talk is cheap,show me the code
     * @date 2019/8/2 12:00
     */
    public static Object getBean(String name) {
        return getApplicationContext().getBean(name);
    }

    /**
     * 通过class获取Bean.
     *
     * @param clazz
     * @return
     * @author qiulijun
     * @creed: Talk is cheap,show me the code
     * @date 2019/8/2 12:00
     */
    public static <T> T getBean(Class<T> clazz) {
        return getApplicationContext().getBean(clazz);
    }

    /**
     * 通过name,以及Clazz返回指定的Bean
     *
     * @param clazz
     * @param name
     * @return T
     * @author qiulijun
     * @creed: Talk is cheap,show me the code
     * @date 2019/8/2 12:01
     */
    public static <T> T getBean(String name, Class<T> clazz) {
        return getApplicationContext().getBean(name, clazz);
    }
}
