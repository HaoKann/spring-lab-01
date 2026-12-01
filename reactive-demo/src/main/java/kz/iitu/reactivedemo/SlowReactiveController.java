package kz.iitu.reactivedemo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Map;

@RestController
public class SlowReactiveController {

    @GetMapping("/slow")
    public Mono slow() {
        return Mono.delay(Duration.ofMillis(400))
                .map(t -> Map.of(
                        "ok", true,
                        "thread", Thread.currentThread().getName()
                ));
    }

    @GetMapping("/blocking")
    public Mono blocking() throws InterruptedException {
        Thread.sleep(400);
        return Mono.just(Map.of(
                "ok", true,
                "thread", Thread.currentThread().getName()
        ));
    }

    @GetMapping("/blocking-fixed")
    public Mono blockingFixed() {
        return Mono.fromCallable(() -> {
                    Thread.sleep(400);
                    return Map.of(
                            "ok", true,
                            "thread", Thread.currentThread().getName()
                    );
                })
                .subscribeOn(Schedulers.boundedElastic());
    }
}
