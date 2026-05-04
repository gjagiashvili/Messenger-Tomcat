package com.messenger;

import java.io.File;

import javax.persistence.EntityManager;

import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;

public class Main {
    public static void main(String[] args) throws LifecycleException {
        Tomcat tomcat = new Tomcat();
        
        tomcat.setPort(4401); 
        tomcat.getConnector(); 

        String webappDirLocation = "src/main/webapp/";
        File webappFolder = new File(webappDirLocation);
        
        System.out.println("Looking for web files in: " + webappFolder.getAbsolutePath());

        if (!webappFolder.exists()) {
            System.err.println("ERROR: The folder " + webappFolder.getAbsolutePath() + " does not exist!");
        }

        org.apache.catalina.Context context = tomcat.addWebapp("/messenger", webappFolder.getAbsolutePath());

        Tomcat.addServlet(context, "UserServlet", new UserServlet());
        context.addServletMappingDecoded("/user", "UserServlet");

        Tomcat.addServlet(context, "MessageServlet", new MessageServlet());
        context.addServletMappingDecoded("/message", "MessageServlet");

        System.out.println("Starting System http://localhost:4401/messenger/index.html");
        
        try {
            EntityManager em = DatabaseManager.getInstance().getEntityManager();
            if (em != null) {
                System.out.println("Database Connected");
                em.close();
            }
        } catch (Exception e) {
            System.err.println("Database Connection failed");
            e.printStackTrace();
            System.exit(1); 
        }

        tomcat.start();
        tomcat.getServer().await();
    }
}