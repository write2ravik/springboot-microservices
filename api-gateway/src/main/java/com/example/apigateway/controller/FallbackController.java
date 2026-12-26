package com.example.apigateway.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.cloud.gateway.server.mvc.common.MvcUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FallbackController {

    // @RequestMapping (not @GetMapping): the forwarded request keeps its original method (GET, POST, ...)
    @RequestMapping("/fallback/{service}")
    ProblemDetail fallback(@PathVariable String service, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE, service + " is not reachable. Try again later.");
        problem.setTitle("Service Unavailable");
        Object cause = request.getAttribute(MvcUtils.CIRCUITBREAKER_EXECUTION_EXCEPTION_ATTR);
        if (cause instanceof Throwable t) {
            problem.setProperty("reason", t.getClass().getSimpleName());   // learning only - hide in production
        }
        return problem;
    }
}
