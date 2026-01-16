package com.cibertec.bolsa.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void enviarCorreoAceptacion(String destinatario, String nombreCandidato, String nombreEmpresa, String tituloOferta) {
        SimpleMailMessage mensaje = new SimpleMailMessage();

        mensaje.setFrom("notificaciones@jobmatch.com");
        mensaje.setTo(destinatario);
        mensaje.setSubject("¡Felicidades! Has sido seleccionado para una entrevista");

        mensaje.setText("Hola " + nombreCandidato + ",\n\n" +
                "La empresa " + nombreEmpresa + " ha revisado tu perfil para la vacante de '" + tituloOferta +
                "' y están interesados en contactarte.\n\n" +
                "Pronto se comunicarán contigo para los siguientes pasos.\n\n" +
                "¡Mucho éxito,\nEl equipo de JobMatch!");

        mailSender.send(mensaje);
    }
}