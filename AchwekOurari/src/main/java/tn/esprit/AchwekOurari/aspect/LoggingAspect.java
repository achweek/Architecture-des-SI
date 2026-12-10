package tn.esprit.AchwekOurari.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Slf4j
@Aspect
@Component
public class LoggingAspect {
    @Pointcut("execution(* tn.esprit.AchwekOurari..*ServiceImpl.*(..))")
    public void coucheService(){}


    @Before("coucheService()")
    public void logEntree(JoinPoint joinPoint){
        log.info(">> Appel de {}() avec arguments = {}",
                joinPoint.getSignature().getName(),
                Arrays.toString(joinPoint.getArgs()));

    }

}
