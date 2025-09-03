package com.example.demo.listener;

import com.example.demo.service.QualifierService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ApplicationStartupListener {
    
    private static final Logger logger = LoggerFactory.getLogger(ApplicationStartupListener.class);
    
    @Autowired
    private QualifierService qualifierService;
    
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        logger.info("Application is ready. Starting Bajaj Finserv Health Qualifier flow...");
        
        // Execute the qualifier flow in a separate thread to avoid blocking startup
        new Thread(() -> {
            try {
                // Small delay to ensure all beans are fully initialized
                Thread.sleep(2000);
                qualifierService.executeQualifierFlow();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("Qualifier flow thread interrupted", e);
            } catch (Exception e) {
                logger.error("Error executing qualifier flow", e);
            }
        }).start();
    }
}
