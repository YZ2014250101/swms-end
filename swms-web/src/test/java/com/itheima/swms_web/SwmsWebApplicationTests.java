package com.itheima.swms_web;

import org.junit.jupiter.api.Test;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@MapperScan("com.itheima.swms_web.mapper")
class SwmsWebApplicationTests {

	@Test
	void contextLoads() {
	}

}
