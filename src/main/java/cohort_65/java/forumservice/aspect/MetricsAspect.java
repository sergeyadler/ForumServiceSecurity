package cohort_65.java.forumservice.aspect;

import cohort_65.java.forumservice.accounting.dto.UserRegisterDto;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Aspect
@Component
public class MetricsAspect {

    //private final ConcurrentHashMap<String, MethodStats> metrics = new ConcurrentHashMap<>();

    private final StringRedisTemplate redis;

    public MetricsAspect(StringRedisTemplate redis) {
        this.redis = redis;
    }



    @Around("execution(* cohort_65.java.forumservice.*.service.*.*(..))")
    public Object trackMetrics(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        String hashKey = "metrics:" + methodName;
        long start = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            long ms = System.currentTimeMillis() - start;


            System.out.println("Time: " + LocalDateTime.now() + " [METRICS] " + methodName + " execution time: " + ms + "ms");

            // запись метрик в Redis
            tryWriteToRedis(hashKey, methodName, ms, null);
            return result;

        } catch (Exception ex) {
            long ms = System.currentTimeMillis() - start;
            System.out.println("Time: " + LocalDateTime.now() + " [ERROR] " + methodName + " failed after " + ms + "ms with " + ex.getClass().getSimpleName());
            tryWriteToRedis(hashKey, methodName, ms, ex);
            throw ex;
        }
    }


    private void tryWriteToRedis(String hashKey, String method, long ms, Exception ex) {
        try {
            HashOperations<String, String, String> ops = redis.opsForHash();
            Long newCount = ops.increment(hashKey, "count", 1);
            Long newTotal = ops.increment(hashKey, "total_ms", ms);
            ops.put(hashKey, "last_ms", Long.toString(ms));
            ops.put(hashKey, "last_ts", Instant.now().toString());

            if (ex != null) {
                ops.increment(hashKey, "errors", 1);
                ops.put(hashKey, "last_error", ex.getClass().getSimpleName());
            }
            redis.expire(hashKey, 7, TimeUnit.DAYS);


            Map<String, String> event = new HashMap<>();
            event.put("method", method);
            event.put("ms", Long.toString(ms));
            event.put("ok", ex == null ? "1" : "0");
            if (ex != null) event.put("exception", ex.getClass().getSimpleName());
            redis.opsForStream().add("metrics:calls", event);

            double avg = newCount > 0
                    ? newTotal.doubleValue() / newCount.doubleValue()
                    : ms;
            redis.opsForZSet().add("metrics:avg", method, avg);

        } catch (Exception ignored) {
        }
    }
//    @Before("execution(* cohort_65.java.forumservice.accounting.service.UserAccountServiceImpl.register(..))")
//    public void validateArgsForRegister(JoinPoint joinPoint) throws Throwable {
//        Object[] args = joinPoint.getArgs();
//        UserRegisterDto userRegisterDto = (UserRegisterDto) args[0];
//        if(userRegisterDto.getPassword().length() < 6){
//            throw new Exception("Password length should be at least 6 characters");
//        }
//        if(!userRegisterDto.getPassword().contains("!") ){
//            throw new Exception("Password contains only letters");
//        }
//        System.out.println("[VALIDATION] Passed validation for register");
//    }


}
