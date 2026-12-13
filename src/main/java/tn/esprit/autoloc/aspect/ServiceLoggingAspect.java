package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collection;

/**
 * Aspect de journalisation et de mesure de performance sur les méthodes de la couche service.
 */
@Aspect
@Component
@Slf4j
public class ServiceLoggingAspect {

    @Pointcut("execution(* tn.esprit.autoloc.service.*.*(..))")
    public void serviceMethods() {
    }

    @Before("serviceMethods()")
    public void logBefore(JoinPoint joinPoint) {
        log.info("[AOP @Before] Appel de {} avec args={}",
                joinPoint.getSignature().toShortString(),
                Arrays.toString(joinPoint.getArgs()));
    }

    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.info("[AOP @AfterReturning] {} a retourné : {}",
                joinPoint.getSignature().toShortString(),
                summarizeResult(result));
    }

    @AfterThrowing(pointcut = "serviceMethods()", throwing = "exception")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable exception) {
        log.error("[AOP @AfterThrowing] Exception dans {} : {} - {}",
                joinPoint.getSignature().toShortString(),
                exception.getClass().getSimpleName(),
                exception.getMessage());
    }

    @After("serviceMethods()")
    public void logAfter(JoinPoint joinPoint) {
        log.info("[AOP @After] Fin d'exécution de {}",
                joinPoint.getSignature().toShortString());
    }

    @Around("serviceMethods()")
    public Object measureExecutionTime(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        long startNanos = System.nanoTime();
        try {
            return proceedingJoinPoint.proceed();
        } finally {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
            log.info("[AOP @Around] {} exécutée en {} ms",
                    proceedingJoinPoint.getSignature().toShortString(),
                    durationMs);
        }
    }

    private String summarizeResult(Object result) {
        if (result == null) {
            return "void/null";
        }
        if (result instanceof Collection<?> collection) {
            return collection.getClass().getSimpleName() + "(size=" + collection.size() + ")";
        }
        return result.toString();
    }
}
