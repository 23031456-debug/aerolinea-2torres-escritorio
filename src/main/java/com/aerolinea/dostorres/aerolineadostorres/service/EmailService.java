package com.aerolinea.dostorres.aerolineadostorres.service;

import com.aerolinea.dostorres.aerolineadostorres.model.Reservacion;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class EmailService {

    // Configura aquí el correo emisor y tu Contraseña de Aplicación de 16 caracteres
    private static final String CORREO_EMISOR = "diegorobel42@gmail.com";
    private static final String PASSWORD_APP = "vnyj klpb lryl yafp";

    public static void enviarConfirmacionReservacionAsync(Reservacion r) {
        if (r == null || r.getClienteCorreo() == null || !r.getClienteCorreo().contains("@")) {
            System.out.println("No se envió correo: el cliente no tiene un correo válido.");
            return;
        }

        new Thread(() -> {
            try {
                enviarConfirmacionReservacion(r);
                System.out.println("Correo de reservación enviado a: " + r.getClienteCorreo());
            } catch (Exception e) {
                System.err.println("Error al enviar correo de reservación: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
    }

    public static void enviarConfirmacionReservacion(Reservacion r) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(CORREO_EMISOR, PASSWORD_APP.replace(" ", ""));
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(CORREO_EMISOR));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(r.getClienteCorreo().trim()));
        message.setSubject("Confirmación de Reservación " + r.getLocalizador() + " · Aerolíneas 2Torres");

        String fechaYHora = (r.getFechaVuelo() != null ? r.getFechaVuelo() : "")
                + (r.getHorario() != null ? " · " + r.getHorario() : "");

        String html = """
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: auto; border: 1px solid #d6e2dc; border-radius: 12px; overflow: hidden;">
                  <div style="background-color: #143D2B; color: #ffffff; padding: 20px 24px;">
                    <h2 style="margin: 0; font-size: 20px;">Aerolíneas 2Torres</h2>
                    <p style="margin: 4px 0 0; color: #b7d4c6; font-size: 13px;">Ticket Electrónico y Confirmación de Vuelo</p>
                  </div>
                  <div style="padding: 24px; color: #1e293b;">
                    <p>Hola <strong>%s</strong>,</p>
                    <p>Tu reservación ha sido confirmada y registrada en nuestro sistema. Estos son los detalles de tu viaje:</p>
                    <div style="background-color: #f0f7f4; border-left: 4px solid #143D2B; padding: 14px 18px; margin: 18px 0;">
                      <span style="font-size: 11px; color: #5c7368; text-transform: uppercase;">Código Localizador</span><br>
                      <strong style="font-size: 24px; letter-spacing: 2px; color: #143D2B;">%s</strong>
                      <div style="font-size: 12px; color: #5c7368; margin-top: 4px;">Ticket electrónico: <strong>%s</strong></div>
                    </div>
                    <table style="width: 100%%; border-collapse: collapse; font-size: 14px;">
                      <tr><td style="padding: 8px 0; color: #5c7368;">Vuelo:</td><td style="padding: 8px 0; font-weight: bold;">%s</td></tr>
                      <tr><td style="padding: 8px 0; color: #5c7368;">Ruta:</td><td style="padding: 8px 0; font-weight: bold;">%s</td></tr>
                      <tr><td style="padding: 8px 0; color: #5c7368;">Fecha y horario:</td><td style="padding: 8px 0; font-weight: bold;">%s</td></tr>
                      <tr><td style="padding: 8px 0; color: #5c7368;">Pasajeros:</td><td style="padding: 8px 0; font-weight: bold;">%s</td></tr>
                      <tr><td style="padding: 8px 0; color: #5c7368;">Cabina y asiento(s):</td><td style="padding: 8px 0; font-weight: bold;">%s · Asiento(s) %s</td></tr>
                      <tr><td style="padding: 8px 0; color: #5c7368;">Método de pago:</td><td style="padding: 8px 0; font-weight: bold;">%s (%s)</td></tr>
                      <tr><td style="padding: 8px 0; color: #5c7368;">Total pagado:</td><td style="padding: 8px 0; font-weight: bold; color: #143D2B;">$%,.2f MXN</td></tr>
                    </table>
                    <p style="margin-top: 22px; font-size: 12px; color: #5c7368;">Presenta tu localizador o ticket electrónico en mostrador o al abordar. ¡Buen viaje!</p>
                  </div>
                </div>
                """.formatted(
                r.getClienteNombre() != null ? r.getClienteNombre() : "Pasajero",
                r.getLocalizador() != null ? r.getLocalizador() : "N/A",
                r.getNumeroTicket() != null ? r.getNumeroTicket() : "Pendiente",
                r.getVueloNumero() != null ? r.getVueloNumero() : "N/A",
                r.getRuta() != null ? r.getRuta() : "N/A",
                fechaYHora,
                r.getDetallePasajeros() != null ? r.getDetallePasajeros() : r.getTotalPasajeros() + " pasajero(s)",
                r.getTarifaTipo() != null ? r.getTarifaTipo() : "Económica",
                r.getAsiento() != null ? r.getAsiento() : "Por asignar",
                r.getMetodoPago() != null ? r.getMetodoPago() : "Tarjeta",
                r.getEstadoPago() != null ? r.getEstadoPago() : "Pagado",
                r.getTotal()
        );

        message.setContent(html, "text/html; charset=utf-8");
        Transport.send(message);
    }
}