package com.project.aijobportal.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppLauncher {

    @Bean
    public CommandLineRunner openBrowser() {
        return args -> {
            String url = "http://localhost:8081/"; // change if needed

            try {
                // ⏳ Wait for server to fully start
                Thread.sleep(4000);

                String os = System.getProperty("os.name").toLowerCase();

                if (os.contains("win")) {
                    // Windows
                    Runtime.getRuntime().exec("rundll32 url.dll,FileProtocolHandler " + url);
                } else if (os.contains("mac")) {
                    // Mac
                    Runtime.getRuntime().exec("open " + url);
                } else if (os.contains("nix") || os.contains("nux")) {
                    // Linux
                    Runtime.getRuntime().exec("xdg-open " + url);
                } else {
                    System.out.println("Unsupported OS. Open manually: " + url);
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        };
    }
}