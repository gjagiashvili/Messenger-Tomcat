package com.messenger;

import java.io.IOException;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.fasterxml.jackson.databind.ObjectMapper;

@WebServlet("/user")
public class UserServlet extends HttpServlet {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            Map<String, String> body = mapper.readValue(request.getInputStream(), Map.class);
            String username = body.get("username");
            String password = body.get("password");

            if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
                response.setStatus(422);
                return;
            }

            EntityManager em = DatabaseManager.getInstance().getEntityManager();
            
            try {
                em.createQuery("SELECT u FROM User u WHERE u.username = :usernames", User.class)
                  .setParameter("usernames", username)
                  .getSingleResult();
                response.setStatus(409); 
                em.close();
                return;
            } catch (NoResultException e) {
            }

            em.getTransaction().begin();
            User newUser = new User(username, password);
            em.persist(newUser);
            em.getTransaction().commit();
            em.close();

            response.setStatus(201); 
        } catch (Exception e) {
            response.setStatus(500);
        }
    }
}