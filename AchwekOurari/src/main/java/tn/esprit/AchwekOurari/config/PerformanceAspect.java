package tn.esprit.AchwekOurari.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    @Around("execution(* tn.esprit.AchwekOurari.Services..*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = pjp.proceed();
        long elapsedTime = System.currentTimeMillis() - start;

        String methodName = pjp.getSignature().getName();
        log.info("[Achwek Ourari] Temps d'exécution de {} : {} ms", methodName, elapsedTime);

        if (elapsedTime > 1000) {
            log.warn("[Achwek Ourari] ALERTE PERFORMANCE : La méthode {} a dépassé 1000 ms ({} ms)", methodName, elapsedTime);
        }

        return result;
    }
}
