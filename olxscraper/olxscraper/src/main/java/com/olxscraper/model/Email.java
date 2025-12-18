package com.olxscraper.model;

public class Email {
    private String id; // ID do email
    private String sender; // Remetente do email
    private String recipient; // Destinatário do email
    private String receivedDate; // Data de recebimento do email
    private String subject; // Assunto do email
    private String link; // Link contido no email
    private String status; // Status do email (processado ou não)

    // Construtor
    public Email(String id, String sender, String recipient, String receivedDate, String subject, String link, String status) {
        this.id = id;
        this.sender = sender;
        this.recipient = recipient;
        this.receivedDate = receivedDate;
        this.subject = subject;
        this.link = link;
        this.status = status;
    }

    // Getters e Setters para acessar e modificar os atributos
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public String getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(String receivedDate) {
        this.receivedDate = receivedDate;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}