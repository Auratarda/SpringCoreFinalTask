package com.svasilev;

import com.svasilev.config.AppConfig;
import com.svasilev.console.ConsoleListener;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class App {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
        var consoleListener = context.getBean(ConsoleListener.class);
        consoleListener.init();
    }
}
