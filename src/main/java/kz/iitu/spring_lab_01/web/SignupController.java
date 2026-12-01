package kz.iitu.spring_lab_01.web;

import kz.iitu.spring_lab_01.service.SignupService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/signup")
public class SignupController {

    private final SignupService signupService;

    public SignupController(SignupService signupService) {
        this.signupService = signupService;
    }

    public record SignupRequest(String email, String fullName) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> signup(@RequestBody SignupRequest req) {
        Long id = signupService.signup(req.email(), req.fullName());
        return Map.of("memberId", id, "status", "registered");
    }

    @PostMapping("/self-invocation")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> signupBroken(@RequestBody SignupRequest req) {
        Long id = signupService.signupWithSelfInvocation(req.email(), req.fullName());
        return Map.of("memberId", id, "status", "registered-self-invocation");
    }
}
