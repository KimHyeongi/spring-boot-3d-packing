package com.tistory.eclipse4j.pack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication(
        scanBasePackages = {
                "com.tistory.eclipse4j.pack"
        }
)
public class SpringBoot3dBinPackingApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringBoot3dBinPackingApplication.class, args);
    }

}
