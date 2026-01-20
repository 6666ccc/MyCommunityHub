package cn.lc.fileservice;

import io.seata.spring.annotation.GlobalTransactional;
import org.dromara.x.file.storage.spring.EnableFileStorage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient// 开启服务注册与发现功能nacos
@EnableFeignClients// 开启Feign功能
@EnableFileStorage// 开启文件存储功能

@GlobalTransactional
public class FileApplication {
    public static void main(String[] args) {
        SpringApplication.run(FileApplication.class, args);
    }
}
