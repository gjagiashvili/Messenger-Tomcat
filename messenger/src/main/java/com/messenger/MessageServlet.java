package com.messenger;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.fasterxml.jackson.databind.ObjectMapper;

@WebServlet("/message")
public class MessageServlet extends HttpServlet {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        EntityManager em = DatabaseManager.getInstance().getEntityManager();

        try {
            User user = em.createQuery("SELECT u FROM User u WHERE u.username = :usernames AND u.password = :pass", User.class)
                    .setParameter("usernames", username)
                    .setParameter("pass", password)
                    .getSingleResult();

            List<Message> messages = em.createQuery("SELECT m FROM Message m WHERE m.recipient = :user", Message.class)
                    .setParameter("user", user)
                    .getResultList();

            List<String> messageTexts = messages.stream().map(Message::getText).collect(Collectors.toList());
            mapper.writeValue(response.getOutputStream(), messageTexts);
            response.setStatus(200);
        } catch (NoResultException e) {
            response.setStatus(401); 
        } finally {
            em.close();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            Map<String, String> body = mapper.readValue(request.getInputStream(), Map.class);
            String targetUser = body.get("username");
            String text = body.get("message");

            if (targetUser == null || targetUser.trim().isEmpty() || !MessageValidator.getInstance().isValid(text)) {
                response.setStatus(422);
                return;
            }

            EntityManager em = DatabaseManager.getInstance().getEntityManager();

            try {
                User recipient = em.createQuery("SELECT u FROM User u WHERE u.username = :usernames", User.class)
                        .setParameter("usernames", targetUser)
                        .getSingleResult();

                em.getTransaction().begin();
                Message newMessage = new Message(text, recipient);
                em.persist(newMessage);
                em.getTransaction().commit();
                
                response.setStatus(201);
            } catch (NoResultException e) {
                response.setStatus(404);
            } finally {
                em.close();
            }
        } catch (Exception e) {
            response.setStatus(500);
        }
    }
}