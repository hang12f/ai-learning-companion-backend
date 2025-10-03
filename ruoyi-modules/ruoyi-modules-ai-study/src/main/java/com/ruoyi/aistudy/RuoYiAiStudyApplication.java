package com.ruoyi.aistudy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.mybatis.spring.annotation.MapperScan;
import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;

/**
 * AI学习计划生成模块
 * 
 * @author ruoyi
 */
@EnableCustomConfig
@EnableRyFeignClients
@EnableScheduling
@MapperScan("com.ruoyi.aistudy.mapper")
@SpringBootApplication
public class RuoYiAiStudyApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(RuoYiAiStudyApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  AI学习计划生成模块启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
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