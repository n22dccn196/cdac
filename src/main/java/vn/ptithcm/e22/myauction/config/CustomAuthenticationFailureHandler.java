package vn.ptithcm.e22.myauction.config;

import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CustomAuthenticationFailureHandler
                implements AuthenticationFailureHandler {

        private RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();

        @Override
        public void onAuthenticationFailure(
                        HttpServletRequest request,
                        HttpServletResponse response,
                        AuthenticationException exception)
                        throws IOException, ServletException {

                response.setStatus(HttpStatus.FORBIDDEN.value());
                Map<String, Object> data = new HashMap<>();
                data.put(
                                "timestamp",
                                Calendar.getInstance().getTime());
                data.put(
                                "exception",
                                exception.getMessage());

                // response.getOutputStream()
                // .println(objectMapper.writeValueAsString(data));
                redirectStrategy.sendRedirect(request, response, "/processing");
        }
}
