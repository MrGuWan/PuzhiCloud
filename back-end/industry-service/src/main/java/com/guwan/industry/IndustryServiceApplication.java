package com.guwan.industry;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@MapperScan("com.guwan.industry.mapper")
public class IndustryServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(IndustryServiceApplication.class, args);
	}
}
