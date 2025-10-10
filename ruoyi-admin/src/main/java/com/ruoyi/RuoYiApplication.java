package com.ruoyi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

/**
 * 启动程序
 * 
 * @author ruoyi
 */
@SpringBootApplication
@ComponentScan(
    basePackages = { "com.ruoyi" },
    excludeFilters = {
        @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com\\.ruoyi\\.saas\\..*"),
        @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com\\.ruoyi\\.tenant\\..*"),
        // 排除saas相关的服务实现类
        @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = { com.ruoyi.system.service.impl.SaasTrainingRecordServiceImpl.class }),
        @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = { com.ruoyi.system.controller.SaasTrainingRecordController.class })
    }
)
public class RuoYiApplication
{
    public static void main(String[] args)
    {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(RuoYiApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  若依启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
                " .-------.       ____     __        \n" +
                " |  _ _   \\      \\   \\   /  /    \n" +
                " | ( ' )  |       \\  _. /  '       \n" +
                " |(_ o _) /        _( )_ .'         \n" +
                " | (_,_).' __  ___(_ o _)'          \n" +
                " |  |\\ \\  |  ||   |(_,_)'         \n" +
                " |  | \\ `'   /|   `-'  /           \n" +
                " |  |  \\    /  \\      /           \n" +
                " ''-'   `'-'    `-..-'              ");
    }
}
