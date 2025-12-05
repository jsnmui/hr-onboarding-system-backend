package com.beaconfire.housingservice.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class ExceptionHandlingAspect {

  private static final Logger logger = LoggerFactory.getLogger(ExceptionHandlingAspect.class);

  @Around("execution(* com.beaconfire.housingservice.service..*(..))")
  public Object logAndHandleExceptions(ProceedingJoinPoint joinPoint) throws Throwable {
    // Log method entry
    logger.info(
        "Entering method: {} with arguments = {}",
        joinPoint.getSignature(),
        Arrays.toString(joinPoint.getArgs()));

    try {
      Object result = joinPoint.proceed();

      // Optionally log return value
      logger.info("Method {} returned: {}", joinPoint.getSignature(), result);
      return result;

    } catch (RuntimeException ex) {
      logger.error(
          "Exception in method: {} | Cause: {}", joinPoint.getSignature(), ex.getMessage());
      throw ex;
    }
  }
}
