package filter;

import jakarta.servlet.ServletContext;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

@WebListener
public class ActiveSessionListener implements HttpSessionListener {

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        ServletContext context = se.getSession().getServletContext();
        synchronized (context) {
            Integer count = (Integer) context.getAttribute("activeSessions");
            if (count == null) {
                count = 0;
            }
            context.setAttribute("activeSessions", count + 1);
        }
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        ServletContext context = se.getSession().getServletContext();
        synchronized (context) {
            Integer count = (Integer) context.getAttribute("activeSessions");
            if (count == null || count <= 0) {
                count = 0;
            }
            context.setAttribute("activeSessions", Math.max(0, count - 1));
        }
    }
}
