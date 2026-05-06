package vn.tt.practice.productservice.context;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.annotation.WebFilter;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@WebFilter(urlPatterns = "/*")
public class UserContextFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        
        String userId = httpRequest.getHeader("X-User-Id");
        String role = httpRequest.getHeader("X-Role");

        // Logic đặc biệt cho Product Service: API public không bắt buộc có Header JWT
        // Nếu không có thông tin user, fallback quy về Guest
        if (userId != null && !userId.isEmpty()) {
            UserContextHolder.setContext(new UserContext(userId, role));
        } else {
            UserContextHolder.setContext(new UserContext("Guest", "GUEST"));
        }

        try {
            chain.doFilter(request, response);
        } finally {
            UserContextHolder.clearContext();
        }
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        Filter.super.init(filterConfig);
    }

    @Override
    public void destroy() {
        Filter.super.destroy();
    }
}
