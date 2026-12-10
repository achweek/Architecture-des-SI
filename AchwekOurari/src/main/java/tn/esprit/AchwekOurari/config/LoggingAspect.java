package tn.esprit.AchwekOurari.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component("configLoggingAspect")
@Slf4j
public class LoggingAspect {

    @Before("execution(* tn.esprit.AchwekOurari.Services..*(..))")
    public void logMethodEntry(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        log.info("[Achwek Ourari] Début méthode : {} | Paramètres : {}", methodName, Arrays.toString(args));
    }

    @After("execution(* tn.esprit.AchwekOurari.Services..*(..))")
    public void logMethodExit(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        log.info("[Achwek Ourari] Fin méthode : {}", methodName);
    }
}
