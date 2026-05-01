package filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

@WebFilter("/*")
public class LoggingFilter implements Filter {

    private File logFile;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Override
    public void init(FilterConfig filterConfig) {
        ServletContext context = filterConfig.getServletContext();
        String logsDir = context.getRealPath("/WEB-INF/logs");
        if (logsDir == null) {
            logsDir = System.getProperty("java.io.tmpdir");
        }
        File directory = new File(logsDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        logFile = new File(directory, "actions.log");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request instanceof HttpServletRequest) {
            HttpServletRequest req = (HttpServletRequest) request;
            HttpSession session = req.getSession(false);
            String user = session != null && session.getAttribute("user") != null
                    ? (String) session.getAttribute("user")
                    : "anonymous";
            String url = req.getRequestURI();
            String query = req.getQueryString();
            String method = req.getMethod();
            String action = req.getParameter("action");
            if (action == null) {
                action = "-";
            }
            String timestamp = dateFormat.format(new Date());
            String line = String.format("%s | user=%s | method=%s | action=%s | url=%s%s",
                    timestamp,
                    user,
                    method,
                    action,
                    url,
                    query != null ? "?" + query : "");
            writeLog(line);
        }
        chain.doFilter(request, response);
    }

    private synchronized void writeLog(String line) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(logFile, true))) {
            writer.println(line);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void destroy() {
    }
}
