package hr.tvz.java.threads;

import hr.tvz.java.entities.Client;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;

public class NotificationThread extends Thread{
    private static final Logger logger = LoggerFactory.getLogger(NotificationThread.class);

    private final BlockingQueue<NotificationMessage> messageQueue;
    private volatile boolean running = true;
    private static NotificationThread instance;

    private NotificationThread(){
        this.messageQueue=new LinkedBlockingDeque<>();
        this.setName("NotificationThread");
        this.setDaemon(true);
    }

    public static synchronized NotificationThread getInstance(){
        if(instance==null){
            instance=new NotificationThread();
            instance.start();
        }
        return instance;
    }

    @Override
    public void run(){
        logger.info("NotificationThread pokrenuta");

        while (running){
            try {
                NotificationMessage message = messageQueue.take();
                processNotification(message);
            }catch (InterruptedException e){
                logger.info("NotificationThread prekinuta");
                Thread.currentThread().interrupt();
                break;
            }catch (Exception e){
                logger.error("Greška u NotificationThread",e);
            }
        }
        logger.info("Notification thread završena");
    }
    /**
     * Dodaje notifikaciju u red.
     */
    public void addNotification(String type, String content, List<Client> recipients){
        NotificationMessage message=new NotificationMessage(type,content,recipients);
        try {
            boolean offered = messageQueue.offer(message);
            if (!offered) {
                logger.warn("Red notifikacija je pun, ponovni pokušaj dodavanja poruke tipa: {}", type);
                offered = messageQueue.offer(message); // drugi brzi pokušaj bez blokiranja
                if (!offered) {
                    logger.error("Neuspjelo dodavanje notifikacije u red za tip: {}. Poruka će biti odbačena.", type);
                    return;
                }
            }
            logger.debug("Notifikacija dodana u red : {}", type);
        } catch (Exception e) {
            logger.error("Greška pri dodavanju notifikacije u red", e);
        }
    }

    /**
     * Procesira notifikaciju.
     */
    private void processNotification(NotificationMessage message){
        logger.info("Procesuiranje notifikacije tipa : {}",message.type);
        for (Client recipient:message.recipients){
            if(recipient.isNotificationEnabled()){
                sendEmail(recipient.getEmail(),message.content);
                try {
                    Thread.sleep(100);
                }catch (InterruptedException e){
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
        logger.info("Notifikacija poslana na {} primatelja",message.recipients.size());
    }
    /**
     * Simulacija slanja emaila.
     */
    private void sendEmail(String email, String content) {
        if (!logger.isDebugEnabled()) {
            // Avoid building any preview when debug is disabled
            logger.debug("Email poslan na: {}", email);
            return;
        }

        if (content != null && !content.isEmpty()) {
            int end = Math.min(content.length(), 50);
            String preview = end > 0 ? content.substring(0, end) : "";
            logger.debug("Email poslan na: {} - {}", email, preview);
        } else {
            logger.debug("Email poslan na: {} - (prazan sadržaj)", email);
        }
    }

    /**
     * Zaustavlja nit.
     */
    public void shutdown() {
        running = false;
        this.interrupt();
        logger.info("NotificationThread zaustavljena");
    }

    /**
     * Interna klasa za poruke notifikacija.
     */
    private static class NotificationMessage {
        final String type;
        final String content;
        final List<Client> recipients;

        NotificationMessage(String type, String content, List<Client> recipients) {
            this.type = type;
            this.content = content;
            this.recipients = new ArrayList<>(recipients);
        }
    }
}
