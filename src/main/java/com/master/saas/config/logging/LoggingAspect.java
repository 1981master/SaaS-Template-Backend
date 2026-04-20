package com.master.saas.config.logging;

import com.fasterxml.jackson.core.StreamWriteConstraints;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Aspect
@Component
@Profile("dev")
public class LoggingAspect {

//    private final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);
//    private final ObjectMapper mapper;
//
//    public LoggingAspect() {
//        mapper = new ObjectMapper();
//        mapper.registerModule(new JavaTimeModule());
//        mapper.enable(SerializationFeature.INDENT_OUTPUT);
//
//        // Increase max nesting depth
//        mapper.getFactory().setStreamWriteConstraints(
//                StreamWriteConstraints.builder()
//                        .maxNestingDepth(5000)
//                        .build()
//        );
//    }
//
//    @Pointcut("within(com.master.saas.controller..*) || " +
//            "within(com.master.saas.service..*) || " +
//            "within(com.master.saas.repository..*)")
//    public void appPackagePointcut() {}
//
//    @Before("appPackagePointcut()")
//    public void logBefore(JoinPoint joinPoint) {
//        Object[] args = joinPoint.getArgs();
//        StringBuilder filteredArgs = new StringBuilder();
//
//        for (Object arg : args) {
//            if (arg instanceof String s && isJwt(s)) {
//                filteredArgs.append("[filtered]");
//            } else {
//                filteredArgs.append(arg);
//            }
//            filteredArgs.append(", ");
//        }
//
//        logger.info("Calling {} with args [{}]", joinPoint.getSignature().toShortString(), filteredArgs.toString());
//    }
//
//    @AfterReturning(pointcut = "appPackagePointcut()", returning = "result")
//    public void logAfterReturning(JoinPoint joinPoint, Object result) {
//        Object filteredResult = result;
//
//        try {
//            // Filter token in Maps
//            if (result instanceof Map<?, ?> map && map.containsKey("token")) {
//                @SuppressWarnings("unchecked")
//                Map<String, Object> copy = new HashMap<>((Map<String, Object>) map);
//                copy.put("token", "[filtered]");
//                filteredResult = copy;
//            } else if (result != null && result.toString().contains("token")) {
//                filteredResult = "[filtered LoginResponse]";
//            }
//
//            // Try full JSON serialization
//            String jsonResult = mapper.writeValueAsString(filteredResult);
//            logger.info("Returned from {}:\n{}", joinPoint.getSignature().toShortString(), jsonResult);
//
//        } catch (Exception e) {
//            // Logging should never break the application
//            logger.warn("Could not fully serialize result, falling back to toString()", e);
//            try {
//                logger.info("Returned from {}: {}", joinPoint.getSignature().toShortString(),
//                        filteredResult != null ? filteredResult.toString() : "null");
//            } catch (Exception inner) {
//                logger.info("Returned from {}: [unserializable object]", joinPoint.getSignature().toShortString());
//            }
//        }
//    }
//
//    private boolean isJwt(String s) {
//        return s != null && s.split("\\.").length == 3;
//    }
}