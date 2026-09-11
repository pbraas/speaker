package nl.wereldfietser.sprekers2.bootstrap;

import jakarta.annotation.Resource;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import nl.wereldfietser.sprekers2.database.ConnectionFactory;
import nl.wereldfietser.sprekers2.database.SchemaInitializer;

import javax.sql.DataSource;

@WebListener
public class ApplicationBootstrapListener implements ServletContextListener {

    @Resource(lookup = "jdbc/sprekersteam")
    private DataSource dataSource;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ConnectionFactory connectionFactory = new ConnectionFactory(dataSource);
        SchemaInitializer schemaInitializer = new SchemaInitializer(connectionFactory);
        schemaInitializer.initialize();

        sce.getServletContext().setAttribute(ConnectionFactory.class.getName(), connectionFactory);
    }
}