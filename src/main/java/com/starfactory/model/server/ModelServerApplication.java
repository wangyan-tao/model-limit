package com.starfactory.model.server;

import com.github.lianjiatech.retrofit.spring.boot.core.RetrofitScan;
import com.starfactory.model.server.utils.SpringApplicationContextUtil;
import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 *
 *
 */
@Slf4j
@EnableDiscoveryClient
@EnableScheduling
@EnableTransactionManagement
@EnableConfigurationProperties
@EnableEncryptableProperties
@SpringBootApplication(scanBasePackages = {"com.starfactory.model.server"})
@RetrofitScan({"com.starfactory.model.server"})
public class ModelServerApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext applicationContext;
        try {
            applicationContext = SpringApplication.run(ModelServerApplication.class, args);
            SpringApplicationContextUtil.setApplicationContext(applicationContext);

            System.out.println("Server startup done.");
        } catch (Exception e) {
            log.error("服务启动报错", e);
            return;
        }

        Environment env = applicationContext.getEnvironment();
        String port = env.getProperty("server.port");
        String path = env.getProperty("server.servlet.context-path");
        if (StringUtils.isEmpty(path)) {
            path = "";
        }
        System.out.println("\n----------------------------------------------------------\n\t" +
                "Application is running! Access URLs:\n\t" +
                "Ping: \t\thttp://localhost:" + port + path + "/ping.html\n\t" +
                "----------------------------------------------------------");
    }
}
