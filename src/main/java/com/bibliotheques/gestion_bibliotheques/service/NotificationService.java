package com.bibliotheques.gestion_bibliotheques.service;

import com.bibliotheques.gestion_bibliotheques.model.Emprunt;
import com.bibliotheques.gestion_bibliotheques.model.Notification;
import com.bibliotheques.gestion_bibliotheques.repository.EmpruntRepository;
import com.bibliotheques.gestion_bibliotheques.repository.NotificationRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private EmpruntRepository empruntRepository;

    @Autowired
    private JavaMailSender mailSender;

    // ─────────────────────────────────────────────────────────────
    // Récupérer toutes les notifications
    // ─────────────────────────────────────────────────────────────
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAllOrderByDateEnvoiDesc();
    }

    // ─────────────────────────────────────────────────────────────
    // Envoyer un email HTML
    // ─────────────────────────────────────────────────────────────
    private void envoyerEmail(String destinataire, String sujet, String htmlContenu) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(destinataire);
            helper.setSubject(sujet);
            helper.setText(htmlContenu, true); // true = activer le rendu HTML
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email : " + e.getMessage(), e);
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Générer le template HTML de l'email de retard
    // ─────────────────────────────────────────────────────────────
    private String genererEmailRetard(String nomEtudiant,
                                      String titreLivre,
                                      String dateEmprunt,
                                      String datePrevue,
                                      int joursRetard) {
        return "<!DOCTYPE html>" +
            "<html lang=\"fr\">" +
            "<head>" +
            "  <meta charset=\"UTF-8\"/>" +
            "  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\"/>" +
            "  <title>Retard de retour</title>" +
            "</head>" +
            "<body style=\"margin:0;padding:0;background-color:#f4f6f9;" +
            "font-family:Arial,Helvetica,sans-serif;\">" +

            "<table width=\"100%\" cellpadding=\"0\" cellspacing=\"0\"" +
            "  style=\"background:#f4f6f9;padding:32px 0;\">" +
            "<tr><td align=\"center\">" +

            "  <table width=\"560\" cellpadding=\"0\" cellspacing=\"0\"" +
            "    style=\"background:#ffffff;border-radius:12px;overflow:hidden;" +
            "    border:1px solid #e2e8f0;\">" +

            // ── HEADER ──
            "    <tr>" +
            "      <td style=\"background:#1e3a5f;padding:28px 32px;text-align:center;\">" +
            "        <table cellpadding=\"0\" cellspacing=\"0\" style=\"margin:0 auto;\">" +
            "          <tr>" +
            "            <td style=\"padding-right:10px;vertical-align:middle;\">" +
            "              <svg width=\"28\" height=\"28\" viewBox=\"0 0 24 24\" fill=\"none\"" +
            "                xmlns=\"http://www.w3.org/2000/svg\">" +
            "                <rect x=\"3\" y=\"3\" width=\"18\" height=\"18\" rx=\"3\" fill=\"#ffffff22\"/>" +
            "                <path d=\"M7 8h10M7 12h6\" stroke=\"white\" stroke-width=\"1.5\"" +
            "                  stroke-linecap=\"round\"/>" +
            "                <path d=\"M7 16h4\" stroke=\"white\" stroke-width=\"1.5\"" +
            "                  stroke-linecap=\"round\"/>" +
            "              </svg>" +
            "            </td>" +
            "            <td style=\"vertical-align:middle;\">" +
            "              <span style=\"color:#ffffff;font-size:20px;font-weight:bold;" +
            "                letter-spacing:1px;\">BiblioGest</span>" +
            "            </td>" +
            "          </tr>" +
            "        </table>" +
            "      </td>" +
            "    </tr>" +

            // ── ALERTE BANNER ──
            "    <tr>" +
            "      <td style=\"background:#fff3cd;border-bottom:2px solid #f59e0b;" +
            "        padding:12px 32px;\">" +
            "        <table cellpadding=\"0\" cellspacing=\"0\">" +
            "          <tr>" +
            "            <td style=\"padding-right:8px;vertical-align:middle;\">" +
            "              <svg width=\"18\" height=\"18\" viewBox=\"0 0 24 24\" fill=\"none\"" +
            "                xmlns=\"http://www.w3.org/2000/svg\">" +
            "                <path d=\"M12 9v4M12 17h.01\" stroke=\"#b45309\" stroke-width=\"2\"" +
            "                  stroke-linecap=\"round\"/>" +
            "                <path d=\"M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3" +
            "                  L13.71 3.86a2 2 0 00-3.42 0z\" fill=\"#fef3c7\" stroke=\"#b45309\"" +
            "                  stroke-width=\"1.5\"/>" +
            "              </svg>" +
            "            </td>" +
            "            <td style=\"vertical-align:middle;\">" +
            "              <span style=\"font-size:13px;font-weight:bold;color:#92400e;\">" +
            "                Retard de retour signalé" +
            "              </span>" +
            "            </td>" +
            "          </tr>" +
            "        </table>" +
            "      </td>" +
            "    </tr>" +

            // ── BODY ──
            "    <tr>" +
            "      <td style=\"padding:32px;\">" +

            "        <p style=\"margin:0 0 8px;font-size:16px;color:#1e293b;\">" +
            "          Bonjour <strong>" + nomEtudiant + "</strong>," +
            "        </p>" +
            "        <p style=\"margin:0 0 24px;font-size:14px;color:#64748b;line-height:1.7;\">" +
            "          Nous souhaitons vous informer qu&apos;un livre emprunté à la bibliothèque " +
            "          universitaire n&apos;a pas encore été retourné à la date prévue." +
            "        </p>" +

            // ── Carte détails livre ──
            "        <table width=\"100%\" cellpadding=\"0\" cellspacing=\"0\"" +
            "          style=\"border:1px solid #e2e8f0;border-radius:10px;overflow:hidden;" +
            "          margin-bottom:24px;\">" +

            "          <tr>" +
            "            <td colspan=\"2\" style=\"padding:14px 20px;background:#f8fafc;" +
            "              border-bottom:1px solid #e2e8f0;\">" +
            "              <span style=\"font-size:11px;font-weight:bold;color:#94a3b8;" +
            "                letter-spacing:1px;text-transform:uppercase;\">Détails du livre</span>" +
            "            </td>" +
            "          </tr>" +

            "          <tr>" +
            "            <td style=\"padding:12px 20px;font-size:13px;color:#64748b;" +
            "              border-bottom:1px solid #f1f5f9;\">Titre</td>" +
            "            <td style=\"padding:12px 20px;font-size:13px;font-weight:bold;" +
            "              color:#1e293b;text-align:right;border-bottom:1px solid #f1f5f9;\">" +
            titreLivre +
            "            </td>" +
            "          </tr>" +

            "          <tr>" +
            "            <td style=\"padding:12px 20px;font-size:13px;color:#64748b;" +
            "              border-bottom:1px solid #f1f5f9;\">Date d&apos;emprunt</td>" +
            "            <td style=\"padding:12px 20px;font-size:13px;font-weight:bold;" +
            "              color:#1e293b;text-align:right;border-bottom:1px solid #f1f5f9;\">" +
            dateEmprunt +
            "            </td>" +
            "          </tr>" +

            "          <tr>" +
            "            <td style=\"padding:12px 20px;font-size:13px;color:#64748b;" +
            "              border-bottom:1px solid #f1f5f9;\">Retour prévu le</td>" +
            "            <td style=\"padding:12px 20px;font-size:13px;font-weight:bold;" +
            "              color:#1e293b;text-align:right;border-bottom:1px solid #f1f5f9;\">" +
            datePrevue +
            "            </td>" +
            "          </tr>" +

            "          <tr>" +
            "            <td style=\"padding:12px 20px;font-size:13px;color:#64748b;\">" +
            "              Jours de retard" +
            "            </td>" +
            "            <td style=\"padding:12px 20px;text-align:right;\">" +
            "              <span style=\"font-size:12px;font-weight:bold;color:#92400e;" +
            "                background:#fef3c7;padding:4px 12px;border-radius:20px;\">" +
            joursRetard + " jour(s)" +
            "              </span>" +
            "            </td>" +
            "          </tr>" +

            "        </table>" +

            // ── Message d'action ──
            "        <table width=\"100%\" cellpadding=\"0\" cellspacing=\"0\"" +
            "          style=\"margin-bottom:28px;\">" +
            "          <tr>" +
            "            <td style=\"background:#eff6ff;border-left:3px solid #1e3a5f;" +
            "              border-radius:0 8px 8px 0;padding:14px 16px;\">" +
            "              <p style=\"margin:0;font-size:13px;color:#1e3a5f;line-height:1.7;\">" +
            "                Merci de retourner ce livre <strong>dès que possible</strong>" +
            "                au bureau d&apos;accueil de la bibliothèque." +
            "                Des pénalités peuvent s&apos;appliquer en cas de retard prolongé." +
            "              </p>" +
            "            </td>" +
            "          </tr>" +
            "        </table>" +

            "        <p style=\"font-size:13px;color:#64748b;margin:0 0 4px;\">Cordialement,</p>" +
            "        <p style=\"font-size:13px;font-weight:bold;color:#1e293b;margin:0;\">" +
            "          L&apos;équipe de la bibliothèque" +
            "        </p>" +

            "      </td>" +
            "    </tr>" +

            // ── FOOTER ──
            "    <tr>" +
            "      <td style=\"background:#f8fafc;border-top:1px solid #e2e8f0;" +
            "        padding:20px 32px;text-align:center;\">" +
            "        <p style=\"font-size:11px;color:#94a3b8;margin:0;line-height:1.7;\">" +
            "          Ce message est envoyé automatiquement par le système BiblioGest.<br/>" +
            "          Merci de ne pas répondre directement à cet email." +
            "        </p>" +
            "      </td>" +
            "    </tr>" +

            "  </table>" +
            "</td></tr>" +
            "</table>" +
            "</body>" +
            "</html>";
    }

    // ─────────────────────────────────────────────────────────────
    // Sauvegarder une notification en base
    // ─────────────────────────────────────────────────────────────
    @Transactional
    public void sauvegarderNotification(Emprunt emprunt, String type, String messageTexte) {
        Notification notification = new Notification();
        notification.setEtudiant(emprunt.getEtudiant());
        notification.setEmprunt(emprunt);
        notification.setType(type);
        notification.setMessage(messageTexte);
        notification.setDateEnvoi(LocalDate.now());
        notificationRepository.save(notification);
    }

    // ─────────────────────────────────────────────────────────────
    // Vérifier et notifier les retards — tous les jours à 8h00
    // ─────────────────────────────────────────────────────────────
    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public void verifierEtNotifierRetards() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.FRENCH);
        List<Emprunt> empruntsEnRetard = empruntRepository.findEmpruntsEnRetard();

        for (Emprunt emprunt : empruntsEnRetard) {
            emprunt.setStatut("EN_RETARD");

            String nomEtudiant = emprunt.getEtudiant().getNomEtudiant()
                + " " + emprunt.getEtudiant().getPrenomEtudiant();
            String titreLivre  = emprunt.getLivre().getTitre();
            int joursRetard    = emprunt.getJourRetard();

            // Message texte pour la base de données
            String messageTexte = "Bonjour " + nomEtudiant
                + ", le livre \"" + titreLivre
                + "\" est en retard de " + joursRetard + " jour(s)."
                + " Veuillez le retourner dès que possible.";

            // Sauvegarder en base
            sauvegarderNotification(emprunt, "RETARD", messageTexte);

            // Générer et envoyer l'email HTML
            String htmlEmail = genererEmailRetard(
                nomEtudiant,
                titreLivre,
                emprunt.getDateEmprunt().format(fmt),
                emprunt.getDatePrevue().format(fmt),
                joursRetard
            );

            envoyerEmail(
                emprunt.getEtudiant().getEmail(),
                "⚠️ Retard de retour — " + titreLivre,
                htmlEmail
            );
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Envoyer notification manuelle de retard
    // ─────────────────────────────────────────────────────────────
    @Transactional
    public void envoyerNotificationRetard(Emprunt emprunt) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.FRENCH);

        String nomEtudiant = emprunt.getEtudiant().getNomEtudiant()
            + " " + emprunt.getEtudiant().getPrenomEtudiant();
        String titreLivre  = emprunt.getLivre().getTitre();
        int joursRetard    = emprunt.getJourRetard();

        // Message texte pour la base de données
        String messageTexte = "Bonjour " + nomEtudiant
            + ", le livre \"" + titreLivre
            + "\" est en retard de " + joursRetard + " jour(s)."
            + " Veuillez le retourner dès que possible.";

        sauvegarderNotification(emprunt, "RETARD", messageTexte);

        // Générer et envoyer l'email HTML
        String htmlEmail = genererEmailRetard(
            nomEtudiant,
            titreLivre,
            emprunt.getDateEmprunt().format(fmt),
            emprunt.getDatePrevue().format(fmt),
            joursRetard
        );

        envoyerEmail(
            emprunt.getEtudiant().getEmail(),
            "⚠️ Retard de retour — " + titreLivre,
            htmlEmail
        );
    }

    // ─────────────────────────────────────────────────────────────
    // Supprimer une notification
    // ─────────────────────────────────────────────────────────────
    @Transactional
    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
    }

    // ─────────────────────────────────────────────────────────────
    // Supprimer toutes les notifications
    // ─────────────────────────────────────────────────────────────
    @Transactional
    public void deleteAllNotifications() {
        notificationRepository.deleteAll();
    }
}