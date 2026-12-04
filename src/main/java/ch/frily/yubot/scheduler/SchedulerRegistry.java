package ch.frily.yubot.scheduler;

import ch.frily.yubot.exception.ExceptionHandler;
import com.cronutils.model.Cron;
import com.cronutils.model.CronType;
import com.cronutils.model.definition.CronDefinitionBuilder;
import com.cronutils.model.time.ExecutionTime;
import com.cronutils.parser.CronParser;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
public class SchedulerRegistry {

    /**
     * The package name where the scheduler resources are located.<br>
     * ⚠️ Not using this as a package name will result in the schedulers not being registered and therefore unavailable to use!
     * @since v2.6.0
     */
    public static final String REGISTRY_PACKAGE_LOCATION = "schedule";

    private static SchedulerRegistry instance;

    private static final ScheduledExecutorService executor =
            Executors.newScheduledThreadPool(4);

    private static final CronParser PARSER =
            new CronParser(CronDefinitionBuilder.instanceDefinitionFor(CronType.UNIX));

    public static SchedulerRegistry getInstance() {
        if (instance == null) {
            instance = new SchedulerRegistry();
        }
        return instance;
    }

    public void register(List<IScheduler> schedulers) {
        schedulers.forEach(scheduler -> {
            scheduleNext(scheduler);
            log.info("Registered scheduler: '{}' ({}).",
                    scheduler.getClass().getSimpleName(), scheduler.cronExpression());
        });
    }

    private static void scheduleNext(IScheduler scheduler) {
        Cron cron = PARSER.parse(scheduler.cronExpression());
        ExecutionTime executionTime = ExecutionTime.forCron(cron);

        ZonedDateTime now = ZonedDateTime.now();
        Optional<ZonedDateTime> next = executionTime.nextExecution(now);

        if (next.isEmpty()) {
            log.warn("Keine nächste Ausführungszeit für {} gefunden",
                    scheduler.getClass().getSimpleName());
            return;
        }

        long delayMs = Duration.between(now, next.get()).toMillis();

        executor.schedule(() -> {
            try {
                scheduler.execute();
            } catch (Exception e) {
                ExceptionHandler.handle(e);
            } finally {
                scheduleNext(scheduler);
            }
        }, delayMs, TimeUnit.MILLISECONDS);
    }
}